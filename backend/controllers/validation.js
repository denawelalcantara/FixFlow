import { HttpError } from "../errors.js";

export function readObject(body) {
  if (!body || typeof body !== "object" || Array.isArray(body)) {
    throw new HttpError(400, "El cuerpo debe ser un objeto JSON.");
  }
  return body;
}

export function readText(value, field, maxLength) {
  const text = typeof value === "string" ? value.trim() : "";
  if (!text || text.length > maxLength) {
    throw new HttpError(400, `${field} debe tener entre 1 y ${maxLength} caracteres.`);
  }
  return text;
}
