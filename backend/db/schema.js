import { sql } from "drizzle-orm";
import {
  check,
  index,
  integer,
  sqliteTable,
  text,
  uniqueIndex,
} from "drizzle-orm/sqlite-core";

const statuses = sql`'PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'IN_PROGRESS', 'COMPLETED'`;

export const users = sqliteTable("users", {
  id: text("id").primaryKey().notNull(),
  fullName: text("full_name").notNull(),
  email: text("email").notNull(),
  passwordHash: text("password_hash").notNull(),
  role: text("role").notNull(),
  createdAt: text("created_at").notNull(),
}, (table) => [
  uniqueIndex("users_normalized_email_unique").on(sql`lower(trim(${table.email}))`),
  check("users_full_name_length", sql`length(${table.fullName}) <= 120`),
  check("users_email_length", sql`length(${table.email}) <= 254`),
  check("users_role_valid", sql`${table.role} IN ('REQUESTER', 'SERVICE_PROVIDER')`),
]);

export const sessions = sqliteTable("sessions", {
  tokenHash: text("token_hash").primaryKey().notNull(),
  userId: text("user_id").notNull().references(() => users.id),
  expiresAt: text("expires_at").notNull(),
}, (table) => [
  index("sessions_expires_at_idx").on(table.expiresAt),
]);

export const services = sqliteTable("services", {
  id: text("id").primaryKey().notNull(),
  providerId: text("provider_id").notNull().references(() => users.id),
  title: text("title").notNull(),
  description: text("description").notNull(),
  category: text("category").notNull().default(""),
  imageUrl: text("image_url").notNull().default(""),
  priceEstimate: text("price_estimate").notNull().default(""),
  durationEstimate: text("duration_estimate").notNull().default(""),
  isActive: integer("is_active", { mode: "boolean" }).notNull().default(true),
  createdAt: text("created_at").notNull(),
  updatedAt: text("updated_at").notNull(),
}, (table) => [
  index("services_provider_id_idx").on(table.providerId),
  check("services_title_length", sql`length(${table.title}) <= 120`),
  check("services_is_active_valid", sql`${table.isActive} IN (0, 1)`),
]);

export const serviceRequests = sqliteTable("service_requests", {
  id: text("id").primaryKey().notNull(),
  serviceId: text("service_id").notNull().references(() => services.id),
  requesterId: text("requester_id").notNull().references(() => users.id),
  description: text("description").notNull(),
  address: text("address").notNull().default(""),
  status: text("status").notNull().default("PENDING"),
  paymentMethod: text("payment_method"),
  paymentReference: text("payment_reference"),
  paymentConfirmedAt: text("payment_confirmed_at"),
  createdAt: text("created_at").notNull(),
  updatedAt: text("updated_at").notNull(),
}, (table) => [
  index("service_requests_requester_id_idx").on(table.requesterId),
  index("service_requests_service_id_idx").on(table.serviceId),
  check("service_requests_status_valid", sql`${table.status} IN (${statuses})`),
]);

export const requestStatusHistory = sqliteTable("request_status_history", {
  id: text("id").primaryKey().notNull(),
  requestId: text("request_id").notNull().references(() => serviceRequests.id),
  eventNumber: integer("event_number").notNull(),
  previousStatus: text("previous_status"),
  newStatus: text("new_status").notNull(),
  changedByUserId: text("changed_by_user_id").notNull().references(() => users.id),
  changedAt: text("changed_at").notNull(),
}, (table) => [
  uniqueIndex("request_status_history_request_event_unique").on(table.requestId, table.eventNumber),
  check("request_status_history_event_number_positive", sql`typeof(${table.eventNumber}) = 'integer' AND ${table.eventNumber} > 0`),
  check("request_status_history_previous_status_valid", sql`${table.previousStatus} IN (${statuses})`),
  check("request_status_history_new_status_valid", sql`${table.newStatus} IN (${statuses})`),
  check("request_status_history_initial_event", sql`
    (${table.eventNumber} = 1 AND ${table.previousStatus} IS NULL AND ${table.newStatus} = 'PENDING')
    OR (${table.eventNumber} > 1 AND ${table.previousStatus} IS NOT NULL)
  `),
]);

export const notifications = sqliteTable("notifications", {
  id: text("id").primaryKey().notNull(),
  recipientId: text("recipient_id").notNull().references(() => users.id),
  title: text("title").notNull(),
  message: text("message").notNull(),
  requestId: text("request_id").references(() => serviceRequests.id),
  createdAt: text("created_at").notNull(),
  readAt: text("read_at"),
}, (table) => [
  index("notifications_recipient_created_idx").on(table.recipientId, table.createdAt),
]);
