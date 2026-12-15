// Datos de ejemplo para la demo. Uso: npm run seed  (es seguro ejecutarlo más de una vez)
import { eq, sql } from "drizzle-orm";
import { openDatabase } from "./db/connection.js";
import { services, users } from "./db/schema.js";
import { CatalogService } from "./services/catalog.js";
import { IdentityService } from "./services/identity.js";

const db = openDatabase();
const identity = new IdentityService(db);
const catalog = new CatalogService(db);

const accounts = [
  { fullName: "Sofía Mendoza Ríos", email: "sofia.mendoza@correo.com", password: "FixFlow2026", role: "REQUESTER" },
  { fullName: "Carlos Méndez Torres", email: "carlos.mendez@fixflow.do", password: "FixFlow2026", role: "SERVICE_PROVIDER" },
  { fullName: "Elena Vargas", email: "elena.vargas@fixflow.do", password: "FixFlow2026", role: "SERVICE_PROVIDER" },
  { fullName: "Roberto Salinas", email: "roberto.salinas@fixflow.do", password: "FixFlow2026", role: "SERVICE_PROVIDER" },
  { fullName: "Lucía Paredes", email: "lucia.paredes@fixflow.do", password: "FixFlow2026", role: "SERVICE_PROVIDER" },
];

const catalogByProvider = {
  "carlos.mendez@fixflow.do": [
    ["Reparación de aire acondicionado", "Diagnóstico, carga de gas, limpieza de filtros y fugas.", "Climatización", "RD$ 1,800", "1 - 3 horas"],
  ],
  "elena.vargas@fixflow.do": [
    ["Instalación y reparación eléctrica", "Cableado, breakers, tomacorrientes y revisión de cortocircuitos.", "Electricidad", "RD$ 1,500", "1 - 2 horas"],
  ],
  "roberto.salinas@fixflow.do": [
    ["Reparación de computadoras", "Formateo, limpieza, cambio de piezas y eliminación de virus.", "Cómputo", "RD$ 1,200", "2 - 4 horas"],
  ],
  "lucia.paredes@fixflow.do": [
    ["Plomería y reparación de fugas", "Tuberías, grifos, inodoros y detección de fugas de agua.", "Plomería", "RD$ 1,400", "1 - 2 horas"],
    ["Reparación de lavadoras y neveras", "Diagnóstico y reparación de electrodomésticos del hogar.", "Electrodomésticos", "RD$ 1,600", "1 - 3 horas"],
  ],
};

for (const account of accounts) {
  try {
    await identity.register(account);
    console.log(`+ usuario ${account.email}`);
  } catch (error) {
    if (error.status !== 409) throw error;
  }
}

for (const [email, items] of Object.entries(catalogByProvider)) {
  const provider = db.select().from(users).where(eq(sql`lower(trim(${users.email}))`, email)).get();
  const existing = new Set(db.select({ title: services.title }).from(services).where(eq(services.providerId, provider.id)).all().map((s) => s.title));
  for (const [title, description, category, priceEstimate, durationEstimate] of items) {
    if (existing.has(title)) continue;
    catalog.publish(provider, { title, description, category, priceEstimate, durationEstimate });
    console.log(`+ servicio ${title}`);
  }
}
console.log("Seed listo.");
