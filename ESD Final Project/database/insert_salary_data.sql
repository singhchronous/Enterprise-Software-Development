-- =====================================================================
-- Academic ERP - Use case 3.5 Faculty View Salary History
-- insert_salary_data.sql
--
-- Sample data for the demo. Run after create_ and alter_ scripts.
--
-- >>> EDIT THE TWO LINES BELOW BEFORE RUNNING <<<
-- Put the two separate Google accounts you will log in with during the
-- demo. Use lowercase. The first becomes the ADMIN (Accounts department),
-- the second the FACULTY member (normal user) whose history is shown.
-- =====================================================================
SET @admin_email   = 'pg.shubham.singh@gmail.com';
SET @faculty_email = 'singhshubham5301@gmail.com';

-- ---------------------------------------------------------------------
-- Departments
-- ---------------------------------------------------------------------
INSERT INTO departments (name, capacity) VALUES
    ('Admin',                  10),
    ('Accounts',               10),
    ('Computer Science',       40),
    ('Electronics',            30),
    ('Mathematics and Basic Sciences', 15);

SET @dept_accounts = (SELECT department_id FROM departments WHERE name = 'Accounts');
SET @dept_cse      = (SELECT department_id FROM departments WHERE name = 'Computer Science');
SET @dept_ece      = (SELECT department_id FROM departments WHERE name = 'Electronics');
SET @dept_math     = (SELECT department_id FROM departments
                      WHERE name = 'Mathematics and Basic Sciences');

-- ---------------------------------------------------------------------
-- Employees
-- ---------------------------------------------------------------------
INSERT INTO employees (first_name, last_name, email, title, photograph_path, department, role) VALUES
    ('Shubham', 'Singh', LOWER(@admin_email), 'Accounts Officer',
        'uploads/photos/shubham-singh-admin.jpg', @dept_accounts, 'ADMIN'),
    ('Shubham', 'Singh', LOWER(@faculty_email), 'Assistant Professor',
        'uploads/photos/shubham-singh.jpg', @dept_cse, 'FACULTY'),
    ('Vinayak', 'Vikram Singh', 'vinayak.vikram.singh@gmail.com', 'Professor',
        'uploads/photos/vinayak-vikram-singh.jpg', @dept_cse, 'FACULTY'),
    ('Shruti', 'Sijariya', 'shruti.sijariya@gmail.com', 'Associate Professor',
        'uploads/photos/shruti-sijariya.jpg', @dept_cse, 'FACULTY'),
    ('Agam', 'Gulati', 'agam.gulati@gmail.com', 'Associate Professor',
        'uploads/photos/agam-gulati.jpg', @dept_ece, 'FACULTY'),
    ('Yug', 'Sahni', 'yug.sahni@gmail.com', 'Assistant Professor',
        'uploads/photos/yug-sahni.jpg', @dept_math, 'FACULTY'),
    ('Adhya', 'Jain', 'adhya.jain@gmail.com', 'Assistant Professor',
        NULL, @dept_ece, 'FACULTY');

SET @admin_id = (SELECT employee_id FROM employees WHERE email = LOWER(@admin_email));
SET @fac_id   = (SELECT employee_id FROM employees WHERE email = LOWER(@faculty_email));
SET @vinayak_id = (SELECT employee_id FROM employees WHERE email = 'vinayak.vikram.singh@gmail.com');
SET @shruti_id  = (SELECT employee_id FROM employees WHERE email = 'shruti.sijariya@gmail.com');
SET @agam_id    = (SELECT employee_id FROM employees WHERE email = 'agam.gulati@gmail.com');
SET @yug_id     = (SELECT employee_id FROM employees WHERE email = 'yug.sahni@gmail.com');

-- ---------------------------------------------------------------------
-- Salary history
-- amount = basic_pay + allowances - deductions (checked by the database)
-- ---------------------------------------------------------------------

