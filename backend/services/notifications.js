import { randomUUID } from "node:crypto";
import { and, desc, eq, isNull } from "drizzle-orm";
import { notifications } from "../db/schema.js";
import { HttpError } from "../errors.js";

export class NotificationService {
  #db;

  constructor(db) {
    this.#db = db;
  }

  static record(tx, { recipientId, title, message, requestId = null }) {
    tx.insert(notifications).values({
      id: randomUUID(), recipientId, title, message, requestId, createdAt: new Date().toISOString(),
    }).run();
  }

  list(actor) {
    return this.#db.select().from(notifications).where(eq(notifications.recipientId, actor.id))
      .orderBy(desc(notifications.createdAt), desc(notifications.id)).all();
  }

  markRead(actor, id) {
    const owned = and(eq(notifications.id, id), eq(notifications.recipientId, actor.id));
    const changed = this.#db.update(notifications).set({ readAt: new Date().toISOString() })
      .where(and(owned, isNull(notifications.readAt))).run();
    if (!changed.changes && !this.#db.select({ id: notifications.id }).from(notifications).where(owned).get()) {
      throw new HttpError(404, "Notificación no encontrada.");
    }
  }

  markAllRead(actor) {
    this.#db.update(notifications).set({ readAt: new Date().toISOString() })
      .where(and(eq(notifications.recipientId, actor.id), isNull(notifications.readAt))).run();
  }
}
