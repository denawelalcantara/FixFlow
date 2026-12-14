import { mkdirSync } from "node:fs";
import { dirname, join } from "node:path";
import Database from "better-sqlite3";
import { drizzle } from "drizzle-orm/better-sqlite3";
import { migrate } from "drizzle-orm/better-sqlite3/migrator";

export function openDatabase() {
  const databasePath = process.env.DATABASE_PATH ?? join(import.meta.dirname, "..", "data", "fixflow.sqlite");
  mkdirSync(dirname(databasePath), { recursive: true });

  const sqlite = new Database(databasePath);
  sqlite.pragma("foreign_keys = ON");
  const db = drizzle(sqlite);
  migrate(db, { migrationsFolder: join(import.meta.dirname, "..", "drizzle") });
  return db;
}
