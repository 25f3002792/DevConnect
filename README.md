# DevConnect — Group C

Spring Boot REST API for managing **Developer** profiles and **Project** listings (`com.devconnect:DevConnect`, Spring Boot `4.1.2`, Java `17+`).

---

## Setup & Database Instructions

1. **Prerequisites**
   - JDK 17+ (verified with JDK 19)
   - PostgreSQL running on `localhost:5432`

2. **Database Configuration** (`src/main/resources/application.properties`)
   - URL: `jdbc:postgresql://localhost:5432/devconnectc`
   - Username / Password: `devconnect_c` / `scaler123`
   - JPA DDL: `spring.jpa.hibernate.ddl-auto=update`

   Create the database/user and grant `public` schema permissions (required on PostgreSQL 15+):
   ```sql
   CREATE USER devconnect_c WITH PASSWORD 'scaler123';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   \c devconnectc
   GRANT ALL ON SCHEMA public TO devconnect_c;
   ```

3. **Build & Run**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   The server listens on `http://localhost:8080`.

---

## Endpoints

### Health
- `GET /health` — Service health check (`200 OK`)
- `GET /api/v1/status` — Service metadata JSON (`200 OK`)

### Developers (`/api/v1/developers`)
| Method | Path | Description | Success Status | Error Statuses |
|---|---|---|---|---|
| `GET` | `/api/v1/developers` | List all developers | `200 OK` | — |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK` | `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive skill search | `200 OK` | — |
| `POST` | `/api/v1/developers` | Create developer | `201 Created` | `400 Bad Request`, `409 Conflict` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Projects (`/api/v1/projects`)
| Method | Path | Description | Success Status | Error Statuses |
|---|---|---|---|---|
| `GET` | `/api/v1/projects` | List all projects | `200 OK` | — |
| `GET` | `/api/v1/projects/{projectId}` | Get project by ID | `200 OK` | `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive skill/techStack search | `200 OK` | — |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned by developer ID | `200 OK` | `404 Not Found` |
| `POST` | `/api/v1/projects` | Create project | `201 Created` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |

---

## Request / Response DTOs

Generated IDs (`id`, `projectId`) and timestamps (`createdAt`, `updatedAt`, `projectCreatedAt`) are server-controlled and excluded from all request DTOs. Related entities are represented by IDs or summary fields rather than nested entity graphs.

### Developer DTOs
- **`CreateDeveloperRequest`** (`POST`) & **`ReplaceDeveloperRequest`** (`PUT`):
  - `name` (`String`, required, 2–100 chars)
  - `email` (`String`, required, valid email, max 100 chars, unique)
  - `phoneNumber` (`String`, required, max 255 chars, unique)
  - `bio` (`String`, required, max 2000 chars)
  - `city` (`String`, optional, max 100 chars)
  - `yearsOfExperience` (`Double`, required, `0..60`)
  - `githubUrl` (`String`, optional, max 255 chars)
  - `linkedInUrl` (`String`, optional, max 255 chars)
  - `skills` (`List<String>`, optional, non-blank skill names)
- **`UpdateDeveloperRequest`** (`PATCH`):
  - Same mutable fields, all optional. Omitted fields and explicit `null` values leave existing values unchanged.
- **`DeveloperResponse`** / **`DeveloperListResponse`**:
  - `DeveloperResponse`: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills` (`List<String>`), `createdAt`, `updatedAt`.
  - `DeveloperListResponse`: `developers` (`List<DeveloperResponse>`), `count` (`int`).

### Project DTOs
- **`CreateProjectRequest`** (`POST`) & **`ReplaceProjectRequest`** (`PUT`):
  - `projectTitle` (`String`, required, 2–200 chars, unique case-insensitively)
  - `projectDescription` (`String`, required, max 2000 chars)
  - `ownerId` (`Long`, required, positive, must reference an existing `Developer`)
  - `skills` (`List<String>`, optional, non-blank)
  - `techStack` (`List<String>`, optional, non-blank)
  - `gitHubUrl` (`String`, optional, max 255 chars)
  - `memberIds` (`List<Long>`, optional, positive, each must reference an existing `Developer`)
- **`UpdateProjectRequest`** (`PATCH`):
  - Same mutable fields, all optional. Omitted fields and explicit `null` values leave existing values unchanged.
- **`ProjectResponse`** / **`ProjectListResponse`**:
  - `ProjectResponse`: `projectId`, `projectTitle`, `projectDescription`, `ownerId`, `ownerName`, `skills` (`List<String>`), `techStack` (`List<String>`), `gitHubUrl`, `memberIds` (`List<Long>`), `projectCreatedAt`.
  - `ProjectListResponse`: `projects` (`List<ProjectResponse>`), `count` (`int`).

---

## Checks Performed & Incomplete Work

### Checks Performed
- **Compilation & Packaging**: `.\mvnw.cmd package -DskipTests` succeeded with JDK 19 (`target=17`).
- **Controller WebMvc Tests**: `.\mvnw.cmd test "-Dtest=DeveloperControllerTest,ProjectControllerTest"` passed **19/19** tests (`9` in `DeveloperControllerTest`, `10` in `ProjectControllerTest`), verifying routes, DTO binding/validation, and `200`/`201`/`400`/`404`/`409` responses with mocked services.

### Incomplete Work
- **Live PostgreSQL & Restart Persistence Verification**: Running the packaged JAR against `jdbc:postgresql://localhost:5432/devconnectc` failed on `POST /api/v1/developers` (`500 Internal Server Error`) because the `devconnect_c` role lacked `public` schema permissions (`PSQLException: ERROR: permission denied for schema public`). Live CRUD, search, conflict, and restart persistence checks have not yet been completed against PostgreSQL.
- **Full Context Test (`DevConnectApplicationTests`)**: Not run because it requires a working PostgreSQL schema connection.