# Admin Frontend (Vue 3 + Vite + Element Plus)

## Dev

1. Node 18+
2. Install deps
   - npm install
3. Run
   - npm run dev

Vite dev server runs at http://localhost:5173 and proxies `/api` to `http://localhost:8085`.

## Structure
- src/router: routes and guards
- src/store: Pinia auth store
- src/api/http.ts: Axios client with token and 401 handling
- src/layouts/AdminLayout.vue: Shell layout with menu and header
- src/views:
  - Login, Dashboard
  - categories/CategoryList: CRUD
  - solutions/SolutionList: CRUD + product linking
  - quotes/QuoteList: list, status change, basic edit

## Backend assumptions
- Backend runs at `http://localhost:8085`
- Auth endpoints:
  - POST `/admin/login`
  - GET `/admin/profile`
- Admin resources:
  - `/admin/categories`, `/admin/solutions`, `/admin/quotes`, `/admin/products`

Update `vite.config.ts` if backend host/port differ.
