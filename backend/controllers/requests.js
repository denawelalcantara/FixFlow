import { Router } from "express";
import { HttpError } from "../errors.js";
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
      .patch("/:id/status", this.#changeStatus.bind(this))
      .post("/:id/payment", this.#submitPayment.bind(this))
      .patch("/:id/payment/confirm", this.#confirmPayment.bind(this));
  }

  #list(request, response) {
    response.json(this.#requests.list(request.user));
  }

  #create(request, response) {
    const { serviceId, description, address } = readObject(request.body);
    const serviceRequest = this.#requests.create(request.user, {
      serviceId: readText(serviceId, "serviceId", 120),
      description: readText(description, "description", 4000),
      address: address === undefined ? "" : readText(address, "address", 300),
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

  #submitPayment(request, response) {
    const { method, reference } = readObject(request.body);
    if (!["Efectivo", "Transferencia", "Tarjeta"].includes(method)) {
      throw new HttpError(400, "Selecciona un método de pago válido.");
    }
    const referenceCode = reference === undefined || reference === "" ? "" : readText(reference, "reference", 80);
    response.json(this.#requests.submitPayment(request.user, request.params.id, { method, reference: referenceCode }));
  }

  #confirmPayment(request, response) {
    response.json(this.#requests.confirmPayment(request.user, request.params.id));
  }
}
