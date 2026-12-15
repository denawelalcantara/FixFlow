import { createHash, randomBytes, randomUUID, scrypt, timingSafeEqual } from "node:crypto";
import { promisify } from "node:util";
import { and, eq, gt, lte, sql } from "drizzle-orm";
import { sessions, users } from "../db/schema.js";
import { HttpError } from "../errors.js";

const deriveKey = promisify(scrypt);
const scryptOptions = { N: 32768, r: 8, p: 3, maxmem: 64 * 1024 * 1024 };
const dummyPasswordHash = `${"00".repeat(16)}:${"00".repeat(64)}`;
const sessionDurationMs = 24 * 60 * 60 * 1000;
const profile = {
  id: users.id,
  fullName: users.fullName,
  email: users.email,
  role: users.role,
  createdAt: users.createdAt,
};

export class IdentityService {
  #db;

  constructor(db) {
    this.#db = db;
  }

  async register({ fullName, email, password, role }) {
    const passwordHash = await this.#hashPassword(password);

    try {
      return this.#db.transaction((tx) => {
        const user = tx.insert(users).values({
          id: randomUUID(),
          fullName,
          email,
          passwordHash,
          role,
          createdAt: new Date().toISOString(),
        }).returning(profile).get();
        return { user, ...this.#createSession(tx, user.id) };
      });
    } catch (error) {
      if (error.code === "SQLITE_CONSTRAINT_UNIQUE" && error.message.includes("users_normalized_email_unique")) {
        throw new HttpError(409, "El correo ya está registrado.");
      }
      throw error;
    }
  }

  async login({ email, password }) {
    const account = this.#db.select({ ...profile, passwordHash: users.passwordHash })
      .from(users)
      .where(eq(sql`lower(trim(${users.email}))`, email))
      .get();

    const valid = await this.#matchesPassword(password, account?.passwordHash ?? dummyPasswordHash);
    if (!account || !valid) throw new HttpError(401, "Correo o contraseña incorrectos.");

    const { passwordHash, ...user } = account;
    return { user, ...this.#db.transaction((tx) => this.#createSession(tx, user.id)) };
  }

  authenticate(token) {
    const user = this.#db.select(profile)
      .from(sessions)
      .innerJoin(users, eq(users.id, sessions.userId))
      .where(and(eq(sessions.tokenHash, this.#hashToken(token)), gt(sessions.expiresAt, new Date().toISOString())))
      .get();
    if (!user) throw new HttpError(401, "La sesión no es válida o ha expirado.");
    return user;
  }

  revoke(token) {
    this.#db.delete(sessions).where(eq(sessions.tokenHash, this.#hashToken(token))).run();
  }

  #createSession(tx, userId) {
    const now = new Date();
    const token = randomBytes(32).toString("base64url");
    const expiresAt = new Date(now.getTime() + sessionDurationMs).toISOString();
    tx.delete(sessions).where(lte(sessions.expiresAt, now.toISOString())).run();
    tx.insert(sessions).values({ tokenHash: this.#hashToken(token), userId, expiresAt }).run();
    return { token, expiresAt };
  }

  #hashToken(token) {
    return createHash("sha256").update(token).digest("hex");
  }

  async #hashPassword(password) {
    const salt = randomBytes(16);
    const key = await deriveKey(password, salt, 64, scryptOptions);
    return `${salt.toString("hex")}:${key.toString("hex")}`;
  }

  async #matchesPassword(password, passwordHash) {
    if (!/^[a-f0-9]{32}:[a-f0-9]{128}$/u.test(passwordHash)) return false;
    const [salt, storedKey] = passwordHash.split(":");
    const key = await deriveKey(password, Buffer.from(salt, "hex"), 64, scryptOptions);
    return timingSafeEqual(key, Buffer.from(storedKey, "hex"));
  }
}
