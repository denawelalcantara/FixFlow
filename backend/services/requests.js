import { randomUUID } from "node:crypto";
import { and, desc, eq, getTableColumns } from "drizzle-orm";
import { alias } from "drizzle-orm/sqlite-core";
import { requestStatusHistory, serviceRequests, services, users } from "../db/schema.js";
import { HttpError } from "../errors.js";
import { NotificationService } from "./notifications.js";

const transitions = {
  accept: { from: "PENDING", to: "ACCEPTED", role: "SERVICE_PROVIDER" },
  reject: { from: "PENDING", to: "REJECTED", role: "SERVICE_PROVIDER" },
  cancel: { from: "PENDING", to: "CANCELLED", role: "REQUESTER" },
  start: { from: "ACCEPTED", to: "IN_PROGRESS", role: "SERVICE_PROVIDER" },
  complete: { from: "IN_PROGRESS", to: "COMPLETED", role: "SERVICE_PROVIDER" },
};
const requester = alias(users, "requester");
const provider = alias(users, "provider");
const statusMessages = {
  ACCEPTED: ["Solicitud aceptada", "El prestador aceptó tu solicitud de"],
  REJECTED: ["Solicitud rechazada", "El prestador rechazó tu solicitud de"],
  CANCELLED: ["Solicitud cancelada", "El cliente canceló la solicitud de"],
  IN_PROGRESS: ["Servicio en curso", "El prestador inició el trabajo de"],
  COMPLETED: ["Servicio completado", "Ya puedes registrar el pago de demostración de"],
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

  create(actor, { serviceId, description, address = "" }) {
    if (actor.role !== "REQUESTER") throw new HttpError(403, "Solo un solicitante puede crear solicitudes.");

    return this.#db.transaction((tx) => {
      const service = tx.select({ id: services.id }).from(services)
        .where(and(eq(services.id, serviceId), eq(services.isActive, true))).get();
      if (!service) throw new HttpError(404, "Servicio activo no encontrado.");

      const now = new Date().toISOString();
      const request = tx.insert(serviceRequests).values({
        id: randomUUID(),
        serviceId,
        requesterId: actor.id,
        description,
        address,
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

      const created = this.#findForParticipant(tx, actor, request.id);
      NotificationService.record(tx, {
        recipientId: created.providerId, requestId: created.id, title: "Nueva solicitud",
        message: `${created.requesterName} solicitó ${created.serviceTitle}.`,
      });
      return created;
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
      const [title, message] = statusMessages[transition.to];
      NotificationService.record(tx, {
        recipientId: action === "cancel" ? request.providerId : request.requesterId,
        requestId: id, title, message: `${message} ${request.serviceTitle}.`,
      });
      return { ...request, status: transition.to, updatedAt: now };
    }, { behavior: "immediate" });
  }

  submitPayment(actor, id, { method, reference }) {
    return this.#db.transaction((tx) => {
      const request = this.#findForParticipant(tx, actor, id);
      if (actor.id !== request.requesterId) throw new HttpError(403, "Solo el cliente puede registrar el pago.");
      if (request.status !== "COMPLETED") throw new HttpError(409, "El servicio todavía no está completado.");
      if (request.paymentMethod !== null) {
        if (request.paymentMethod === method && (!reference || request.paymentReference === reference)) return request;
        throw new HttpError(409, "Ya se registró un pago para esta solicitud.");
      }
      const paymentReference = reference || `FF-${randomUUID().slice(0, 8).toUpperCase()}`;
      const updatedAt = new Date().toISOString();
      tx.update(serviceRequests).set({ paymentMethod: method, paymentReference, updatedAt })
        .where(eq(serviceRequests.id, id)).run();
      NotificationService.record(tx, {
        recipientId: request.providerId, requestId: id, title: "Pago de demostración registrado",
        message: `${request.requesterName} registró un pago para ${request.serviceTitle}.`,
      });
      return { ...request, paymentMethod: method, paymentReference, updatedAt };
    }, { behavior: "immediate" });
  }

  confirmPayment(actor, id) {
    return this.#db.transaction((tx) => {
      const request = this.#findForParticipant(tx, actor, id);
      if (actor.id !== request.providerId) throw new HttpError(403, "Solo el prestador puede confirmar el pago.");
      if (request.paymentMethod === null) throw new HttpError(409, "Todavía no hay un pago registrado.");
      if (request.paymentConfirmedAt) return request;
      const now = new Date().toISOString();
      tx.update(serviceRequests).set({ paymentConfirmedAt: now, updatedAt: now }).where(eq(serviceRequests.id, id)).run();
      NotificationService.record(tx, {
        recipientId: request.requesterId, requestId: id, title: "Pago de demostración confirmado",
        message: `${request.providerName} confirmó el pago de ${request.serviceTitle}.`,
      });
      return { ...request, paymentConfirmedAt: now, updatedAt: now };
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
      requesterName: requester.fullName,
      providerName: provider.fullName,
    }).from(serviceRequests)
      .innerJoin(services, eq(services.id, serviceRequests.serviceId))
      .innerJoin(requester, eq(requester.id, serviceRequests.requesterId))
      .innerJoin(provider, eq(provider.id, services.providerId));
    return { query, participant };
  }
}
