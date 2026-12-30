<div align="center">

# Belongi

**Lost it? Found together.**  
A modern Lost & Found platform built with **Spring Boot 4**, **PostgreSQL**, and **native Android (Jetpack Compose)**.

![Java](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Flyway-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt_2.59-3DDC84?style=flat-square&logo=android&logoColor=white)

</div>

---

## Overview

Belongi helps people report lost or found belongings, discover potential matches, verify ownership safely, and reconnect items with their owners. The repository is organized as a monorepo containing the **REST API backend**, **native Android mobile client**, and **UI design system**.

---

## Repository Structure

```text
belongi-new/
├── README.md
└── code/
    ├── backend/
    │   └── api/                          # Spring Boot 4.2.1 REST API (Java 21)
    │       ├── src/main/java/com/belongi/api/
    │       │   ├── auth/                 # Login & JWT token issuance
    │       │   ├── category/             # Hierarchical category management (Admin RBAC)
    │       │   ├── claim/                # JPA entities (Claims & Attachments)
    │       │   ├── common/               # ApiResponse, ErrorResponse, exceptions & handler
    │       │   ├── config/               # SecurityConfig, JwtConfig, PasswordConfig
    │       │   ├── item/                 # JPA entities & ItemRepository
    │       │   ├── notification/         # JPA entities (Notifications)
    │       │   ├── seed/                 # Modular startup seeding (core, admin, category)
    │       │   └── user/                 # Registration, profile lookup & sessions
    │       ├── src/main/resources/
    │       │   ├── application*.yaml     # Shared, dev, and prod profiles
    │       │   └── db/migration/         # Flyway pure schema DDL (V1__create_initial_schema.sql)
    │       └── src/test/                 # JUnit 5 + Mockito unit tests (29 passing)
    └── frontend/
        ├── design/
        │   └── belongi-ui.pen            # pen.dev v2.25 design system (Light + Dark + Logo showcase)
        └── mobile/                       # Native Android app (Kotlin + Compose + Hilt)
            └── app/src/main/
                ├── java/com/belongi/mobile/
                │   ├── core/             # DI modules, Retrofit/OkHttp, Keystore AES-256-GCM session
                │   ├── feature/auth/     # Login & Register (Clean Architecture + MVVM)
                │   └── ui/               # Material 3 theme (Light + Dark) & reusable components
                └── res/                  # strings.xml, colors.xml, vector icons & adaptive launcher
```

---

## Tech Stack

### Backend (`code/backend/api`)
- **Framework:** Spring Boot `4.2.1`, Java `21`, Spring Web MVC, Spring Security (OAuth2 Resource Server JWT)
- **Database:** PostgreSQL, Spring Data JPA (`ddl-auto: validate`, `open-in-view: false`), Flyway
- **Mapping & Boilerplate:** MapStruct `1.6.3`, Lombok
- **Testing:** JUnit 5, Mockito, AssertJ

### Mobile (`code/frontend/mobile`)
- **UI:** Jetpack Compose (BOM `2026.02.01`), Material 3, Custom Light & Dark Themes
- **Architecture:** Clean Architecture (`domain` / `data` / `presentation`) + MVVM + Navigation Compose `2.10.2`
- **DI & Build:** Hilt `2.59.2`, KSP `2.3.6`, AGP `9.4.1`, Kotlin `2.2.10`
- **Networking & Serialization:** Retrofit `3.0.0`, OkHttp `4.12.0`, `kotlinx-serialization-json` `1.9.0`
- **Storage & Security:** Android Keystore (AES-256-GCM) encrypted DataStore for tokens + separate Preferences DataStore for non-sensitive remembered email
- **Testing:** JUnit 4, `kotlinx-coroutines-test` `1.10.2`

---

## Current Implementation Status

