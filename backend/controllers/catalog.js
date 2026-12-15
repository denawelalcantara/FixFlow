import { Router } from "express";
import { HttpError } from "../errors.js";
import { readObject, readText } from "./validation.js";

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
    const { title, description, category, priceEstimate, durationEstimate } = readObject(request.body);
    const service = this.#catalog.publish(request.user, {
      title: readText(title, "title", 120),
      description: readText(description, "description", 4000),
      category: category === undefined ? undefined : readText(category, "category", 60),
      priceEstimate: priceEstimate === undefined ? undefined : readText(priceEstimate, "priceEstimate", 60),
      durationEstimate: durationEstimate === undefined ? undefined : readText(durationEstimate, "durationEstimate", 60),
    });
    response.location(`/api/services/${service.id}`).status(201).json(service);
  }

  #edit(request, response) {
    const { title, description, category, priceEstimate, durationEstimate, isActive } = readObject(request.body);
    const changes = {};
    if (category !== undefined) changes.category = readText(category, "category", 60);
    if (priceEstimate !== undefined) changes.priceEstimate = readText(priceEstimate, "priceEstimate", 60);
    if (durationEstimate !== undefined) changes.durationEstimate = readText(durationEstimate, "durationEstimate", 60);
    if (isActive !== undefined) {
      if (typeof isActive !== "boolean") throw new HttpError(400, "isActive debe ser verdadero o falso.");
      changes.isActive = isActive;
    }
    if (title !== undefined) changes.title = readText(title, "title", 120);
    if (description !== undefined) changes.description = readText(description, "description", 4000);
    if (Object.keys(changes).length === 0) {
      throw new HttpError(400, "Indica qué campo del servicio quieres actualizar.");
    }
    response.json(this.#catalog.edit(request.user, request.params.id, changes));
  }

  #deactivate(request, response) {
    this.#catalog.deactivate(request.user, request.params.id);
    response.status(204).end();
  }
}
