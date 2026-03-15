# UI Features – Build Order & Explanations

Each feature is built one at a time with a short explanation. After backend is connected, these UIs will call real APIs.

---

## Feature 1: Auth & role-based layout (done)

**What it does**
- **Auth state:** One place (React Context) holds the current user and whether they’re logged in. Login/Register (mock) set this state and persist it in `localStorage` so a refresh keeps the user logged in.
- **Protected routes:** Routes under `/citizen`, `/official`, and `/admin` are wrapped in `ProtectedRoute`. If not logged in → redirect to `/login`. If logged in but with the wrong role (e.g. CITIZEN opening `/admin`) → redirect to that user’s home.
- **Role-based layout:** After login, the user sees a **sidebar** with links that depend on their role:
  - **Citizen:** Dashboard, Check Eligibility, My Requests, My Queries, Notifications
  - **Official:** Dashboard, Pending Requests, Duplicates, Queries
  - **Admin:** Dashboard, Schemes
- **Header:** When logged out: Home, Login, Register. When logged in: Dashboard (to role home), Sign out. Sign out clears auth and redirects to `/`.

**How it works**
- **AuthContext** (`context/AuthContext.jsx`): Provides `user`, `login`, `register`, `logout`. Mock `login`/`register` don’t call an API; they create a user object and save it to state + `localStorage`. Later we’ll replace this with real API calls and JWT.
- **ProtectedRoute** (`components/ProtectedRoute.jsx`): Uses `useAuth()`. If no user → `<Navigate to="/login" />`. If `allowedRoles` is set and user’s role isn’t in the list → redirect to that role’s home.
- **RoleLayout** (`components/RoleLayout.jsx`): Renders a sidebar (links from a list per role) and `<Outlet />` for nested routes. Sign out in the sidebar calls `logout()` and navigates to `/`.
- **Routes:** Nested under `/citizen`, `/official`, `/admin` with `RoleLayout` as the parent so the sidebar is always visible and the child route renders in the content area.

**How to try it**
1. Open Register → choose “Official” or “Admin” → submit. You should land on that role’s dashboard with the correct sidebar.
2. Sign out → go to Login → enter any email/password. Mock login currently treats everyone as CITIZEN, so you’ll go to `/citizen`.
3. While logged in, open `/admin` as a Citizen → you should be redirected to `/citizen`.

---

## Feature 2: Citizen – Check Eligibility (next)

(To be built: one-time form, submit, show eligible/not-eligible schemes with “Request” on eligible ones.)

---

## Feature 3–7: (planned)

See ARCHITECTURE.md and the todo list for the remaining UI features.