| Module | Backend | Mobile | Notes |
|---|---|---|---|
| **Database Schema** | Done | — | 10 tables via Flyway `V1__create_initial_schema.sql` |
| **Modular Data Seeding** | Done | — | `SeedOrchestrator` runs ordered idempotent seeders (`admin`, `category`) in dev & prod |
| **User Registration** | Done | Done | Full validation, optional `phoneNumber` (`<= 20` chars), post-register redirect to Login |
| **Login & JWT Auth** | Done | Done | HS256 JWT access token + hashed refresh token session stored in PostgreSQL; Keystore-encrypted session on device |
| **Category Management** | Done | Planned | Full CRUD, active tree view, `parentId = null` root support, cycle/delete guards, Admin-only RBAC |
| **Design System & Logo** | — | Synced | Light Royal Blue + Dark Neutral Matte Charcoal (`#151718`) & Aqua (`#36D6C5`); Hollow Pin & 3D Cube theme-aware logo + adaptive launcher icon |
| **Item Management & Explore** | Planned | Planned | Entities & `ItemRepository` ready |
| **Claims & Handover Code** | Planned | Planned | Entities ready (`claims`, `claim_attachments`) |
| **Smart / AI Matching** | Planned | Planned | `LOST` ↔ `FOUND` matching engine |
| **Notifications & Profile** | Planned | Planned | Entities ready (`notifications`) |

---

## Design System

The UI source of truth lives in `code/frontend/design/belongi-ui.pen` (Light & Dark themes + logo showcase).

| Token | Light Theme | Dark Theme (Neutral Matte Charcoal) |
|---|---|---|
| **Canvas** | `#F5F8FC` | `#151718` |
| **Card / Default Container** | `#FFFFFF` | `#202325` |
| **Input / Elevated Surface** | `#FFFFFF` (`#E2EAF2` border) | `#272A2D` (`#33373A` hairline) |
| **Primary CTA** | `#1049AD` (`#FFFFFF` text) | `#36D6C5` Aqua (`#06211F` ink) |
| **Primary Text** | `#172B40` | `#E8EAEB` |
| **Secondary Text** | `#718096` | `#A0A6AB` |
| **Found / Lost / Pending** | `#16C9A0` / `#E05252` / `#E8A33D` | `#5BD68E` / `#F07A7A` / `#E9B957` |
| **Logo (Hollow Pin + 3D Cube)** | Variant 2 — Royal Blue + Accent Teal | Variant 1 — Aqua (also used for Launcher & Splash) |

**Mobile UI Standards:**
- Zero hardcoded user-facing strings — all copy lives in `res/values/strings.xml`.
- Zero hardcoded hex colors inside screens — all colors come from `MaterialTheme.colorScheme` and `BelongiTheme.colors`.
- Dynamic Android launcher icon in `drawable/ic_launcher_background.xml` & `drawable/ic_launcher_foreground.xml`.

---

## API Reference

**Base URL:** `http://localhost:8080/api/v1`  
All responses use the standard `ApiResponse<T>` / `ErrorResponse` envelope (`success`, `data`, `timestamp`).

### Auth & Users

| Method | Endpoint | Auth | Purpose | Status |
|---|---|---|---|---|
| `POST` | `/users/register` | Public | Register user (`fullName`, `email`, `password`, `confirmation_password`, optional `phoneNumber`) | `201` / `400` / `409` |
| `POST` | `/auth/login` | Public | Login with `email`, `password`, `deviceType`, optional `deviceName` | `200` / `400` / `401` |
| `GET` | `/users/{userId}` | Authenticated | Fetch public user info | `200` / `404` |

### Category Management

| Method | Endpoint | Auth / Role | Purpose | Status |
|---|---|---|---|---|
| `GET` | `/categories` | `USER`, `ADMIN` | List active categories (`?rootOnly=true`, `?parentId={id}`) | `200` |
| `GET` | `/categories/tree` | `USER`, `ADMIN` | Hierarchical tree of active categories + `subcategories` | `200` |
| `GET` | `/categories/{id}` | `USER`, `ADMIN` | Get single category (inactive visible to `ADMIN` only) | `200` / `404` |
| `GET` | `/categories/admin` | **`ADMIN`** | List all categories (optional `?active=true\|false`) | `200` / `403` |
| `POST` | `/categories` | **`ADMIN`** | Create category (`parentId: null` for top-level parent) | `201` / `400` / `403` / `409` |
| `PUT` | `/categories/{id}` | **`ADMIN`** | Edit category details, parent, and active status | `200` / `400` / `403` / `404` / `409` |
| `PATCH` | `/categories/{id}/status` | **`ADMIN`** | Activate/deactivate category (protects active children & inactive parents) | `200` / `400` / `403` / `404` |
| `DELETE` | `/categories/{id}` | **`ADMIN`** | Safe hard-delete (blocked if linked to subcategories or items) | `200` / `403` / `404` / `409` |

