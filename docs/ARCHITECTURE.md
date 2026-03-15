# Pension Verification System – Architecture & Working (India Use Case)

## 1. System Overview

A **pension verification system** that:
- Lets **citizens** check eligibility across all schemes in one go and request enrolment.
- Lets **officials** approve requests, detect duplicates (across fragmented govt data), and notify citizens.
- Lets **admins** manage schemes and users.
- Mimics **real government setup**: data lives in **fragmented databases** (e.g. state pension DB, central DB, employment DB); we use **Aadhaar** as the common key, then **fuzzy matching** when Aadhaar is missing or inconsistent.

**Tech stack:** React (frontend), Spring Boot (backend), JWT, MySQL, caching (e.g. Redis or Caffeine).

---

## 2. User Roles & Capabilities

| Role      | Register | Login | Add schemes | View all schemes | Check eligibility (one form) | Request enrolment | Approve / reject | See duplicates | Notify citizen | Handle queries | Dashboard |
|----------|----------|-------|-------------|-------------------|------------------------------|--------------------|------------------|----------------|----------------|----------------|-----------|
| **Citizen**  | ✓        | ✓     | ✗           | ✓                 | ✓                            | ✓                  | ✗                | ✗ (only notified) | ✗            | ✓ (raise/view) | ✗ (or minimal) |
| **Official** | ✓        | ✓     | ✗           | ✓                 | ✗                            | ✗                  | ✓                | ✓              | ✓              | ✓ (respond)    | ✓         |
| **Admin**    | ✓        | ✓     | ✓           | ✓                 | ✗                            | ✗                  | ✗                | ✗              | ✗              | ✗ (optional)   | ✓         |

- **Citizen:** One-time form → eligibility against all schemes → request enrolment; can raise queries; gets notified on approval/duplicate.
- **Official:** Approves/rejects requests; sees duplicate alerts; notifies citizen and asks for response; handles queries.
- **Admin:** Manages schemes (CRUD); manages users if needed; dashboard (schemes, users, stats).

---

## 3. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           FRONTEND (React)                                       │
│  Citizen app │ Official dashboard │ Admin dashboard │ Public scheme list         │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        │ HTTPS + JWT
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                    BACKEND (Spring Boot)                                         │
│  Auth (JWT) │ Eligibility API │ Request API │ Approval API │ Duplicate API       │
│  Query API  │ Scheme CRUD     │ Notification API                                │
└─────────────────────────────────────────────────────────────────────────────────┘
                    │                    │                      │
                    ▼                    ▼                      ▼
┌──────────────────┐    ┌────────────────────────────┐    ┌─────────────────────┐
│  CACHE (Redis /   │    │  MAIN DB (MySQL)           │    │  FRAGMENTED DBs     │
│  Caffeine)        │    │  users, schemes, requests, │    │  (MySQL / separate   │
│  schemes, user    │    │  eligibility_results,     │    │  schemas)            │
│  session, etc.    │    │  duplicates, queries       │    │  pension_register_1, │
└──────────────────┘    └────────────────────────────┘    │  pension_register_2, │
                                                           │  employment_data…    │
                                                           └─────────────────────┘
