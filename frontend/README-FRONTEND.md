# Multi-tenant Alert System - Angular Frontend

## Folder Structure

```
src/app/
├── core/                    # Shared services, guards, interceptors
│   ├── services/
│   │   └── auth.service.ts   # Login, register, JWT storage in localStorage
│   ├── guards/
│   │   └── auth.guard.ts     # Protects /dashboard; redirects to /login if no JWT
│   └── interceptors/
│       └── auth.interceptor.ts  # Attaches JWT to all API requests
├── features/
│   ├── auth/
│   │   ├── login/           # LoginComponent
│   │   └── register/        # RegisterComponent
│   └── dashboard/            # DashboardComponent (protected)
├── app.config.ts            # HttpClient, Router, authInterceptor
└── app.routes.ts            # Routes; dashboard uses canActivate: [authGuard]
```

## Flow

1. **Login**: User enters email/password → POST /api/auth/login → JWT stored in localStorage → Redirect to /dashboard
2. **Register**: User fills form → POST /api/auth/register → Redirect to /login
3. **Dashboard**: AuthGuard checks JWT → GET /api/dashboard/stats (JWT in header via interceptor) → Show stats
4. **Logout**: Clear localStorage → Redirect to /login

## Run

```bash
npm install
npm start
```

App runs at http://localhost:4200. Ensure Spring Boot backend is running at http://localhost:8080.

## Build

```bash
npm run build
```
