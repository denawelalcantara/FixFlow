import { randomUUID } from "node:crypto";
import { and, desc, eq, getTableColumns, sql } from "drizzle-orm";
import { requestStatusHistory, serviceRequests, services, users } from "../db/schema.js";
import { HttpError } from "../errors.js";

const transitions = {
  accept: { from: "PENDING", to: "ACCEPTED", role: "SERVICE_PROVIDER" },
  reject: { from: "PENDING", to: "REJECTED", role: "SERVICE_PROVIDER" },
  cancel: { from: "PENDING", to: "CANCELLED", role: "REQUESTER" },
  start: { from: "ACCEPTED", to: "IN_PROGRESS", role: "SERVICE_PROVIDER" },
  complete: { from: "IN_PROGRESS", to: "COMPLETED", role: "SERVICE_PROVIDER" },
};

export class RequestService {
  #db;

  constructor(db) {
    this.#db = db;
  }

  list(actor) {
    const { query, participant } = this.#participantRequests(this.#db, actor);
    return query.where(participant).orderBy(desc(serviceRequests.createdAt), serviceRequests.id).all();
  }

  get(actor, id) {
    return this.#findForParticipant(this.#db, actor, id);
  }

  create(actor, { serviceId, description }) {
    if (actor.role !== "REQUESTER") throw new HttpError(403, "Solo un solicitante puede crear solicitudes.");

    return this.#db.transaction((tx) => {
      const service = tx.select({ title: services.title, providerId: services.providerId }).from(services)
        .where(and(eq(services.id, serviceId), eq(services.isActive, true))).get();
      if (!service) throw new HttpError(404, "Servicio activo no encontrado.");

      const now = new Date().toISOString();
      const request = tx.insert(serviceRequests).values({
        id: randomUUID(),
        serviceId,
        requesterId: actor.id,
        description,
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      }).returning().get();
      tx.insert(requestStatusHistory).values({
        id: randomUUID(),
        requestId: request.id,
        eventNumber: 1,
        previousStatus: null,
        newStatus: request.status,
        changedByUserId: actor.id,
        changedAt: now,
      }).run();

      return this.#findForParticipant(tx, actor, request.id);
    }, { behavior: "immediate" });
  }

  changeStatus(actor, id, action) {
    if (!Object.hasOwn(transitions, action)) throw new HttpError(400, "Acción de solicitud inválida.");
    const transition = transitions[action];

    return this.#db.transaction((tx) => {
      const request = this.#findForParticipant(tx, actor, id);
      if (actor.role !== transition.role) throw new HttpError(403, "Tu rol no permite esta acción.");
      if (request.status !== transition.from) {
        throw new HttpError(409, "Esta acción no está disponible en el estado actual.");
      }

      const previousEvent = tx.select({ eventNumber: requestStatusHistory.eventNumber })
        .from(requestStatusHistory).where(eq(requestStatusHistory.requestId, id))
        .orderBy(desc(requestStatusHistory.eventNumber)).limit(1).get();
      if (!previousEvent) throw new Error(`Solicitud sin historial: ${id}`);

      const now = new Date().toISOString();
      tx.update(serviceRequests).set({ status: transition.to, updatedAt: now })
        .where(eq(serviceRequests.id, id)).run();
      tx.insert(requestStatusHistory).values({
        id: randomUUID(),
        requestId: id,
        eventNumber: previousEvent.eventNumber + 1,
        previousStatus: request.status,
        newStatus: transition.to,
        changedByUserId: actor.id,
        changedAt: now,
      }).run();
      return { ...request, status: transition.to, updatedAt: now };
    }, { behavior: "immediate" });
  }

  #findForParticipant(db, actor, id) {
    const { query, participant } = this.#participantRequests(db, actor);
    const request = query.where(and(participant, eq(serviceRequests.id, id))).get();
    if (!request) throw new HttpError(404, "Solicitud no encontrada.");
    return request;
  }

  #participantRequests(db, actor) {
    const participant = actor.role === "REQUESTER"
      ? eq(serviceRequests.requesterId, actor.id)
      : eq(services.providerId, actor.id);
    const query = db.select({
      ...getTableColumns(serviceRequests),
      providerId: services.providerId,
      serviceTitle: services.title,
      serviceCategory: services.category,
      priceEstimate: services.priceEstimate,
      requesterName: sql`(select ${users.fullName} from ${users} where ${users.id} = ${serviceRequests.requesterId})`.as("requester_name"),
      providerName: sql`(select ${users.fullName} from ${users} where ${users.id} = ${services.providerId})`.as("provider_name"),
    }).from(serviceRequests).innerJoin(services, eq(services.id, serviceRequests.serviceId));
    return { query, participant };
  }
}
