-- =====================================================================
-- Academic ERP - Use case 3.5 Faculty View Salary History
-- create_salary_tables.sql
--
-- Creates the three tables this use case needs, with primary keys only.
-- Foreign keys, unique keys, checks and indexes are added separately in
-- alter_salary_tables.sql, so tables can be created in any order.
--
-- Run order:
--   1. create_salary_tables.sql
--   2. alter_salary_tables.sql
--   3. insert_salary_data.sql
--
-- Target: MySQL 8.0.16+ (CHECK constraints are enforced from 8.0.16).
-- Run inside the application database, e.g.
--   mysql -u root -p academic_erp < create_salary_tables.sql
-- =====================================================================

-- Drop child tables first so the script can be re-run.
DROP TABLE IF EXISTS employee_salary;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- ---------------------------------------------------------------------
-- departments: university departments such as Admin, Accounts, CSE.
-- ---------------------------------------------------------------------
CREATE TABLE departments (
    department_id   INT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(50)  NOT NULL,
    capacity        INT          NOT NULL,
    CONSTRAINT pk_departments PRIMARY KEY (department_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- employees: every staff member, faculty included.
-- role decides what the person may do in the application:
--   ADMIN   - manages salary records of other employees
--   FACULTY - views own salary history and downloads slips
-- photograph_path stores a file path, never the image itself (no BLOB).
-- ---------------------------------------------------------------------
CREATE TABLE employees (
    employee_id     INT           NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)   NOT NULL,
    last_name       VARCHAR(50)   NULL,
    email           VARCHAR(100)  NOT NULL,
    title           VARCHAR(50)   NULL,
    photograph_path VARCHAR(255)  NULL,
    department      INT           NULL,
    role            VARCHAR(20)   NOT NULL DEFAULT 'FACULTY',
    CONSTRAINT pk_employees PRIMARY KEY (employee_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- employee_salary: one row per salary disbursement (one per month).
-- salary_month is always the first day of the month the pay is for.
-- amount is the net pay: basic_pay + allowances - deductions.
-- ---------------------------------------------------------------------
CREATE TABLE employee_salary (
    id              INT            NOT NULL AUTO_INCREMENT,
    employee_id     INT            NOT NULL,
    salary_month    DATE           NOT NULL,
    payment_date    DATE           NOT NULL,
    basic_pay       DECIMAL(12, 2) NOT NULL,
    allowances      DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    deductions      DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    amount          DECIMAL(12, 2) NOT NULL,
    description     VARCHAR(255)   NULL,
    CONSTRAINT pk_employee_salary PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
