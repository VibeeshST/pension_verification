# Deploy to the cloud (Vercel + Railway/Render)

Deploy so you and your friends can access the app from anywhere.

**Overview:**
- **Frontend (React)** → **Vercel** (free tier)
- **Backend (Spring Boot)** → **Railway** or **Render** (free/low-cost)
- **MySQL** → **Railway**, **PlanetScale**, or **Render** (included with Railway/Render)

---

## 1. Deploy backend + database

You need a host that runs Java and MySQL. Two simple options:

### Option A: Railway (recommended)

1. Go to [railway.app](https://railway.app) and sign up (GitHub is easiest).
2. **New project** → **Deploy from GitHub repo**. Connect your repo and select the **backend** folder (or the whole repo and set root to `backend`).
3. **Add MySQL:** In the same project, click **+ New** → **Database** → **MySQL**. Railway will create a database and give you a URL.
4. **Variables:** In your backend service, add **Variables** (Environment):
   - `SPRING_DATASOURCE_URL` = your MySQL URL from step 3 (e.g. `jdbc:mysql://containers-us-west-xxx.railway.app:6432/railway?useSSL=true`)
   - `SPRING_DATASOURCE_USERNAME` = (from Railway MySQL)
   - `SPRING_DATASOURCE_PASSWORD` = (from Railway MySQL)
   - `JWT_SECRET` = a long random string (e.g. 32+ characters; generate one and keep it secret)
   - `CORS_ORIGIN` = your frontend URL (you’ll set this after deploying the frontend, e.g. `https://your-app.vercel.app`)
5. **Build/start:** Railway often detects Java. If not, set:
   - **Build command:** `mvn -B clean package -DskipTests`
   - **Start command:** `java -jar target/*.jar` (or the exact jar name)
6. **Root directory:** If the repo root is the project root, set **Root Directory** to `backend` so `pom.xml` is found.
7. Deploy. After it’s running, copy the **public URL** of the backend (e.g. `https://your-api.up.railway.app`). You’ll use this as the API URL for the frontend.

### Option B: Render

1. Go to [render.com](https://render.com) and sign up.
2. **New** → **Web Service**. Connect your repo.
3. **Build:** Root Directory = `backend`, Build Command = `mvn -B clean package -DskipTests`, Start Command = `java -jar target/pension-verification-api-1.0.0-SNAPSHOT.jar` (adjust jar name to match your `pom.xml` artifact).
4. **New** → **PostgreSQL** or **MySQL** (if available). Note the internal URL and credentials.
5. In the Web Service **Environment** add:
   - `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
   - `JWT_SECRET`
   - `CORS_ORIGIN` = your Vercel frontend URL
6. Deploy and copy the backend URL (e.g. `https://your-app.onrender.com`).

---

## 2. Backend: environment variables (already wired)

The backend already reads these from the environment when deployed:

- **SPRING_DATASOURCE_URL** – MySQL connection URL (Railway/Render give you this)
- **SPRING_DATASOURCE_USERNAME** – MySQL user
- **SPRING_DATASOURCE_PASSWORD** – MySQL password
- **JWT_SECRET** – long random string for signing tokens
- **CORS_ORIGIN** – your Vercel frontend URL (e.g. `https://your-app.vercel.app`). Multiple origins: comma-separated.
- **PORT** – set automatically by Railway/Render; backend uses it.

---

## 3. Deploy frontend to Vercel

1. Go to [vercel.com](https://vercel.com) and sign up (GitHub is easiest).
2. **Add New** → **Project** → Import your GitHub repo.
3. **Root Directory:** set to `frontend` (so Vercel builds the React app).
4. **Build settings:** Vercel usually detects Vite. If not:
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
5. **Environment variable:** Add:
   - **Name:** `VITE_API_URL`
   - **Value:** your backend URL **without** `/api` (e.g. `https://your-api.up.railway.app`)
   - So the frontend will call `VITE_API_URL + '/api'` for all requests.
6. Deploy. Vercel will give you a URL like `https://your-project.vercel.app`.

---

## 4. Frontend API URL (already wired)

The frontend uses **VITE_API_URL** at build time. On Vercel you set this to your backend URL (e.g. `https://your-api.up.railway.app`). The app then calls `VITE_API_URL + '/api'` for all requests. No code change needed if you set the env var on Vercel.

---

## 5. After deployment

- Open your **Vercel URL** (e.g. `https://your-project.vercel.app`).
- Register an Admin, add schemes, then register as Citizen/Official and test.
- Share the Vercel URL with friends; they use the same link. No need to run anything locally.

---

## 6. Quick checklist

| Step | What to do |
|------|------------|
| 1 | Deploy backend on Railway (or Render): connect repo, add MySQL, set `SPRING_DATASOURCE_*`, `JWT_SECRET`, `CORS_ORIGIN` |
| 2 | Copy backend public URL (e.g. `https://xxx.railway.app`) |
| 3 | Deploy frontend on Vercel: root = `frontend`, add `VITE_API_URL` = backend URL |
| 4 | Set backend `CORS_ORIGIN` = your Vercel URL (e.g. `https://your-app.vercel.app`) |
| 5 | Open Vercel URL and test; share with friends |

---

## 7. If you don’t have a GitHub repo yet

1. Create a repo on GitHub, push your project (excluding `node_modules`, `backend/target`).
2. Then connect that repo to Railway and Vercel as above.

**Railway note:** If your backend repo root is the whole project, set **Root Directory** to `backend` in the Railway service so it finds `pom.xml`. Build: `mvn -B clean package -DskipTests`. Start: `java -jar target/pension-verification-api-1.0.0-SNAPSHOT.jar` (check the jar name in `backend/target/` after a local build).
