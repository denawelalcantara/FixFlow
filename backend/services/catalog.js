import { randomUUID } from "node:crypto";
import { and, desc, eq, getTableColumns } from "drizzle-orm";
import { services, users } from "../db/schema.js";
import { HttpError } from "../errors.js";
import { NotificationService } from "./notifications.js";

export class CatalogService {
  #db;

  constructor(db) {
    this.#db = db;
  }

  listActive() {
    return this.#serviceQuery().where(eq(services.isActive, true))
      .orderBy(desc(services.createdAt), services.id).all();
  }

  getActive(id) {
    const service = this.#serviceQuery().where(and(eq(services.id, id), eq(services.isActive, true))).get();
    if (!service) throw new HttpError(404, "Servicio no encontrado.");
    return service;
  }

  listOwn(actor) {
    this.#requireProvider(actor);
    return this.#serviceQuery().where(eq(services.providerId, actor.id))
      .orderBy(desc(services.createdAt), services.id).all();
  }

  publish(actor, details) {
    this.#requireProvider(actor);
    const now = new Date().toISOString();
    return this.#db.transaction((tx) => {
      const service = tx.insert(services).values({
        ...details,
        id: randomUUID(),
        providerId: actor.id,
        createdAt: now,
        updatedAt: now,
      }).returning().get();
      NotificationService.record(tx, {
        recipientId: actor.id, title: "Servicio publicado", message: `${service.title} ya aparece en el catálogo.`,
      });
      return { ...service, providerName: actor.fullName };
    });
  }

  edit(actor, id, changes) {
    this.#requireProvider(actor);
    const service = this.#db.update(services).set({ ...changes, updatedAt: new Date().toISOString() })
      .where(and(eq(services.id, id), eq(services.providerId, actor.id)))
      .returning().get();
    if (!service) throw new HttpError(404, "Servicio no encontrado.");
    return { ...service, providerName: actor.fullName };
  }

  deactivate(actor, id) {
    this.#requireProvider(actor);
    const updated = this.#db.update(services).set({ isActive: false, updatedAt: new Date().toISOString() })
      .where(and(eq(services.id, id), eq(services.providerId, actor.id), eq(services.isActive, true)))
      .returning({ id: services.id }).get();
    if (updated) return;

    const existing = this.#db.select({ id: services.id }).from(services)
      .where(and(eq(services.id, id), eq(services.providerId, actor.id))).get();
    if (!existing) throw new HttpError(404, "Servicio no encontrado.");
  }

  #serviceQuery() {
    return this.#db.select({ ...getTableColumns(services), providerName: users.fullName })
      .from(services)
      .innerJoin(users, eq(users.id, services.providerId));
  }

  #requireProvider(actor) {
    if (actor.role !== "SERVICE_PROVIDER") {
      throw new HttpError(403, "Solo un prestador puede gestionar sus servicios.");
    }
  }
}
