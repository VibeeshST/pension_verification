# Pension Verification System (India)

A full-stack pension verification system: eligibility check, enrolment requests, duplicate detection across fragmented government data, and role-based dashboards.

**Tech stack:** React (Vite), Spring Boot, JWT, MySQL.

---

## Prerequisites

- **Java 17+**
- **Node.js 18+** and npm
- **MySQL 8** (running locally; default user `root` / password `root`)

---

## First-time: MySQL & backend setup

If you haven’t run MySQL or the backend yet:

1. **Install and start MySQL** (e.g. from [MySQL Installer](https://dev.mysql.com/downloads/installer/)). Set the root password to `root` (or change it in the backend config).
2. **Install Java 17** and **Maven** (for the backend):
   - Java: [Eclipse Temurin 17](https://adoptium.net/) or any JDK 17+.
   - Maven: [Apache Maven](https://maven.apache.org/download.cgi) (or use an IDE that includes it).
3. **Configure backend** if your MySQL password is not `root`: edit `backend/src/main/resources/application.yml` and set `spring.datasource.password`.
4. **Run the backend** (see “Run the project” below).

**Detailed steps (troubleshooting, services, etc.):** see **[docs/BACKEND_AND_MYSQL_SETUP.md](docs/BACKEND_AND_MYSQL_SETUP.md)**.

**Running on another laptop:** copy the project (omit `frontend/node_modules` and `backend/target` to save space), install Node, Java 17, Maven, and MySQL on the new machine, then follow **[docs/SETUP_ON_ANOTHER_LAPTOP.md](docs/SETUP_ON_ANOTHER_LAPTOP.md)**.

**Deploy to the cloud (Vercel + Railway):** so you and others can access the app online without running it locally. See **[docs/DEPLOYMENT_CLOUD.md](docs/DEPLOYMENT_CLOUD.md)**.

---

## Database setup

1. Start MySQL.
2. Create database (optional; app can create it via URL):
   ```sql
   CREATE DATABASE IF NOT EXISTS pension_verification;
   ```
3. The backend runs `schema.sql` and `schema-fragmented.sql` on startup (`spring.sql.init.mode=always`). On first run, all tables and indexes are created. If you restart and see errors about "Duplicate key name" for indexes, you can ignore them or run the SQL scripts once manually and then set `spring.sql.init.mode: never` in `application.yml`.

---

## Run the project

### Backend (Spring Boot)

```bash
cd backend
./mvnw spring-boot:run
```

On Windows (if you have the Maven wrapper in `backend`):

```bash
cd backend
mvnw.cmd spring-boot:run
```

If there is no `mvnw.cmd`, use Maven directly:

```bash
cd backend
mvn spring-boot:run
```

- API base: **http://localhost:8080/api**
- If MySQL user/password differ, set in `backend/src/main/resources/application.yml`:
  - `spring.datasource.username`
  - `spring.datasource.password`

### Frontend (React)

```bash
cd frontend
npm install
npm run dev
```

- App: **http://localhost:5173**
- API requests from the app are proxied to `http://localhost:8080` (see `frontend/vite.config.js`).

---

## Project structure

```
pension_verfication_project/
├── backend/                 # Spring Boot API
│   ├── src/main/java/com/pension/verification/
│   │   ├── config/          # Security, CORS
│   │   ├── entity/          # JPA entities (User, Scheme, etc.)
│   │   └── PensionVerificationApplication.java
│   └── src/main/resources/
│       ├── application.yml
│       ├── schema.sql       # Main DB tables
│       └── schema-fragmented.sql  # Fragment tables (simulated govt registers)
├── frontend/                # React (Vite)
│   └── src/
│       ├── api/             # Axios client (JWT ready)
│       ├── pages/            # Home, Login, Register
│       ├── App.jsx, App.css
│       └── main.jsx
├── docs/
│   └── ARCHITECTURE.md      # Full architecture and build steps
└── README.md
```

---

## What’s included (full project)

- **Auth:** Register (Citizen/Official/Admin), Login, JWT. Frontend stores token and user; API uses Bearer auth.
- **Admin:** Dashboard (counts: citizens, officials, schemes, pending requests). Schemes: list, add, edit, delete (min age, max income, category, active).
- **Citizen:** One-time eligibility form (Aadhaar, name, DOB, income, etc.) → results per scheme (eligible/not + reason). Request enrolment for eligible schemes. My Requests, Notifications, My Queries (create + view response), Duplicates (view and respond if official flagged).
- **Official:** Pending requests (approve / reject / flag duplicate). Duplicates list (mark notified). Queries (respond). Notifications created on approve/reject/duplicate/query response.
- **Duplicate detection:** When an official flags a request as duplicate, a report is created; Aadhaar is checked against fragmented tables (pension_register_fragment_1, _2). Citizen is notified and can respond.
- **Database:** Main tables (users, schemes, citizen_profiles, eligibility_results, enrolment_requests, duplicate_reports, queries, notifications) + fragment tables for simulated govt registers.

---

## Configuration summary

| Item        | Location | Notes |
|------------|----------|--------|
| MySQL URL  | `backend/.../application.yml` | Change username/password if needed. |
| JWT secret | `application.yml` / env `JWT_SECRET` | Use a long secret in production. |
| API proxy  | `frontend/vite.config.js` | Proxies `/api` to `http://localhost:8080`. |
