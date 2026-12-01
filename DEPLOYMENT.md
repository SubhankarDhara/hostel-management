# HostelHub Free Cloud Deployment Guide

This repository is preconfigured to deploy **Database + Spring Boot Backend + Angular Frontend** on 100% free tiers.

## Recommended Free Stack

| Layer | Free Provider | Files Included |
|---|---|---|
| **MySQL 8 Database** | **Aiven for MySQL (Free Tier)** | Flyway migrations `V1`–`V8` in `backend/src/main/resources/db/migration/` |
| **Spring Boot Backend** | **Render (Free Docker Web Service)** or **Koyeb (Free Nano)** | `backend/Dockerfile`, `backend/.dockerignore`, `render.yaml` |
| **Angular 22 Frontend** | **Vercel**, **Netlify**, or **Cloudflare Pages** | `frontend/vercel.json`, `frontend/netlify.toml`, `frontend/public/_redirects` |

---

## Step 1 — Push Project to GitHub

If `git` is not installed yet on your PC, install Git for Windows, then push `d:\HostelHub` to a GitHub repository:

```powershell
cd d:\HostelHub
git init
git add .
git commit -m "Initial HostelHub full-stack deployment setup"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/HostelHub.git
git push -u origin main
```

---

## Step 2 — Create Free MySQL 8 Database (Aiven)

1. Sign up at **https://aiven.io/** (no credit card required for the Free MySQL plan).
2. Create a **MySQL 8** service on the **Free** plan.
3. Once running, create a database named `hostelhub` (or note the default `defaultdb` name) and copy the Host, Port, Username, and Password.
4. Build your JDBC URL:
   ```text
   jdbc:mysql://<AIVEN_HOST>:<AIVEN_PORT>/defaultdb?sslMode=REQUIRED&serverTimezone=UTC&characterEncoding=UTF-8
   ```

---

## Step 3 — Deploy Backend for Free (Render or Koyeb)

### Option A: Render (using `render.yaml`)
1. Sign up at **https://render.com/** and connect your GitHub account.
2. Click **New + → Blueprint** and select your `HostelHub` repository (`render.yaml` is detected automatically).
3. Fill in the environment variables:
   - `DB_URL`: your Aiven MySQL JDBC URL from Step 2
   - `DB_USERNAME`: your Aiven MySQL username
   - `DB_PASSWORD`: your Aiven MySQL password
   - `CORS_ALLOWED_ORIGINS`: your frontend URL from Step 4 (e.g. `https://hostelhub-ui.vercel.app`)
   - `ADMIN_PASSWORD`: strong password for `superadmin` (defaults to `ChangeMe@123`)
4. Deploy. On first boot, Flyway automatically creates all 41 tables and seeds demo data (`V1`–`V8`).
5. Verify health check at `https://<your-service>.onrender.com/actuator/health`.

### Option B: Koyeb
1. Create a Web Service on **https://www.koyeb.com/** (Free Nano instance).
2. Set Builder to **Dockerfile**, Root directory `backend`, Dockerfile path `Dockerfile`, Port `8020`, and set the same `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS` environment variables.

---

## Step 4 — Deploy Frontend for Free (Vercel / Netlify / Cloudflare Pages)

1. Update `apiBaseUrl` in `frontend/src/environments/environment.production.ts` to your live backend URL:
   ```ts
   export const environment = {
     production: true,
     apiBaseUrl: 'https://<your-backend-domain>/api'
   };
   ```
   Commit and push that URL change to GitHub.
2. Deploy the `frontend` folder using any of these free hosts:
   - **Vercel**: Import GitHub repo → Root Directory: `frontend` → `vercel.json` handles build (`npm run build`), output (`dist/frontend/browser`), and SPA routing.
   - **Netlify**: Import GitHub repo → Base directory: `frontend` → `netlify.toml` handles build, publish (`dist/frontend/browser`), and SPA redirects.
   - **Cloudflare Pages**: Connect repo → Root directory: `frontend` → Build command: `npm run build` → Build output directory: `dist/frontend/browser` (`public/_redirects` handles SPA routing).
3. Copy your deployed frontend URL (`https://...`) into your backend's `CORS_ALLOWED_ORIGINS` environment variable and redeploy/restart the backend.
