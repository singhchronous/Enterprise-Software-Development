-- Small, fixed data set for the integration tests.
INSERT INTO departments (name, capacity) VALUES ('Accounts', 10), ('Computer Science', 40);

INSERT INTO employees (first_name, last_name, email, title, photograph_path, department, role) VALUES
    ('Test', 'Admin',   'admin@test.com',     'Accounts Officer',    NULL,
        (SELECT department_id FROM departments WHERE name = 'Accounts'), 'ADMIN'),
    ('Test', 'Faculty', 'faculty@test.com',   'Assistant Professor', NULL,
        (SELECT department_id FROM departments WHERE name = 'Computer Science'), 'FACULTY'),
    ('Other', 'Faculty', 'other@test.com',    'Professor',           NULL,
        (SELECT department_id FROM departments WHERE name = 'Computer Science'), 'FACULTY'),
    ('New', 'Faculty',  'nohistory@test.com', 'Assistant Professor', NULL,
        (SELECT department_id FROM departments WHERE name = 'Computer Science'), 'FACULTY');

-- faculty@test.com: 12 months, December 2025 to November 2026
INSERT INTO employee_salary (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
SELECT e.employee_id, m.salary_month, m.payment_date, m.basic_pay, m.allowances, m.deductions,
       m.basic_pay + m.allowances - m.deductions, 'Monthly salary'
FROM employees e
JOIN (
    SELECT DATE '2025-12-01' AS salary_month, DATE '2025-12-31' AS payment_date, 85000.00 AS basic_pay, 25500.00 AS allowances, 9200.00 AS deductions
    UNION ALL SELECT DATE '2026-01-01', DATE '2026-01-30', 85000.00, 25500.00, 9200.00
    UNION ALL SELECT DATE '2026-02-01', DATE '2026-02-27', 85000.00, 25500.00, 9200.00
    UNION ALL SELECT DATE '2026-03-01', DATE '2026-03-31', 85000.00, 25500.00, 9200.00
    UNION ALL SELECT DATE '2026-04-01', DATE '2026-04-30', 85000.00, 25500.00, 9200.00
    UNION ALL SELECT DATE '2026-05-01', DATE '2026-05-29', 85000.00, 25500.00, 9200.00
    UNION ALL SELECT DATE '2026-06-01', DATE '2026-06-30', 85000.00, 25500.00, 9200.00
    UNION ALL SELECT DATE '2026-07-01', DATE '2026-07-31', 90000.00, 27000.00, 9800.00
    UNION ALL SELECT DATE '2026-08-01', DATE '2026-08-31', 90000.00, 27000.00, 9800.00
    UNION ALL SELECT DATE '2026-09-01', DATE '2026-09-30', 90000.00, 27000.00, 9800.00
    UNION ALL SELECT DATE '2026-10-01', DATE '2026-10-30', 90000.00, 27000.00, 9800.00
    UNION ALL SELECT DATE '2026-11-01', DATE '2026-11-30', 90000.00, 27000.00, 9800.00
) m ON 1 = 1
WHERE e.email = 'faculty@test.com';

-- other@test.com: 2 months
INSERT INTO employee_salary (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
SELECT employee_id, DATE '2026-10-01', DATE '2026-10-30', 145000.00, 43500.00, 18000.00, 170500.00, 'Monthly salary'
FROM employees WHERE email = 'other@test.com';
INSERT INTO employee_salary (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
SELECT employee_id, DATE '2026-11-01', DATE '2026-11-30', 145000.00, 43500.00, 18000.00, 170500.00, 'Monthly salary'
FROM employees WHERE email = 'other@test.com';

-- admin@test.com: 1 month
INSERT INTO employee_salary (employee_id, salary_month, payment_date, basic_pay, allowances, deductions, amount, description)
SELECT employee_id, DATE '2026-11-01', DATE '2026-11-30', 60000.00, 18000.00, 6500.00, 71500.00, 'Monthly salary'
FROM employees WHERE email = 'admin@test.com';
