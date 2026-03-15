# Run this project on another laptop

Use this when you copy the project to a new machine (USB, cloud drive, zip, etc.).

---

## 1. What to copy

Copy the **entire project folder** (e.g. `pension_verfication_project`), but you can **exclude** these to keep size small:

- `frontend/node_modules` — will be recreated with `npm install`
- `backend/target` — will be recreated when you run Maven
- `.git` — only if you don’t need git history

So copy everything **except** (optional):

- `frontend/node_modules`
- `backend/target`

On the new laptop you’ll run `npm install` and `mvn spring-boot:run` (or similar), which recreate those.

---

## 2. What to install on the new laptop

Install these **once** on the new machine:

| Software   | Purpose        | Where to get it |
|-----------|-----------------|------------------|
| **Node.js** (18+) | Frontend (React) | https://nodejs.org/ |
| **Java 17**       | Backend (Spring Boot) | https://adoptium.net/ |
| **Maven**         | Build/run backend     | https://maven.apache.org/download.cgi |
| **MySQL 8**       | Database              | https://dev.mysql.com/downloads/installer/ |

- For MySQL: during install set the **root password** (e.g. `root`).  
- If you use a different password, update it in the backend config (see step 4).

---

## 3. Steps to run on the new laptop

Do these **every time** you want to work on the project (or after a restart).

### A. Start MySQL

- Open **Services** (Win + R → `services.msc`).
- Find **MySQL80** (or your MySQL service name).
- Right‑click → **Start** (if not already running).

Or in **Command Prompt as Administrator**:

```text
net start MySQL80
```

### B. Start the backend

Open a terminal in the **project folder**, then:

```text
cd backend
mvn spring-boot:run
```

Wait until you see something like “Started PensionVerificationApplication”.  
API will be at: **http://localhost:8080/api**

### C. Install frontend dependencies (first time only)

In a **second terminal**, in the project folder:

```text
cd frontend
npm install
```

Only needed the first time (or after you delete `node_modules`).

### D. Start the frontend

In the same terminal where you ran `npm install`:

```text
npm run dev
```

App will be at: **http://localhost:5173**

---

## 4. If MySQL password is not `root`

Edit this file on the new laptop:

**`backend/src/main/resources/application.yml`**

Change:

```yaml
spring:
  datasource:
    username: root
    password: root
```

to your MySQL **username** and **password**.

---

## 5. Quick checklist on the new laptop

| Step | Action |
|------|--------|
| 1 | Copy project folder (without `node_modules` and `backend/target` if you want). |
| 2 | Install Node.js, Java 17, Maven, MySQL 8. |
| 3 | Start MySQL service (`services.msc` or `net start MySQL80`). |
| 4 | Set MySQL password in `application.yml` if not `root`. |
| 5 | In project: `cd backend` → `mvn spring-boot:run`. |
| 6 | In project: `cd frontend` → `npm install` (first time) → `npm run dev`. |
| 7 | Open http://localhost:5173 in the browser. |

---

## 6. Optional: copy with a zip

1. On the **current laptop**: delete or exclude `frontend/node_modules` and `backend/target`, then zip the project folder.
2. Copy the zip to the other laptop (USB, OneDrive, etc.).
3. Unzip on the **new laptop**.
4. Follow **sections 2, 3, and 4** above on the new laptop.

That’s all you need to run this project on another laptop.
