CREATE TABLE `request_status_history` (
	`id` text PRIMARY KEY NOT NULL,
	`request_id` text NOT NULL,
	`event_number` integer NOT NULL,
	`previous_status` text,
	`new_status` text NOT NULL,
	`changed_by_user_id` text NOT NULL,
	`changed_at` text NOT NULL,
	FOREIGN KEY (`request_id`) REFERENCES `service_requests`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`changed_by_user_id`) REFERENCES `users`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "request_status_history_event_number_positive" CHECK(typeof("request_status_history"."event_number") = 'integer' AND "request_status_history"."event_number" > 0),
	CONSTRAINT "request_status_history_previous_status_valid" CHECK("request_status_history"."previous_status" IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'IN_PROGRESS', 'COMPLETED')),
	CONSTRAINT "request_status_history_new_status_valid" CHECK("request_status_history"."new_status" IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'IN_PROGRESS', 'COMPLETED')),
	CONSTRAINT "request_status_history_initial_event" CHECK(
    ("request_status_history"."event_number" = 1 AND "request_status_history"."previous_status" IS NULL AND "request_status_history"."new_status" = 'PENDING')
    OR ("request_status_history"."event_number" > 1 AND "request_status_history"."previous_status" IS NOT NULL)
  )
);
--> statement-breakpoint
CREATE UNIQUE INDEX `request_status_history_request_event_unique` ON `request_status_history` (`request_id`,`event_number`);--> statement-breakpoint
CREATE TABLE `service_requests` (
	`id` text PRIMARY KEY NOT NULL,
	`service_id` text NOT NULL,
	`requester_id` text NOT NULL,
	`description` text NOT NULL,
	`status` text DEFAULT 'PENDING' NOT NULL,
	`created_at` text NOT NULL,
	`updated_at` text NOT NULL,
	FOREIGN KEY (`service_id`) REFERENCES `services`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`requester_id`) REFERENCES `users`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "service_requests_status_valid" CHECK("service_requests"."status" IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'IN_PROGRESS', 'COMPLETED'))
);
--> statement-breakpoint
CREATE INDEX `service_requests_requester_id_idx` ON `service_requests` (`requester_id`);--> statement-breakpoint
CREATE INDEX `service_requests_service_id_idx` ON `service_requests` (`service_id`);--> statement-breakpoint
CREATE TABLE `services` (
	`id` text PRIMARY KEY NOT NULL,
	`provider_id` text NOT NULL,
	`title` text NOT NULL,
	`description` text NOT NULL,
	`is_active` integer DEFAULT true NOT NULL,
	`created_at` text NOT NULL,
	`updated_at` text NOT NULL,
	FOREIGN KEY (`provider_id`) REFERENCES `users`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "services_title_length" CHECK(length("services"."title") <= 120),
	CONSTRAINT "services_is_active_valid" CHECK("services"."is_active" IN (0, 1))
);
--> statement-breakpoint
CREATE INDEX `services_provider_id_idx` ON `services` (`provider_id`);--> statement-breakpoint
CREATE TABLE `users` (
	`id` text PRIMARY KEY NOT NULL,
	`full_name` text NOT NULL,
	`email` text NOT NULL,
	`password_hash` text NOT NULL,
	`role` text NOT NULL,
	`created_at` text NOT NULL,
	CONSTRAINT "users_full_name_length" CHECK(length("users"."full_name") <= 120),
	CONSTRAINT "users_email_length" CHECK(length("users"."email") <= 254),
	CONSTRAINT "users_role_valid" CHECK("users"."role" IN ('REQUESTER', 'SERVICE_PROVIDER'))
);
--> statement-breakpoint
CREATE UNIQUE INDEX `users_normalized_email_unique` ON `users` (lower(trim("email")));