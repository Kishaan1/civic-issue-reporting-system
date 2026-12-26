-- Crowdsourced Civic Issue Reporting and Resolution System (SIH25031)
-- Optional: the backend creates these tables automatically (spring.jpa.hibernate.ddl-auto=update).
-- Use this script for manual setup or review; then start the backend with DDL_AUTO=none.
CREATE DATABASE IF NOT EXISTS civic_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE civic_db;

CREATE TABLE IF NOT EXISTS users (
  user_id       BIGINT       NOT NULL AUTO_INCREMENT,
  name          VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role          VARCHAR(20)  NOT NULL,
  created_at    DATETIME(6)  NOT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_users_email (email),
  CONSTRAINT chk_users_role CHECK (role IN ('CITIZEN','ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS complaints (
  complaint_id   BIGINT        NOT NULL AUTO_INCREMENT,
  reference_code VARCHAR(40)   NOT NULL,
  user_id        BIGINT        NOT NULL,
  title          VARCHAR(150)  NOT NULL,
  category       VARCHAR(30)   NOT NULL,
  description    VARCHAR(2000) NOT NULL,
  location_text  VARCHAR(255)  NOT NULL,
  image_path     VARCHAR(100)  NULL,
  status         VARCHAR(20)   NOT NULL,
  created_at     DATETIME(6)   NOT NULL,
  updated_at     DATETIME(6)   NOT NULL,
  PRIMARY KEY (complaint_id),
  UNIQUE KEY uk_complaint_reference (reference_code),
  KEY idx_complaint_status (status),
  KEY idx_complaint_category (category),
  KEY idx_complaint_user (user_id),
  CONSTRAINT fk_complaint_user FOREIGN KEY (user_id) REFERENCES users (user_id),
  CONSTRAINT chk_complaint_status CHECK (status IN ('PENDING','UNDER_REVIEW','IN_PROGRESS','RESOLVED','REJECTED'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS complaint_updates (
  update_id       BIGINT       NOT NULL AUTO_INCREMENT,
  complaint_id    BIGINT       NOT NULL,
  updated_by      BIGINT       NOT NULL,
  previous_status VARCHAR(20)  NULL,
  new_status      VARCHAR(20)  NOT NULL,
  remarks         VARCHAR(1000) NULL,
  updated_at      DATETIME(6)  NOT NULL,
  PRIMARY KEY (update_id),
  KEY idx_update_complaint (complaint_id),
  CONSTRAINT fk_update_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (complaint_id) ON DELETE CASCADE,
  CONSTRAINT fk_update_user      FOREIGN KEY (updated_by)   REFERENCES users (user_id)
) ENGINE=InnoDB;

-- Sample/demo data (administrator, demo citizens, 6 complaints) is inserted by the backend on first start
-- (DataSeeder) because passwords must be BCrypt-hashed. Disable with SEED_DEMO=false.