---

## Local Development Setup

### 1. Backend (`code/backend/api`)

1. Create a PostgreSQL database (e.g., `belongi_db`).
2. Copy `.env.example` → `.env` inside `code/backend/api/` (gitignored) and configure:
   ```dotenv
   SPRING_PROFILES_ACTIVE=dev
   SERVER_PORT=8080

   DB_URL=jdbc:postgresql://localhost:5432/belongi_db
   DB_USERNAME=your_db_user
   DB_PASSWORD=your_db_password

   # Base64-encoded 256-bit+ secret for HS256 JWT signing
   JWT_SECRET=your_base64_secret

   # Modular Data Seeding (dev & prod)
   APP_SEED_ENABLED=true
   CATEGORY_SEED_ENABLED=true

   # Initial Admin Bootstrap (runs once if no ADMIN exists)
   ADMIN_SEED_ENABLED=true
   ADMIN_FULL_NAME=Belongi Admin
   ADMIN_EMAIL=admin@belongi.com
   ADMIN_PASSWORD=your_strong_password
   ADMIN_PHONE_NUMBER=
   ```
3. Run the API (IntelliJ Run Configuration or Maven):
   ```powershell
   .\code\backend\api\mvnw.cmd -f code\backend\api\pom.xml spring-boot:run
   ```
   - Flyway automatically creates the schema (`V1__create_initial_schema.sql`).
   - `SeedOrchestrator` runs `AdminDataSeeder` (`order = 100`) and `CategoryDataSeeder` (`order = 200`, seeding 10 default active categories idempotently).
   - **Production note:** Inject all secrets via your platform's Secrets Manager with `SPRING_PROFILES_ACTIVE=prod` (requires `ADMIN_PASSWORD >= 12` chars when seeding). Set `ADMIN_SEED_ENABLED=false` and remove `ADMIN_PASSWORD` after initial bootstrap.

### 2. Android Mobile (`code/frontend/mobile`)

1. Copy `secrets.properties.example` → `secrets.properties` inside `code/frontend/mobile/` (gitignored):
   ```properties
   API_URL_DEBUG=http://10.0.2.2:8080/api/v1/
   API_URL_RELEASE=https://api.belongi.app/api/v1/
   ```
2. Open `code/frontend/mobile` in Android Studio.
3. Ensure **Settings → Build Tools → Gradle → Gradle JDK** points to a **full JDK 25** (with `bin/jlink.exe`, not an IDE extension JRE).
4. Sync Gradle and run on an emulator or device.
   > **Emulator connectivity tip:** If `10.0.2.2:8080` times out due to Windows Firewall or VPN, run `adb reverse tcp:8080 tcp:8080` and temporarily use `http://localhost:8080/api/v1/`.

---

## Testing

### Backend Unit Tests
```powershell
.\code\backend\api\mvnw.cmd -f code\backend\api\pom.xml test
```
Current suites (**29/29 passing**):
- `CategoryServiceImplTest` (13 tests — CRUD, duplicate checks, hierarchy cycles, activation/deactivation guards, safe delete, visibility by role, tree building)
- `AdminDataSeederTest` (9 tests — idempotency, normalization, dev/prod password rules, anti-escalation, concurrency)
- `CategoryDataSeederTest` (5 tests — fresh 10-category seed, full/partial skip, concurrency)
- `SeedOrchestratorTest` (2 tests — deterministic order, global toggle)

### Mobile Unit Tests
Run `LoginTest` and `RegisterTest` directly in Android Studio (or via `.\gradlew.bat testDebugUnitTest` inside `code/frontend/mobile`).

---

## Security Highlights

- **Zero secrets in Git:** `.env` and `secrets.properties` are strictly gitignored (only `.example` templates are tracked).
- **Encrypted local session:** Mobile tokens are encrypted with **Android Keystore AES-256-GCM** in binary DataStore and excluded from cloud backup / device transfer (`backup_rules.xml`, `data_extraction_rules.xml`).
- **Defense-in-depth RBAC:** Admin routes are enforced in both `SecurityConfig` URL matchers and `@PreAuthorize("hasRole('ADMIN')")` method security with clean JSON `400`/`403` responses via `GlobalExceptionHandler`.
- **Safe admin bootstrap:** Refuses to silently escalate an existing non-admin email to `ADMIN` and enforces stronger passwords in `prod`.
