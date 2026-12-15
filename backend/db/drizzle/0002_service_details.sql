ALTER TABLE `services` ADD `category` text DEFAULT 'Electricidad' NOT NULL;
--> statement-breakpoint
ALTER TABLE `services` ADD `price_estimate` text DEFAULT 'RD$ 1,500' NOT NULL;
--> statement-breakpoint
ALTER TABLE `services` ADD `duration_estimate` text DEFAULT '1 - 2 horas' NOT NULL;
