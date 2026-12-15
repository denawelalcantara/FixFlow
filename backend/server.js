import express from "express";
import { CatalogController } from "./controllers/catalog.js";
import { IdentityController } from "./controllers/identity.js";
import { NotificationsController } from "./controllers/notifications.js";
import { RequestsController } from "./controllers/requests.js";
import { openDatabase } from "./db/connection.js";
import { notifications, requestStatusHistory, serviceRequests, services, sessions, users } from "./db/schema.js";
import { HttpError } from "./errors.js";
import { CatalogService } from "./services/catalog.js";
import { IdentityService } from "./services/identity.js";
import { NotificationService } from "./services/notifications.js";
import { RequestService } from "./services/requests.js";
import { TrackingService } from "./services/tracking.js";

const db = openDatabase();
const identityController = new IdentityController(new IdentityService(db));
const catalogController = new CatalogController(new CatalogService(db));
const requestService = new RequestService(db);
const requestsController = new RequestsController(requestService, new TrackingService(db, requestService));
const notificationsController = new NotificationsController(new NotificationService(db));

const app = express();
app.get("/health", (_request, response) => {
  try {
    for (const table of [users, sessions, services, serviceRequests, requestStatusHistory, notifications]) {
      db.select().from(table).limit(1).all();
    }
  } catch (error) {
    console.error("Database health check failed:", error);
    return response.status(503).json({ status: "unavailable" });
  }

  return response.status(200).json({ status: "ok" });
});

const api = express.Router();
api.use((_request, response, next) => {
  response.set("Cache-Control", "no-store");
  next();
});
api.use(express.json({ limit: "32kb" }));
api.use("/auth", identityController.router);
api.use("/services", identityController.requireAuthentication, catalogController.router);
api.use("/requests", identityController.requireAuthentication, requestsController.router);
api.use("/notifications", identityController.requireAuthentication, notificationsController.router);
api.use((_request, response) => response.status(404).json({ error: "Ruta no encontrada." }));
app.use("/api", api);

app.use((error, _request, response, next) => {
  if (response.headersSent) return next(error);
  if (error instanceof HttpError) return response.status(error.status).json({ error: error.message });
  if (error.type === "entity.parse.failed") {
    return response.status(400).json({ error: "El cuerpo JSON no es válido." });
  }
  if (error.type === "entity.too.large") {
    return response.status(413).json({ error: "El cuerpo supera el tamaño permitido." });
  }
  if (error.status === 400 || error.status === 415) {
    return response.status(error.status).json({ error: "La solicitud HTTP no es válida." });
  }
  if (error.code === "SQLITE_BUSY") {
    return response.set("Retry-After", "1").status(503).json({ error: "La base de datos está ocupada." });
  }
  console.error("Request failed:", error.code ?? error.name);
  return response.status(500).json({ error: "Ocurrió un error interno." });
});

const port = Number(process.env.PORT ?? 3000);
const server = app.listen(port, "0.0.0.0", (error) => {
  if (error) throw error;
  console.log(`FixFlow API listening on port ${server.address().port}`);
});
