# Academic ERP – Use case 3.5: Faculty View Salary History

**Shubham Singh · MTech CSE, Semester 1 · IIIT Bangalore · CSE513B Enterprise Software Development**

> *Ask the faculty to login and then display the salary, the history of salary
> disbursements, also allow them to download the salary slip of a particular month.*

| Role | Who | Can do |
|---|---|---|
| **FACULTY** (normal user) | a faculty member | sign in with Google, see current salary and totals, see all disbursements (filter by year), download the PDF slip for any month |
| **ADMIN** | accounts office employee | everything above for any employee, plus record / edit / delete salary disbursements (never their own) |

The role comes from the database (`employees.role`), never from Google.

## Stack

| Layer | Tech |
|---|---|
| Frontend | React 19, Vite, React Router 7, Google Identity Services |
| Backend | Spring Boot 3.5 (Java 17), Spring Web, Spring Data JPA, Bean Validation, Spring Security (OAuth2 resource server), OpenPDF |
| Database | MySQL 8 |
| Auth | Google ID token → verified by backend (`NimbusJwtDecoder`, Google JWKS) → backend issues its own HS256 JWT (1 h) → logout revokes it by `jti` |

## Folder layout

```
ESD Final Project/
├── database/                 create_salary_tables.sql, alter_salary_tables.sql, insert_salary_data.sql
├── backend/                  Spring Boot app (port 8080)
│   ├── src/main/java/com/academicerp/salary/
│   │   ├── controller/       AuthController, UserController, MySalaryController, AdminSalaryController
│   │   ├── service/          EmployeeService, SalaryService, SalarySlipService (PDF)
│   │   ├── repository/       EmployeeRepository, EmployeeSalaryRepository
│   │   ├── entity/           Department, Employee, EmployeeSalary, Role
│   │   ├── dto/              request/response records
│   │   ├── security/         SecurityConfig, JwtConfig, TokenService, GoogleTokenVerifier, TokenDenylist, 401/403 handlers
│   │   ├── exception/        ApiError, ApiException, GlobalExceptionHandler
│   │   ├── config/           AppProperties (app.* settings)
│   │   └── util/             Months, IndianMoney
│   └── src/test/             integration tests (H2) and unit tests
├── frontend/                 React app (port 5173)
│   └── src/  api/ auth/ pages/ salary/ admin/
└── docs/                     database design PDF; report/ project report (PDF and Word)
```

## Run it

### 1. Google OAuth client (once)

1. [Google Cloud Console](https://console.cloud.google.com/) → APIs & Services → **OAuth consent screen**: External, app name, your email. While it is in *Testing*, add **both** demo Gmail accounts as test users.
2. **Credentials → Create credentials → OAuth client ID → Web application.**
3. Authorized JavaScript origins: `http://localhost:5173` and `http://localhost`. No redirect URI is needed.
4. Copy the Client ID (`…apps.googleusercontent.com`).

### 2. Database

```bash
mysql -u root -p -e "CREATE DATABASE academic_erp;
  CREATE USER 'erp'@'localhost' IDENTIFIED BY 'erp_pass';
  GRANT ALL ON academic_erp.* TO 'erp'@'localhost';"
```

Edit the two lines at the top of `database/insert_salary_data.sql`: put your **admin** Gmail and your **faculty** Gmail (two different accounts). Then:

```bash
cd database
mysql -u erp -perp_pass academic_erp < create_salary_tables.sql
mysql -u erp -perp_pass academic_erp < alter_salary_tables.sql
mysql -u erp -perp_pass academic_erp < insert_salary_data.sql
```

### 3. Backend

```bash
cd backend
export GOOGLE_CLIENT_ID=xxxxxxxx.apps.googleusercontent.com
export JWT_SECRET=$(openssl rand -base64 48)      # any 32+ character secret
# optional: export DB_USERNAME=erp DB_PASSWORD=erp_pass
mvn spring-boot:run
```

On Windows PowerShell use `$env:GOOGLE_CLIENT_ID="..."` instead of `export`.

### 4. Frontend

```bash
cd frontend
cp .env.example .env.local        # then set VITE_GOOGLE_CLIENT_ID to the same Client ID
npm install
npm run dev                       # http://localhost:5173
```

Open **http://localhost:5173** exactly (not 127.0.0.1): Google and CORS only allow that origin.

## API

All errors use one shape: `{ timestamp, status, error, message, path, fieldErrors }`.

| Method | Path | Role | Purpose |
|---|---|---|---|
| POST | `/api/auth/google` | public | `{ idToken }` → `{ accessToken, tokenType, expiresIn }` |
| POST | `/api/auth/logout` | any | revoke current token → 204 |
| GET | `/api/users/me` | any | logged-in employee + role |
| GET | `/api/me/salary-summary` | FACULTY, ADMIN | current salary, paid this year, totals, years |
| GET | `/api/me/salaries?year=2026` | FACULTY, ADMIN | own history, newest first |
| GET | `/api/me/salaries/{id}/slip` | FACULTY, ADMIN | own PDF slip (404 if not yours) |
| GET | `/api/admin/employees?search=` | ADMIN | employee list / search |
| GET | `/api/admin/employees/{id}` | ADMIN | one employee |
| GET | `/api/admin/employees/{id}/salary-summary` | ADMIN | summary for that employee |
| GET | `/api/admin/employees/{id}/salaries?year=` | ADMIN | history for that employee |
| POST | `/api/admin/employees/{id}/salaries` | ADMIN | record a month → 201 |
| PUT | `/api/admin/salaries/{id}` | ADMIN | edit a record |
| DELETE | `/api/admin/salaries/{id}` | ADMIN | delete → 204 |
| GET | `/api/admin/salaries/{id}/slip` | ADMIN | any slip |

Request body for POST/PUT:

```json
{ "salaryMonth": "2026-12", "paymentDate": "2026-12-31",
  "basicPay": 90000, "allowances": 27000, "deductions": 9800,
  "description": "Monthly salary" }
```

Net pay is never sent: the server computes `basicPay + allowances − deductions` (and the database checks it).

## Automated tests

```bash
cd backend
mvn test        # 53 tests: Tests run: 53, Failures: 0, Errors: 0
```

The integration tests start the whole application on an in-memory H2 database (MySQL mode) and call the real API through MockMvc with real tokens: login and roles (401/403), the faculty salary pages, and every admin create / edit / delete rule and error (400/404/409/415). They do not need MySQL or Google.

## Testing without Google (optional)

Set `DEV_LOGIN_ENABLED=true` on the backend and `VITE_DEV_LOGIN=true` in `.env.local`. The login page then also shows an email box that logs in as any employee. **Turn both off for the demo.** When off, `/api/auth/dev` answers 404.
