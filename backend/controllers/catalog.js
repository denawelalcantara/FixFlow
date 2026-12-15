import { Router } from "express";
import { HttpError } from "../errors.js";
import { readObject, readText } from "./validation.js";

function readDetails({ category, imageUrl, priceEstimate, durationEstimate }) {
  const details = {};
  for (const [field, value, limit] of [
    ["category", category, 80],
    ["imageUrl", imageUrl, 2048],
    ["priceEstimate", priceEstimate, 80],
    ["durationEstimate", durationEstimate, 80],
  ]) {
    if (value === undefined) continue;
    details[field] = typeof value === "string" && !value.trim() ? "" : readText(value, field, limit);
  }
  if (details.imageUrl) {
    let url;
    try {
      url = new URL(details.imageUrl);
    } catch {
      throw new HttpError(400, "La imagen debe tener una URL HTTPS válida.");
    }
    if (url.protocol !== "https:" || url.username || url.password) {
      throw new HttpError(400, "La imagen debe tener una URL HTTPS válida.");
    }
  }
  return details;
}

export class CatalogController {
  #catalog;

  constructor(catalog) {
    this.#catalog = catalog;
    this.router = Router()
      .get("/", this.#list.bind(this))
      .get("/mine", this.#listOwn.bind(this))
      .get("/:id", this.#get.bind(this))
      .post("/", this.#publish.bind(this))
      .patch("/:id", this.#edit.bind(this))
      .delete("/:id", this.#deactivate.bind(this));
  }

  #list(_request, response) {
    response.json(this.#catalog.listActive());
  }

  #listOwn(request, response) {
    response.json(this.#catalog.listOwn(request.user));
  }

  #get(request, response) {
    response.json(this.#catalog.getActive(request.params.id));
  }

  #publish(request, response) {
    const body = readObject(request.body);
    const service = this.#catalog.publish(request.user, {
      title: readText(body.title, "title", 120),
      description: readText(body.description, "description", 4000),
      ...readDetails(body),
    });
    response.location(`/api/services/${service.id}`).status(201).json(service);
  }

  #edit(request, response) {
    const body = readObject(request.body);
    const { title, description, isActive } = body;
    const changes = readDetails(body);
    if (title !== undefined) changes.title = readText(title, "title", 120);
    if (description !== undefined) changes.description = readText(description, "description", 4000);
    if (isActive !== undefined) {
      if (typeof isActive !== "boolean") throw new HttpError(400, "isActive debe ser verdadero o falso.");
      changes.isActive = isActive;
    }
    if (Object.keys(changes).length === 0) {
      throw new HttpError(400, "Indica los datos del servicio que deseas actualizar.");
    }
    response.json(this.#catalog.edit(request.user, request.params.id, changes));
  }

  #deactivate(request, response) {
    this.#catalog.deactivate(request.user, request.params.id);
    response.status(204).end();
  }
}
