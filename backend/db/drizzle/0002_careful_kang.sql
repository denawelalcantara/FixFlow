CREATE TABLE `notifications` (
	`id` text PRIMARY KEY NOT NULL,
	`recipient_id` text NOT NULL,
	`title` text NOT NULL,
	`message` text NOT NULL,
	`request_id` text,
	`created_at` text NOT NULL,
	`read_at` text,
	FOREIGN KEY (`recipient_id`) REFERENCES `users`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`request_id`) REFERENCES `service_requests`(`id`) ON UPDATE no action ON DELETE no action
);
--> statement-breakpoint
CREATE INDEX `notifications_recipient_created_idx` ON `notifications` (`recipient_id`,`created_at`);--> statement-breakpoint
ALTER TABLE `service_requests` ADD `address` text DEFAULT '' NOT NULL;--> statement-breakpoint
ALTER TABLE `service_requests` ADD `payment_method` text;--> statement-breakpoint
ALTER TABLE `service_requests` ADD `payment_reference` text;--> statement-breakpoint
ALTER TABLE `service_requests` ADD `payment_confirmed_at` text;--> statement-breakpoint
ALTER TABLE `services` ADD `category` text DEFAULT '' NOT NULL;--> statement-breakpoint
ALTER TABLE `services` ADD `image_url` text DEFAULT '' NOT NULL;--> statement-breakpoint
ALTER TABLE `services` ADD `price_estimate` text DEFAULT '' NOT NULL;--> statement-breakpoint
ALTER TABLE `services` ADD `duration_estimate` text DEFAULT '' NOT NULL;