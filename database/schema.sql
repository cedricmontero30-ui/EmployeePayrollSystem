-- Employee Payroll Calculator: database structure (SQLite)
-- The program runs these statements by itself when it opens database/payroll.db,
-- so this file is for reference and for rebuilding the database by hand:
--   sqlite3 database/payroll.db < database/schema.sql
-- Sample accounts are added by the program the first time it opens an empty database.

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS employees (
   employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
   employee_no TEXT NOT NULL UNIQUE,
   first_name TEXT NOT NULL,
   last_name TEXT NOT NULL,
   pay_type TEXT NOT NULL CHECK (pay_type IN ('MONTHLY', 'DAILY', 'HOURLY')),
   rate REAL NOT NULL CHECK (rate > 0),
   position TEXT NOT NULL DEFAULT '',
   department TEXT NOT NULL DEFAULT '',
   date_hired TEXT NOT NULL,
   active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1))
);

CREATE TABLE IF NOT EXISTS accounts (
   account_id INTEGER PRIMARY KEY AUTOINCREMENT,
   username TEXT NOT NULL UNIQUE COLLATE NOCASE,
   password_hash TEXT NOT NULL,
   role TEXT NOT NULL CHECK (role IN ('ADMIN', 'EMPLOYEE')),
   employee_id INTEGER REFERENCES employees (employee_id) ON DELETE CASCADE,
   first_name TEXT NOT NULL DEFAULT '',
   last_name TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS payslips (
   payslip_id INTEGER PRIMARY KEY AUTOINCREMENT,
   employee_id INTEGER NOT NULL REFERENCES employees (employee_id) ON DELETE RESTRICT,
   employee_no TEXT NOT NULL,
   employee_name TEXT NOT NULL,
   pay_type TEXT NOT NULL,
   position TEXT NOT NULL DEFAULT '',
   department TEXT NOT NULL DEFAULT '',
   rate REAL NOT NULL,
   period_year INTEGER NOT NULL,
   period_month INTEGER NOT NULL CHECK (period_month BETWEEN 1 AND 12),
   units REAL NOT NULL DEFAULT 0,
   overtime_hours REAL NOT NULL DEFAULT 0,
   basic_pay REAL NOT NULL,
   overtime_pay REAL NOT NULL,
   absence_deduction REAL NOT NULL,
   gross_pay REAL NOT NULL,
   sss REAL NOT NULL,
   philhealth REAL NOT NULL,
   pagibig REAL NOT NULL,
   taxable_income REAL NOT NULL,
   withholding_tax REAL NOT NULL,
   allowance REAL NOT NULL DEFAULT 0,
   other_deductions REAL NOT NULL DEFAULT 0,
   net_pay REAL NOT NULL,
   created_at TEXT NOT NULL,
   UNIQUE (employee_id, period_year, period_month)
);

CREATE TABLE IF NOT EXISTS settings (
   setting_key TEXT PRIMARY KEY,
   setting_value TEXT NOT NULL
);
