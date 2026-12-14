import { eq, getTableColumns } from "drizzle-orm";
import { requestStatusHistory, users } from "../db/schema.js";

export class TrackingService {
  #db;
  #requests;

  constructor(db, requests) {
    this.#db = db;
    this.#requests = requests;
  }

  listHistory(actor, id) {
    this.#requests.get(actor, id);
    return this.#db.select({
      ...getTableColumns(requestStatusHistory),
      changedByName: users.fullName,
    }).from(requestStatusHistory)
      .innerJoin(users, eq(users.id, requestStatusHistory.changedByUserId))
      .where(eq(requestStatusHistory.requestId, id))
      .orderBy(requestStatusHistory.eventNumber)
      .all();
  }
}
