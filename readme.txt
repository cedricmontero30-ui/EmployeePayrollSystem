EMPLOYEE PAYROLL CALCULATOR
Object-Oriented Programming (Java) - Final Project
Submitted by: Kenyon Marcus C. Luna
Submitted to: Coravil Joy C. Avila

A desktop program (Java Swing + SQLite) that keeps a list of employees,
computes their monthly pay with the 2026 Philippine deductions (SSS,
PhilHealth, Pag-IBIG and BIR withholding tax), saves every payslip in a
database, and lets each employee sign in to see and print their own payslips.


1. SIGN-IN ACCOUNTS
-------------------
   Administrator (payroll officer)
      Username: admin
      Password: admin123

   Employees who already registered (can only see their own payslips)
      Username: EMP-0001 to EMP-0006   (the employee number)
      Password: welcome123

   Employees who have NOT registered yet: EMP-0007 and EMP-0008.
   To try registering, press "New employee? Create an account" on the
   sign-in window and enter, for example:
      Employee No: EMP-0008     Last name: Torres
      Date hired:  2018-01-15   New password: any password with at least
                                6 characters, a letter and a number

   How employee accounts work:
   - The payroll officer adds the employee on the Employees page.
   - The employee creates their own account from the sign-in window with
     their employee number, last name and date hired. The username is the
     employee number. Only employees already on the payroll can register.
   - If an employee forgets the password, the payroll officer selects the
     employee and presses Reset account; the employee then registers again.
   Passwords can be changed in the program (Settings > Change password,
   or the Change password button on the employee's page).
   Passwords are stored as salted PBKDF2 hashes, never as plain text.


2. WHAT YOU NEED
----------------
   - JDK 11 or newer (the project is set to Java 11, so newer JDKs work too)
   - Eclipse IDE for Java Developers
   - Nothing else: the SQLite driver is already in lib/ and the database
     file is already in database/


3. OPEN THE PROJECT IN ECLIPSE
------------------------------
   1. Unzip the project folder (EmployeePayrollSystem) anywhere, for example
      inside your Eclipse workspace folder.
   2. In Eclipse: File > Import... > General > Existing Projects into
      Workspace > Next.
   3. "Select root directory": Browse... and choose the EmployeePayrollSystem
      folder. Tick the project in the list and press Finish.
   4. In the Package Explorer open src > payroll > Main.java, right-click it
      and choose Run As > Java Application.

   If Eclipse shows red errors about org.sqlite or "JDBC driver not found":
      right-click the project > Build Path > Configure Build Path... >
      Libraries > Classpath > Add JARs... > EmployeePayrollSystem/lib/
      sqlite-jdbc-3.47.1.0.jar > Apply and Close.

   If Eclipse says the JRE is missing: right-click the project > Build Path >
      Configure Build Path... > Libraries > select "JRE System Library" >
      Edit... > Workspace default JRE > Finish.


4. THE DATABASE (HOW TO IMPORT IT)
----------------------------------
   The database is the SQLite file  database/payroll.db.
   SQLite keeps the whole database in this one file, so there is no server
   to install and nothing to import by hand:

   - Run the program from Eclipse or from the jar. It opens
     database/payroll.db by itself.
   - If the file is missing or empty, the program creates the four tables
     (employees, accounts, payslips, settings) and fills them with the sample
     company: the admin account, 8 employees and their payslips for
     September to December 2026.

   To start again with fresh sample data: close the program, delete
   database/payroll.db, and run the program again.

   To look inside the database (optional): install "DB Browser for SQLite"
   (sqlitebrowser.org), choose Open Database and pick database/payroll.db.

   To build the tables by hand (optional): in DB Browser for SQLite choose
   New Database, save it as database/payroll.db, open the Execute SQL tab,
   paste the contents of database/schema.sql and press Execute. Then start
   the program; it adds the sample data to the empty tables.


5. RUN WITHOUT ECLIPSE
----------------------
   Double-click dist/EmployeePayrollSystem.jar, or open a terminal in the
   EmployeePayrollSystem folder and type:

      java -jar dist/EmployeePayrollSystem.jar

   Keep the folders together: the jar uses lib/ for the SQLite driver and
   database/ for the data.


6. HOW TO USE IT
----------------
   Administrator:
   - Dashboard        Totals for this month, a chart of net pay per month and
                      the employees who have not been paid yet.
   - Employees        Add, edit and delete employees (search and filter).
                      Employees who already have payslips cannot be deleted;
                      set them to Inactive instead, so the records are kept.
                      The Account column shows who has registered; Reset
                      account deletes a forgotten sign-in.
   - Run Payroll      Choose an employee and a month, type the days or hours,
                      press Compute to see the payslip, then Save payslip.
   - Payroll Records  Every saved payslip by month, with totals. View or print
                      a payslip, delete one, or export the list to a CSV file
                      that opens in Excel.
   - Settings         Change the contribution rates and limits, see the BIR
                      tax table, change the admin password.

   Employee:
   - Create an account  On the sign-in window, once (see section 1).
   - My payslips      The employee's own payslips; select a month to see the
                      payslip and print it.


7. PAYROLL RULES USED (2026 defaults, editable in Settings)
----------------------------------------------------------
   Pay types
   - Monthly-paid: monthly salary; each day absent is deducted at
     salary / 22 working days.
   - Daily-paid:   daily rate x days worked.
   - Hourly:       hourly rate x hours worked (part-time).
   - Overtime:     hourly rate x 1.25 x overtime hours.

   Deductions (employee's share)
   - SSS:        5% of the Monthly Salary Credit (P5,000 to P35,000,
                 in P500 steps), based on gross pay.
   - PhilHealth: 5% premium of the basic pay (floor P10,000, ceiling
                 P100,000), shared equally, so the employee pays 2.5%.
   - Pag-IBIG:   2% of pay up to P10,000 (1% if the pay is P1,500 or less),
                 so at most P200.
   - Withholding tax: BIR table under the TRAIN law (in force since
                 January 1, 2023) on taxable pay = gross - SSS - PhilHealth
                 - Pag-IBIG.
   - Allowance (non-taxable) is added after tax; other deductions (cash
     advance, loans) are taken after tax.

   Net pay = gross pay - contributions - tax - other deductions + allowance


8. INPUT VALIDATION
-------------------
   Every form checks what is typed before saving. A field with a problem
   turns red and the reason is shown, for example:
   - names can only have letters, spaces, dots, hyphens and apostrophes
   - amounts must be numbers with at most two decimal places, within range
   - dates must be real dates (yyyy-mm-dd) and not in the future
   - days absent cannot be more than the working days; days worked at most
     31; hours worked at most 248 a month
   - payroll cannot be run for a future month or before the date hired
   - only one payslip per employee per month (saving again asks to replace)
   - a payslip whose deductions are more than the pay is refused
   - an account can only be created by an active employee who is on the
     payroll, whose employee number, last name and date hired all match,
     and who has no account yet


9. FOLDERS
----------
   EmployeePayrollSystem/
      src/payroll/Main.java       starts the program
      src/payroll/model/          Person, PayrollAdmin, Employee (abstract),
                                  MonthlyEmployee, DailyEmployee,
                                  HourlyEmployee, Payable (interface),
                                  Payslip, PayPeriod, WorkRecord, Earnings,
                                  StatutoryDeductions, EmployeeType
      src/payroll/calc/           PayRules, Contribution (abstract),
                                  SssContribution, PhilHealthContribution,
                                  PagIbigContribution, WithholdingTax,
                                  PayrollCalculator, Money
      src/payroll/data/           Database, BaseDao (abstract), EmployeeDao,
                                  PayslipDao, AccountDao, SettingsDao
      src/payroll/service/        PayrollService, PayrollException, SampleData
      src/payroll/util/           Validator, ValidationException,
                                  PasswordHasher, CsvWriter
      src/payroll/gui/            the windows and Swing components
      lib/sqlite-jdbc-3.47.1.0.jar  SQLite JDBC driver
      database/payroll.db         the SQLite database
      database/schema.sql         the table definitions (for reference)
      dist/EmployeePayrollSystem.jar  runnable jar
      MANIFEST.MF                 manifest used to build the jar
      .project, .classpath, .settings/  Eclipse project files
      readme.txt                  this file


10. WHERE THE FOUR PILLARS OF OOP ARE
-------------------------------------
   Encapsulation  Private fields with checked setters: Employee.setRate()
                  refuses zero or negative rates; PayRules setters refuse
                  rates outside their range.
   Inheritance    Person > Employee > MonthlyEmployee / DailyEmployee /
                  HourlyEmployee; Person > PayrollAdmin; BaseDao > the four
                  DAOs; Contribution > SSS / PhilHealth / Pag-IBIG;
                  Page > the five admin pages; Theme extends DefaultMetalTheme.
   Polymorphism   computeEarnings() and checkWork() work differently for each
                  pay type; employeeShare() is different for each
                  contribution; signIn() returns a Person that is either a
                  PayrollAdmin or an Employee.
   Abstraction    Abstract classes Person, Employee, Contribution, BaseDao,
                  Page and ListTableModel; the Payable interface.
