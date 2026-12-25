-- Optional database creation for administrators of isolated local instances.
-- Provision the application user separately. Compose does this automatically.
CREATE DATABASE IF NOT EXISTS petclinic CHARACTER SET utf8mb4;
