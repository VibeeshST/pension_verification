# Backend & MySQL setup

Follow these steps to run MySQL and the Spring Boot backend on your machine.

---

## 1. Install and run MySQL

### Option A: MySQL Installer (recommended on Windows)

1. **Download MySQL**
   - Go to: https://dev.mysql.com/downloads/installer/
   - Download **MySQL Installer** (e.g. `mysql-installer-community-8.0.x.msi`).

2. **Run the installer**
   - Choose **Developer Default** or **Server only**.
   - Complete the steps. When asked to set the **root password**, set it to `root` (so it matches the backend’s default in `application.yml`).  
   - If you use a different password, you’ll need to change it in the backend config (see step 3 below).

3. **Start MySQL**
   - MySQL usually runs as a Windows service after install.
   - Open **Services** (Win + R → `services.msc`) and check that **MySQL80** (or your version) is **Running**.
   - Or from an **Admin** Command Prompt:  
     `net start MySQL80`  
     (Use the service name shown in Services if different.)

4. **Check that MySQL is listening**
   - Open Command Prompt or PowerShell and run:
     ```bash
     mysql -u root -p
     ```
   - Enter the root password (e.g. `root`).
   - You should see the `mysql>` prompt. Type `exit` to leave.

### Option B: MySQL via Chocolatey

If you use Chocolatey:

```powershell
choco install mysql
```

Then set the root password and start the service as needed (similar to above).

---

## 2. Create the database (optional)

The backend is configured to **create the database if it doesn’t exist** (`createDatabaseIfNotExist=true` in the JDBC URL). So you don’t have to create it by hand.

If you prefer to create it yourself:

```sql
CREATE DATABASE IF NOT EXISTS pension_verification;
```

---

## 3. Configure the backend (if your MySQL password is not `root`)

Backend config file:

`backend/src/main/resources/application.yml`

Default is:

- **Username:** `root`
- **Password:** `root`

If your MySQL root password is different, change these lines:

```yaml
spring:
  datasource:
    username: root
    password: YOUR_MYSQL_PASSWORD
```

---

## 4. Run the backend

You need **Java 17** and **Maven** (or the project’s Maven wrapper).

### Check Java

```powershell
java -version
```

You should see version 17 or higher. If not, install [Eclipse Temurin 17](https://adoptium.net/) or another JDK 17+.

### Option A: Using Maven wrapper (no Maven installed)

From the project root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

(If `mvnw.cmd` is not there, use Option B.)

### Option B: Using installed Maven

If Maven is installed (`mvn -version` works):

```powershell
cd backend
mvn spring-boot:run
```

### What happens when the backend starts

- It connects to MySQL and creates the database `pension_verification` if needed.
- It runs `schema.sql` and `schema-fragmented.sql` (creates all tables).
- API base URL: **http://localhost:8080/api**

If you see errors about **index already exists** when starting again, that’s from re-running the schema; you can ignore those or set in `application.yml`:

```yaml
spring:
  sql:
    init:
      mode: never
```

after the first successful run.

---

## 5. Quick checklist

| Step | Action |
|------|--------|
| 1 | MySQL installed and service **Running** |
| 2 | Can log in with `mysql -u root -p` and your password |
| 3 | In `application.yml`: `username` and `password` match your MySQL root user |
| 4 | From `backend` folder: `.\mvnw.cmd spring-boot:run` or `mvn spring-boot:run` |
| 5 | Open http://localhost:8080/api (or a known endpoint) to confirm the API is up |

---

## 6. Troubleshooting

- **“Access denied for user 'root'@'localhost'”**  
  Password in `application.yml` doesn’t match MySQL. Fix the password in step 3.

- **“Unknown database 'pension_verification'”**  
  Either allow the app to create it (`createDatabaseIfNotExist=true` is already set) or create it manually (step 2).

- **“Communications link failure” / “Connection refused”**  
  MySQL is not running or not on `localhost:3306`. Start the MySQL service and check port 3306.

- **`mvnw.cmd` not found**  
  Use `mvn spring-boot:run` from the `backend` folder if Maven is installed, or add the Maven wrapper to the project.

- **Port 8080 already in use**  
  Stop the other app using 8080 or change the port in `application.yml` under `server.port`.
