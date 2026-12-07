-- =====================================================================
-- Academic ERP - Use case 3.5 Faculty View Salary History
-- alter_salary_tables.sql
--
-- Adds foreign keys, unique keys, check constraints and indexes to the
-- tables made by create_salary_tables.sql. Run it once, after that script.
-- =====================================================================

-- ---------------------------------------------------------------------
-- departments
-- ---------------------------------------------------------------------
ALTER TABLE departments
    ADD CONSTRAINT uq_departments_name UNIQUE (name),
    ADD CONSTRAINT chk_departments_capacity CHECK (capacity > 0);

-- ---------------------------------------------------------------------
-- employees
-- A department that still has employees cannot be deleted (RESTRICT);
-- if a department id ever changes, employees follow it (CASCADE).
-- ---------------------------------------------------------------------
ALTER TABLE employees
    ADD CONSTRAINT uq_employees_email UNIQUE (email),
    ADD CONSTRAINT chk_employees_role CHECK (role IN ('ADMIN', 'FACULTY')),
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE;

-- ---------------------------------------------------------------------
-- employee_salary
-- Salary rows are financial records, so an employee with salary
-- history cannot be deleted (RESTRICT).
-- ---------------------------------------------------------------------
ALTER TABLE employee_salary
    ADD CONSTRAINT fk_employee_salary_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    -- one disbursement per employee per month
    ADD CONSTRAINT uq_employee_salary_month UNIQUE (employee_id, salary_month),
    ADD CONSTRAINT chk_salary_month_first_day CHECK (DAYOFMONTH(salary_month) = 1),
    ADD CONSTRAINT chk_salary_basic_positive CHECK (basic_pay > 0),
    ADD CONSTRAINT chk_salary_allowances CHECK (allowances >= 0),
    ADD CONSTRAINT chk_salary_deductions CHECK (deductions >= 0),
    ADD CONSTRAINT chk_salary_net_amount CHECK (amount = basic_pay + allowances - deductions),
    ADD CONSTRAINT chk_salary_net_not_negative CHECK (amount >= 0),
    ADD CONSTRAINT chk_salary_paid_after_month CHECK (payment_date >= salary_month);

-- History is usually read newest first, so index the payment date.
CREATE INDEX idx_employee_salary_payment_date ON employee_salary (payment_date);
