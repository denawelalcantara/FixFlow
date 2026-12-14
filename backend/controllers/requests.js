import { Router } from "express";
import { readObject, readText } from "./validation.js";

export class RequestsController {
  #requests;
  #tracking;

  constructor(requests, tracking) {
    this.#requests = requests;
    this.#tracking = tracking;
    this.router = Router()
      .get("/", this.#list.bind(this))
      .post("/", this.#create.bind(this))
      .get("/:id", this.#get.bind(this))
      .get("/:id/history", this.#history.bind(this))
      .patch("/:id/status", this.#changeStatus.bind(this));
  }

  #list(request, response) {
    response.json(this.#requests.list(request.user));
  }

  #create(request, response) {
    const { serviceId, description } = readObject(request.body);
    const serviceRequest = this.#requests.create(request.user, {
      serviceId: readText(serviceId, "serviceId", 120),
      description: readText(description, "description", 4000),
    });
    response.location(`/api/requests/${serviceRequest.id}`).status(201).json(serviceRequest);
  }

  #get(request, response) {
    response.json(this.#requests.get(request.user, request.params.id));
  }

  #history(request, response) {
    response.json(this.#tracking.listHistory(request.user, request.params.id));
  }

  #changeStatus(request, response) {
    const { action } = readObject(request.body);
    response.json(this.#requests.changeStatus(request.user, request.params.id, readText(action, "action", 16)));
  }
}
