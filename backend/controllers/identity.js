import { Router } from "express";
import { rateLimit } from "express-rate-limit";
import { HttpError } from "../errors.js";
import { readObject, readText } from "./validation.js";

export class IdentityController {
  #identity;

  constructor(identity) {
    this.#identity = identity;
    this.requireAuthentication = this.requireAuthentication.bind(this);
    const limitAuthAttempts = rateLimit({
      windowMs: 15 * 60 * 1000,
      limit: 30,
      standardHeaders: "draft-8",
      legacyHeaders: false,
      message: { error: "Demasiados intentos. Intenta de nuevo más tarde." },
    });

    this.router = Router()
      .post("/register", limitAuthAttempts, this.#register.bind(this))
      .post("/login", limitAuthAttempts, this.#login.bind(this))
      .post("/logout", this.#logout.bind(this))
      .get("/me", this.requireAuthentication, this.#profile);
  }

  requireAuthentication(request, _response, next) {
    request.user = this.#identity.authenticate(this.#readToken(request));
    next();
  }

  #readToken(request) {
    const match = /^Bearer +([A-Za-z0-9_-]{43})$/iu.exec(request.get("authorization") ?? "");
    if (!match) throw new HttpError(401, "Se requiere un token de sesión.");
    return match[1];
  }

  #logout(request, response) {
    this.#identity.revoke(this.#readToken(request));
    response.status(204).end();
  }

  async #register(request, response) {
    const { fullName, email, password, role } = readObject(request.body);
    if (role !== "REQUESTER" && role !== "SERVICE_PROVIDER") {
      throw new HttpError(400, "El rol debe ser REQUESTER o SERVICE_PROVIDER.");
    }
    const result = await this.#identity.register({
      fullName: readText(fullName, "fullName", 120),
      email: this.#readEmail(email),
      password: this.#readPassword(password, 6),
      role,
    });
    response.status(201).json(result);
  }

  async #login(request, response) {
    const { email, password } = readObject(request.body);
    const result = await this.#identity.login({
      email: this.#readEmail(email),
      password: this.#readPassword(password, 1),
    });
    response.json(result);
  }

  #profile(request, response) {
    response.json(request.user);
  }

  #readEmail(value) {
    const email = readText(value, "email", 254).toLowerCase();
    if (!/^[^\s@\p{Cc}]+@[^\s@\p{Cc}]+\.[^\s@\p{Cc}]+$/u.test(email)) {
      throw new HttpError(400, "El correo no es válido.");
    }
    return email;
  }

  #readPassword(value, minLength) {
    if (typeof value !== "string" || value.length < minLength || value.length > 128) {
      throw new HttpError(400, `La contraseña debe tener entre ${minLength} y 128 caracteres.`);
    }
    return value;
  }
}
