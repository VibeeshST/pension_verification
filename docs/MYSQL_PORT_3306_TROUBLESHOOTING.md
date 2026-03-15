# Port 3306 unavailable – what to do

"3306 unavailable" usually means either **MySQL is not running** (nothing listening on 3306) or **another program is using port 3306**. Follow the steps below.

---

## Step 1: Check if MySQL is running

On Windows:

1. Press **Win + R**, type **`services.msc`**, press Enter.
2. Find **MySQL** in the list (e.g. **MySQL80**, **MySQL**, **MYSQL57**).
3. Check **Status**:
   - If it says **Running** → go to **Step 2** (check what is using 3306).
   - If it says **Stopped** or is missing → **start MySQL** (see below) or **install MySQL**.

### Start MySQL service

- In **Services**: double‑click the MySQL service → click **Start** → OK.
- Or open **Command Prompt or PowerShell as Administrator** and run (use your exact service name from the list):

```powershell
net start MySQL80
```

Common names: `MySQL80`, `MySQL`, `MySQL57`. If you get "service name invalid", look at the exact name in `services.msc`.

### If MySQL is not in the list

MySQL is not installed. Install it from: https://dev.mysql.com/downloads/installer/  
Then start the service as above.

---

## Step 2: Check what is using port 3306

If MySQL is running but you still get "3306 unavailable", another process might be using the port.

### See which process uses 3306

Open **PowerShell** (or Command Prompt) and run:

```powershell
netstat -ano | findstr :3306
```

You might see something like:

```
TCP    0.0.0.0:3306    0.0.0.0:0    LISTENING    12345
```

The last number (**12345**) is the **PID** (process ID).

### Find the program for that PID

In PowerShell:

```powershell
Get-Process -Id 12345
```

Replace **12345** with the PID you got from `netstat`. The output shows the process name (e.g. `mysqld` = MySQL, which is correct; if it’s something else, that program is taking 3306).

### If it’s MySQL (mysqld)

- Then MySQL **is** running and listening on 3306. The problem is likely **wrong password**, **user**, or **firewall**. Check:
  - `backend/src/main/resources/application.yml`: `spring.datasource.username` and `spring.datasource.password` (e.g. `root` / `root`).
  - Try from command line: `mysql -u root -p` and your password.

### If it’s another program (e.g. another MySQL, MariaDB, or other app)

You have two options:

**Option A – Stop the other program**  
- If it’s another MySQL/MariaDB you don’t need: stop that service in `services.msc`, or uninstall it.  
- Then start **your** MySQL service so it can use 3306.

**Option B – Use a different port for MySQL**  
- Configure MySQL to use another port (e.g. **3307**), then point the backend to that port (see below).

---

## Step 3: Use a different port (e.g. 3307)

Use this if you want to keep the other program on 3306 and run MySQL on another port.

### 3a. Configure MySQL to use port 3307

1. Find MySQL config file:
   - Often: `C:\ProgramData\MySQL\MySQL Server 8.0\my.ini`  
   - Or: `C:\Program Files\MySQL\MySQL Server 8.0\my.ini`
2. Open **my.ini** in a text editor **as Administrator**.
3. Under `[mysqld]`, set (or add):

```ini
port=3307
```

4. Save and **restart the MySQL service** (e.g. in `services.msc` or `net stop MySQL80` then `net start MySQL80`).

### 3b. Point the backend to port 3307

Edit **`backend/src/main/resources/application.yml`** and change the URL from `3306` to `3307`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/pension_verification?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

Restart your Spring Boot application.

---

## Step 4: Firewall (if MySQL is running and port is free)

Sometimes Windows Firewall blocks incoming connections to 3306.

- You can add an rule to allow **MySQL** or **port 3306** (TCP) for private networks:  
  **Control Panel → Windows Defender Firewall → Advanced settings → Inbound Rules → New Rule → Port → TCP 3306** (or choose “MySQL” if listed).
- For local development, connecting to **localhost** usually does not require this, but if you ever connect from another machine, you’ll need it.

---

## Quick checklist

| Check | Action |
|-------|--------|
| MySQL in Services | `services.msc` → find MySQL → Status = **Running**; if not, **Start** it. |
| Who uses 3306? | `netstat -ano | findstr :3306` → note PID → `Get-Process -Id <PID>`. |
| Correct port in app | In `application.yml`, `url` must use the same port MySQL uses (3306 or 3307). |
| Password | `application.yml`: `username`/`password` must match MySQL (e.g. `root`/`root`). |

After fixing either “MySQL not running” or “something else on 3306” (and optionally moving to 3307), try starting the backend again.
