-- Initial schema for APG application (generated to match JPA entities)
-- This migration creates core tables used by the application. Adjust types/constraints for your
-- target production database if necessary.

-- Employees
CREATE TABLE IF NOT EXISTS employees (
  serial_number INT NOT NULL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  category VARCHAR(128),
  cnps VARCHAR(128)
);

-- Income information (monthly)
CREATE TABLE IF NOT EXISTS income_information (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  serial_number INT NOT NULL,
  period VARCHAR(64),
  days_worked INT,
  basic_salary DOUBLE,
  seniority_bonus DOUBLE,
  rent DOUBLE,
  gross_salary DOUBLE,
  CONSTRAINT fk_income_employee FOREIGN KEY (serial_number) REFERENCES employees(serial_number) ON DELETE CASCADE
);

-- Tax information (monthly)
CREATE TABLE IF NOT EXISTS tax_information (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  serial_number INT NOT NULL,
  period VARCHAR(64),
  social_insurance_tax DOUBLE,
  personal_income_tax DOUBLE,
  additional_council_tax DOUBLE,
  land_bank_tax DOUBLE,
  crtv_tax DOUBLE,
  local_development_tax DOUBLE,
  CONSTRAINT fk_tax_employee FOREIGN KEY (serial_number) REFERENCES employees(serial_number) ON DELETE CASCADE
);

-- Company settings (single-row configuration)
CREATE TABLE IF NOT EXISTS company_settings (
  id BIGINT PRIMARY KEY,
  company_name VARCHAR(255),
  employer_cnps VARCHAR(128),
  employer_tax_no VARCHAR(128),
  reference_prefix VARCHAR(64)
);

-- Users and roles
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  department VARCHAR(127)
);

-- Simple user_roles join table for storing ENUM values as strings
CREATE TABLE IF NOT EXISTS user_roles (
  user_id BIGINT NOT NULL,
  role VARCHAR(50) NOT NULL,
  CONSTRAINT fk_userroles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  PRIMARY KEY (user_id, role)
);

-- Optional indices used by queries
CREATE INDEX IF NOT EXISTS idx_income_period ON income_information (period);
CREATE INDEX IF NOT EXISTS idx_tax_period ON tax_information (period);
CREATE INDEX IF NOT EXISTS idx_employees_name ON employees (name);
