# StyleSync – AI Fashion Assistant Backend

Complete REST API backend built with **Java 17, Spring Boot 3.2.5, Spring Web, Spring Data JPA, Spring Security (JWT + BCrypt), Jakarta Validation, and MySQL 8**.

---

## Architecture Overview

```text
backend/
├── pom.xml
├── database/schema.sql
└── src/main/
    ├── resources/application.properties
    └── java/com/stylesync/
        ├── StyleSyncApplication.java
        ├── config/       # SecurityConfig, CorsConfig, WebMvcConfig, DataInitializer
        ├── controller/   # 8 REST Controllers (/api/auth, users, categories, wardrobe, recommendations, planner, favorites, admin)
        ├── dto/          # Request/Response DTOs with Bean Validation & ApiResponse<T>
        ├── entity/       # 8 MySQL tables + RoleName enum
        ├── exception/    # Custom exceptions + GlobalExceptionHandler
        ├── repository/   # Spring Data JPA repositories with filter queries
        ├── security/     # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
        └── service/      # Business logic, FileStorageService, RecommendationStrategy + RuleBasedEngine
```

---

## Database Setup (MySQL)

1. Start MySQL 8 server.
2. Optionally run [`database/schema.sql`](database/schema.sql) manually:
   ```sql
   mysql -u root -p < backend/database/schema.sql
   ```
   *(The app also auto-creates `stylesync_db` and tables via `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`.)*
3. Configure credentials via environment variables or edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/stylesync_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```

### Auto-Seeded Demo Accounts (via `DataInitializer`)
| Role  | Email | Password |
|-------|-------|----------|
| User  | `elena@stylesync.ai` | `password123` |
| Admin | `admin@stylesync.ai` | `admin123` |

---

## How to Run

```bash
cd backend
mvn clean spring-boot:run
```

Or build an executable JAR:

```bash
cd backend
mvn clean package -DskipTests
java -jar target/stylesync-backend-1.0.0.jar
```

The API starts on **`http://localhost:8080`**.

---

## REST API Reference

All responses use a consistent JSON envelope:

```json
{
  "success": true,
  "message": "Success",
  "data": { ... },
  "timestamp": "2026-12-22T15:30:00"
}
```

Send JWT tokens in protected requests via header:
`Authorization: Bearer <token>`

### 1. Authentication (`/api/auth`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | Public | Register a new user (`ROLE_USER`) and receive JWT |
| POST | `/api/auth/login` | Public | Login user/admin and receive JWT |
| GET  | `/api/auth/me` | User/Admin | Fetch currently authenticated user |

### 2. Users (`/api/users`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET  | `/api/users/me` | User/Admin | View own profile |
| PUT  | `/api/users/me` | User/Admin | Update name, location, bio, style, sizes, palette & notifications |
| POST | `/api/users/me/avatar` | User/Admin | Upload avatar (`multipart/form-data`, field: `file`) |
| PUT  | `/api/users/me/password` | User/Admin | Change password (verifies current password) |

### 3. Categories (`/api/categories`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/categories` | Public | List active fashion categories with item counts |
| GET | `/api/categories/{id}` | Public | Get category by ID |

### 4. Wardrobe (`/api/wardrobe`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET    | `/api/wardrobe?categoryId=&season=&color=&search=` | User/Admin | List & filter own wardrobe items |
| GET    | `/api/wardrobe/{id}` | User/Admin | Get single wardrobe item |
| POST   | `/api/wardrobe` | User/Admin | Create item with image (`multipart/form-data`: `data` JSON + `image` file) |
| POST   | `/api/wardrobe/json` | User/Admin | Create item using JSON payload |
| PUT    | `/api/wardrobe/{id}` | User/Admin | Update item details |
| POST   | `/api/wardrobe/{id}/image` | User/Admin | Upload/replace garment image (`file`) |
| PATCH  | `/api/wardrobe/{id}/wear` | User/Admin | Increment wear count |
| DELETE | `/api/wardrobe/{id}` | User/Admin | Delete item & stored image |