```

- **Main DB:** Users, schemes, eligibility rules, requests, approvals, duplicate reports, queries, notifications.
- **Fragmented DBs:** Simulated “government” data sources (e.g. different pension registers, employment); each may have beneficiaries keyed by Aadhaar (or name/DOB when Aadhaar missing).
- **Cache:** Fast access to scheme list, eligibility rules, and optionally session/response cache for eligibility and duplicate checks.

---

## 4. Data Model (Conceptual)

### 4.1 Main application database (MySQL)

- **users**  
  - id, role (CITIZEN, OFFICIAL, ADMIN), email, password_hash, name, aadhaar (optional for citizen), phone, created_at, etc.  
  - Govt data only if necessary (e.g. aadhaar for linking); avoid storing sensitive govt data in app DB if not required.

- **schemes**  
  - id, name, description, eligibility_rules (JSON or separate table), min_age, max_income, category (old_age, widow, disability, etc.), is_active, created_by (admin), created_at.

- **eligibility_rules** (optional; if rules are complex)  
  - scheme_id, rule_type (age, income, employment, residency), rule_json, created_at.

- **citizen_profiles** (minimal govt-like data for eligibility)  
  - id, user_id, aadhaar, name, date_of_birth, gender, state, district, income, employment_status, etc.  
  - Filled via “one-time form”; used for eligibility and duplicate check.

- **eligibility_results**  
  - id, citizen_profile_id (or user_id), scheme_id, is_eligible, reason (optional), checked_at.

- **enrolment_requests**  
  - id, user_id (citizen), scheme_id, status (PENDING, APPROVED, REJECTED, DUPLICATE_FLAGGED), official_id (who approved), notes, created_at, updated_at.

- **duplicate_reports**  
  - id, user_id (citizen), scheme_id, fragment_sources (which DBs had matches), match_type (AADHAAR_EXACT, FUZZY), details_json, status (PENDING_CITIZEN_RESPONSE, RESOLVED), official_id, notified_at, response_by_citizen, created_at.

- **queries**  
  - id, user_id (citizen), subject, message, status (OPEN, IN_PROGRESS, CLOSED), assigned_official_id, response_text, created_at, updated_at.

- **notifications**  
  - id, user_id, type (APPROVAL, REJECTION, DUPLICATE_NOTIFICATION, QUERY_RESPONSE), reference_id (request_id / duplicate_report_id / query_id), message, read_at, created_at.

### 4.2 Fragmented “government” databases (simulated)

- **pension_register_fragment_1**, **pension_register_fragment_2**, … (e.g. state-wise or scheme-wise)  
  - aadhaar, beneficiary_name, date_of_birth, scheme_id_or_name, enrolled_at, …  
- **employment_fragment** (optional)  
  - aadhaar, employer, status, …  

Backend connects to these via separate DataSources; we **search by Aadhaar first**, then **fuzzy match** (name + DOB) when Aadhaar is missing or we need to catch duplicates with typos.

---

## 5. Core Flows (How It Works)

### 5.1 One-time eligibility form (citizen)

1. Citizen logs in, goes to “Check Eligibility”.
2. Fills **one form** (Aadhaar, name, DOB, state, income, employment, etc.) and submits.
3. Backend:
   - Saves/updates **citizen_profiles** (one per user).
   - For **each active scheme** in **schemes** table:
     - Evaluates eligibility using scheme rules (age, income, residency, etc.).
     - Writes result to **eligibility_results**.
   - Optionally: checks **fragmented DBs** (by Aadhaar) to see if already enrolled somewhere; that can influence “already enrolled” vs “eligible but not enrolled”.
4. Frontend shows: “Eligible” schemes (with “Request” button) and “Not eligible” (with short reason).

**Caching:** Scheme list and eligibility rules can be cached so we don’t hit DB on every request.

---

### 5.2 Request enrolment (citizen)

1. From eligibility result, citizen clicks “Request” for a scheme.
2. Backend creates **enrolment_requests** (user_id, scheme_id, status = PENDING).
3. Official sees this in dashboard and can Approve / Reject / Flag duplicate.

---

### 5.3 Duplicate detection (fragmented DBs + Aadhaar + fuzzy)

- **When:** (a) When official opens a request, or (b) periodic job, or (c) when citizen submits eligibility form (to pre-check “already enrolled”).
- **How:**
  1. Get citizen’s Aadhaar (and name, DOB) from **citizen_profiles**.
  2. **Step 1 – Aadhaar search:** Query each **fragmented DB** for same Aadhaar + same scheme (or same purpose). If found → exact duplicate.
  3. **Step 2 – Fuzzy matching:** If Aadhaar missing or we want to catch cross-DB duplicates with typos: use **name + DOB** (and optionally state) across fragments; score similarity (e.g. Levenshtein, or Jaro-Winkler); flag above threshold as potential duplicate.
  4. Store results in **duplicate_reports** (with fragment_sources, match_type, details_json).
  5. Officials see “Duplicate schemes” in dashboard; they **notify citizen** and set “request response in a while” (e.g. status PENDING_CITIZEN_RESPONSE).
  6. Citizen gets notification; can respond (e.g. “I have only one enrolment” or “Please merge”). Official resolves after response.

**Caching:**  
- Cache fragment metadata (which DBs/schemes exist).  
- Cache repeated Aadhaar lookups per session or short TTL so we don’t hit all fragments on every click.

---

### 5.4 Officials approve / reject / notify duplicate

1. Official dashboard lists **pending enrolment_requests** and **pending duplicate_reports**.
2. For a request: Approve → status APPROVED, create notification for citizen; Reject → status REJECTED, notify with reason.
3. If duplicate detected: official links request to **duplicate_reports**, sets status DUPLICATE_FLAGGED, notifies citizen (“We found possible duplicate enrolment; please respond within X days”), sets duplicate_reports.status = PENDING_CITIZEN_RESPONSE.
4. When citizen responds, official can resolve duplicate (e.g. merge in backend simulation or mark as false positive) and then approve/reject request.

---

### 5.5 Queries (citizen raise, official respond)

1. Citizen creates **queries** (subject, message); status OPEN.
2. Official dashboard shows open queries; official assigns self, responds (response_text), sets status CLOSED (or IN_PROGRESS).
3. Citizen gets **notification** and can view response.

---

### 5.6 Admins add schemes

1. Admin dashboard: “Add scheme” form (name, description, eligibility rules: e.g. min_age, max_income, category).
2. Backend inserts into **schemes** (and eligibility_rules if used).
3. Scheme list is cached; cache invalidated on add/update/delete.

---

## 6. Caching Strategy (Fragmented = Slow)

- **What to cache:**
  - List of **schemes** (and their rules) → avoid DB hit on every eligibility run.
  - **Eligibility result** per (user/session) for a short time so repeated “view eligibility” doesn’t re-run everything.
  - **Fragment lookup results** by Aadhaar (short TTL, e.g. 5–10 min) so we don’t hit all fragments on every request.
- **Where:** Redis preferred for multi-instance; Caffeine in-memory OK for single instance.
- **Invalidation:** On scheme add/update/delete; optional TTL on eligibility and fragment caches.

---

## 7. Security (JWT)

- **Login:** Email/password (or OTP later); backend returns **JWT** (access + optional refresh).
- **Register:** Citizen / Official / Admin; password hashed (BCrypt); JWT after login.
- **Authorization:**  
  - Citizen: only own profile, requests, queries, notifications.  
  - Official: approve/reject, duplicate reports, queries (assigned).  
  - Admin: scheme CRUD, user management (if any).  
- All APIs (except login/register and public scheme list if any) require **Bearer JWT**; backend validates and checks role.

---

## 8. Frontend Structure (React) – Government-style

- **Look & feel:** Clean, accessible, government-style (e.g. India Gov theme: tricolor accents, clear typography, high contrast, mobile-friendly).
- **Routes (high level):**
  - Public: Landing, Login, Register.
  - Citizen: Dashboard (optional), Check Eligibility (one form), My Requests, My Queries, Notifications.
  - Official: Dashboard (pending requests, duplicates, queries), Approve/Reject, Duplicate handling, Query responses.
  - Admin: Dashboard (schemes, users, stats), Scheme CRUD, User management (if needed).
- **State:** React state or Context for auth (user, JWT); API calls via axios/fetch with JWT in header.

---

## 9. Build Order (Steps) – So We Know How Stuff Works

| Step | What we build | What you’ll understand |
|------|----------------|-------------------------|
| 1 | Project setup: Spring Boot + React + MySQL; DB schema (users, schemes, citizen_profiles, enrolment_requests, duplicate_reports, queries, notifications) | How the app and DB connect; role-based tables. |
| 2 | Auth: Register (Citizen/Official/Admin), Login, JWT issue and validation | How roles and JWT protect APIs. |
| 3 | Scheme CRUD (Admin): Add/edit schemes and eligibility rules in DB; cache scheme list | How schemes drive eligibility and caching. |
| 4 | Citizen one-time form + eligibility engine: Save profile, run rules for all schemes, return eligible/not; cache rules | How one form feeds all scheme checks. |
| 5 | Enrolment request: Citizen requests scheme; Official dashboard sees pending; Approve/Reject + notifications | End-to-end request flow. |
| 6 | Fragmented DBs: 2–3 MySQL schemas/tables simulating different registers; Aadhaar search across them | Why we need Aadhaar and multiple data sources. |
| 7 | Duplicate detection: Aadhaar exact match + fuzzy (name+DOB); duplicate_reports; official notifies citizen; “respond in a while” flow | How duplicates are found and communicated. |
| 8 | Caching: Redis or Caffeine for schemes, eligibility rules, fragment lookups | How we keep fragmented system fast. |
| 9 | Queries: Citizen create; Official assign and respond; notifications | How grievance/ticket flow works. |
| 10 | Dashboards + UI polish: Admin (schemes, users); Official (requests, duplicates, queries); government-style UI | How each role uses the system daily. |

---

## 10. Summary

- **Citizens:** One-time form → eligibility for all schemes → request → get approved/rejected/duplicate notification; can raise queries.
- **Officials:** Approve/reject requests; see and handle duplicates (notify citizen, wait for response); handle queries; dashboards.
- **Admins:** Add/manage schemes; dashboards.
- **Data:** Main app DB (users, schemes, requests, duplicates, queries); **fragmented DBs** simulated with Aadhaar + fuzzy matching; **caching** for speed.
- **Security:** JWT; role-based access.

Once this understanding is fixed, we can start with **Step 1 (project setup + DB schema)** and then move through each step, with a short “how it works” at each stage.
