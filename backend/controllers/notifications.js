import { Router } from "express";

export class NotificationsController {
  constructor(service) {
    this.router = Router()
      .get("/", (request, response) => response.json(service.list(request.user)))
      .patch("/read-all", (request, response) => {
        service.markAllRead(request.user);
        response.status(204).end();
      })
      .patch("/:id/read", (request, response) => {
        service.markRead(request.user, request.params.id);
        response.status(204).end();
      });
  }
}