### 5. AI Outfit Recommendations (`/api/recommendations`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET    | `/api/recommendations/outfits?occasion=&style=&season=&search=` | Public | Browse published outfits catalog |
| GET    | `/api/recommendations/outfits/{id}` | Public | Get single outfit details |
| POST   | `/api/recommendations/generate` | User/Admin | Run rule-based engine (extensible for AI API) & persist to history |
| GET    | `/api/recommendations/history` | User/Admin | Fetch user's recommendation history |
| DELETE | `/api/recommendations/history/{id}` | User/Admin | Delete a history entry |

### 6. Outfit Planner (`/api/planner`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET    | `/api/planner?startDate=&endDate=&dayOfWeek=` | User/Admin | Get calendar plans |
| GET    | `/api/planner/{id}` | User/Admin | Get single plan |
| POST   | `/api/planner` | User/Admin | Add/replace outfit on a calendar date |
| PUT    | `/api/planner/{id}` | User/Admin | Update plan details |
| POST   | `/api/planner/auto-fill` | User/Admin | Auto-fill open days in current week |
| DELETE | `/api/planner/{id}` | User/Admin | Delete plan |

### 7. Favorites (`/api/favorites`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET    | `/api/favorites` | User/Admin | List saved favorite outfits |
| POST   | `/api/favorites/{outfitId}` | User/Admin | Save outfit to favorites |
| POST   | `/api/favorites/{outfitId}/toggle` | User/Admin | Toggle favorite on/off |
| DELETE | `/api/favorites/{outfitId}` | User/Admin | Remove favorite |

### 8. Admin Management (`/api/admin` — requires `ROLE_ADMIN`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | `/api/admin/dashboard` | Full stats, occasion/style/category breakdowns, recent users & recommendations |
| GET    | `/api/admin/recommendations` | Platform-wide recommendation activity feed |
| GET    | `/api/admin/users?search=&role=&active=` | Search & filter users |
| POST   | `/api/admin/users` | Create user or admin |
| PUT    | `/api/admin/users/{id}` | Update user details/role/status |
| PATCH  | `/api/admin/users/{id}/status` | Toggle Active/Inactive |
| DELETE | `/api/admin/users/{id}` | Delete user |
| GET    | `/api/admin/categories` | List all categories (incl. Hidden) with item counts |
| POST   | `/api/admin/categories` | Create category |
| PUT    | `/api/admin/categories/{id}` | Update category |
| DELETE | `/api/admin/categories/{id}` | Delete category (protected if items exist) |
| GET    | `/api/admin/outfits?occasion=&status=&search=` | List all outfits |
| POST   | `/api/admin/outfits` | Create outfit (`multipart/form-data`: `data` + `image`) |
| POST   | `/api/admin/outfits/json` | Create outfit (JSON) |
| PUT    | `/api/admin/outfits/{id}` | Update outfit |
| PATCH  | `/api/admin/outfits/{id}/featured` | Toggle featured homepage flag |
| DELETE | `/api/admin/outfits/{id}` | Delete outfit & dependent records |

---

## Connecting the Existing `/frontend`

CORS is pre-enabled for `http://127.0.0.1:5500`, `http://localhost:5500`, and port `3000`.
Example `fetch` helper to connect `frontend/js/` to the live backend:

```javascript
const API_BASE = 'http://localhost:8080/api';

async function apiRequest(path, options = {}) {
  const token = localStorage.getItem('stylesync_jwt');
  const headers = { ...(options.headers || {}) };
  if (!(options.body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const json = await res.json();
  if (!res.ok) throw new Error(json.message || 'API request failed');
  return json.data;
}

// Example: Login
const { token, user } = await apiRequest('/auth/login', {
  method: 'POST',
  body: JSON.stringify({ email: 'elena@stylesync.ai', password: 'password123' })
});
localStorage.setItem('stylesync_jwt', token);
```

---

## Future AI API Integration

The recommendation module uses the **`RecommendationStrategy`** interface (`com.stylesync.service.RecommendationStrategy`).  
To integrate Gemini / OpenAI / custom ML models, create a new `@Component` implementing `RecommendationStrategy`, inject your API client, and switch the active bean based on `app.recommendation.engine=AI_API` — zero controller or database changes required.
