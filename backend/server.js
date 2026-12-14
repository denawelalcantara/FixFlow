import express from "express";
import { openDatabase } from "./db/connection.js";
import { requestStatusHistory, serviceRequests, services, users } from "./db/schema.js";

const db = openDatabase();
const app = express();
app.get("/health", (_request, response) => {
  try {
    for (const table of [users, services, serviceRequests, requestStatusHistory]) {
      db.select().from(table).limit(1).all();
    }
  } catch (error) {
    console.error("Database health check failed:", error);
    return response.status(503).json({ status: "unavailable" });
  }

  return response.status(200).json({ status: "ok" });
});

const port = Number(process.env.PORT ?? 3000);
const server = app.listen(port, "0.0.0.0", (error) => {
  if (error) throw error;
  console.log(`FixFlow API listening on port ${server.address().port}`);
});
