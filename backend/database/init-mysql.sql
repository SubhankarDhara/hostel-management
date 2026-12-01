-- HostelHub MySQL 8.x Initialization Script
-- Run this in MySQL Workbench or via mysql CLI as root:
--   mysql -u root -p < database/init-mysql.sql

CREATE DATABASE IF NOT EXISTS hostelhub
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'hostelhub_app'@'localhost' IDENTIFIED BY 'hostelhub_dev_pwd';
CREATE USER IF NOT EXISTS 'hostelhub_app'@'127.0.0.1' IDENTIFIED BY 'hostelhub_dev_pwd';
CREATE USER IF NOT EXISTS 'hostelhub_app'@'::1' IDENTIFIED BY 'hostelhub_dev_pwd';

GRANT ALL PRIVILEGES ON hostelhub.* TO 'hostelhub_app'@'localhost';
GRANT ALL PRIVILEGES ON hostelhub.* TO 'hostelhub_app'@'127.0.0.1';
GRANT ALL PRIVILEGES ON hostelhub.* TO 'hostelhub_app'@'::1';

FLUSH PRIVILEGES;