-- Shubham Singh, faculty account (normal user): 12 months, with an annual increment from July 2026.
INSERT INTO employee_salary
    (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
VALUES
    (@fac_id, '2025-12-01', '2025-12-31', 85000.00, 25500.00,  9200.00, 101300.00, 'Monthly salary'),
    (@fac_id, '2026-01-01', '2026-01-30', 85000.00, 25500.00,  9200.00, 101300.00, 'Monthly salary'),
    (@fac_id, '2026-02-01', '2026-02-27', 85000.00, 25500.00,  9200.00, 101300.00, 'Monthly salary'),
    (@fac_id, '2026-03-01', '2026-03-31', 85000.00, 25500.00, 14200.00,  96300.00, 'Salary (incl. advance tax)'),
    (@fac_id, '2026-04-01', '2026-04-30', 85000.00, 25500.00,  9200.00, 101300.00, 'Monthly salary'),
    (@fac_id, '2026-05-01', '2026-05-29', 85000.00, 25500.00,  9200.00, 101300.00, 'Monthly salary'),
    (@fac_id, '2026-06-01', '2026-06-30', 85000.00, 25500.00,  9200.00, 101300.00, 'Monthly salary'),
    (@fac_id, '2026-07-01', '2026-07-31', 90000.00, 27000.00,  9800.00, 107200.00, 'Salary (annual increment)'),
    (@fac_id, '2026-08-01', '2026-08-31', 90000.00, 27000.00,  9800.00, 107200.00, 'Monthly salary'),
    (@fac_id, '2026-09-01', '2026-09-30', 90000.00, 27000.00,  9800.00, 107200.00, 'Monthly salary'),
    (@fac_id, '2026-10-01', '2026-10-30', 90000.00, 37000.00,  9800.00, 117200.00, 'Salary (festival bonus)'),
    (@fac_id, '2026-11-01', '2026-11-30', 90000.00, 27000.00,  9800.00, 107200.00, 'Monthly salary');

-- Shubham Singh, admin account: a few months (an admin may not edit their own salary in the app).
INSERT INTO employee_salary
    (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
VALUES
    (@admin_id, '2026-09-01', '2026-09-30', 60000.00, 18000.00, 6500.00, 71500.00, 'Monthly salary'),
    (@admin_id, '2026-10-01', '2026-10-30', 60000.00, 18000.00, 6500.00, 71500.00, 'Monthly salary'),
    (@admin_id, '2026-11-01', '2026-11-30', 60000.00, 18000.00, 6500.00, 71500.00, 'Monthly salary');

-- Other faculty
INSERT INTO employee_salary
    (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
VALUES
    (@vinayak_id, '2026-08-01', '2026-08-31', 145000.00, 43500.00, 18000.00, 170500.00, 'Monthly salary'),
    (@vinayak_id, '2026-09-01', '2026-09-30', 145000.00, 43500.00, 18000.00, 170500.00, 'Monthly salary'),
    (@vinayak_id, '2026-10-01', '2026-10-30', 145000.00, 43500.00, 18000.00, 170500.00, 'Monthly salary'),
    (@vinayak_id, '2026-11-01', '2026-11-30', 145000.00, 43500.00, 18000.00, 170500.00, 'Monthly salary'),
    (@shruti_id,  '2026-09-01', '2026-09-30', 110000.00, 33000.00, 12500.00, 130500.00, 'Monthly salary'),
    (@shruti_id,  '2026-10-01', '2026-10-30', 110000.00, 33000.00, 12500.00, 130500.00, 'Monthly salary'),
    (@shruti_id,  '2026-11-01', '2026-11-30', 110000.00, 33000.00, 12500.00, 130500.00, 'Monthly salary'),
    (@agam_id,    '2026-10-01', '2026-10-30', 108000.00, 32400.00, 12200.00, 128200.00, 'Monthly salary'),
    (@agam_id,    '2026-11-01', '2026-11-30', 108000.00, 32400.00, 12200.00, 128200.00, 'Monthly salary'),
    (@yug_id,     '2026-11-01', '2026-11-30',  82000.00, 24600.00,  8900.00,  97700.00, 'First salary');
-- Adhya Jain has no salary rows yet: useful to show the "no history" state.
