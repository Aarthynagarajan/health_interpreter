# Personal Health Report Interpreter (HealthVerify)

HealthVerify is a production-grade MVP designed to help users upload laboratory report PDFs (such as blood tests) and receive AI-generated interpretations, identified health patterns, and doctor discussion guides in simple language.

---

## 1. System Architecture

HealthVerify utilizes a decoupled client-server model:
- **Frontend SPA**: React 19, Vite, TypeScript, Tailwind CSS, Axios, and React Query.
- **Backend API**: Java 21, Spring Boot 3, Spring Security, Spring Data JPA (Hibernate), Apache PDFBox (for PDF text mining), and Google Gemini API (for AI analysis).
- **Database**: MySQL 8.0.

### Architecture Workflow Diagram
```mermaid
graph TD
    A[React SPA Client] -->|HTTPS REST API| B[Spring Boot REST API]
    B -->|Spring Security / JWT| C[Security Filter Context]
    B -->|JPA / Hibernate| D[(MySQL Database)]
    B -->|PDFBox 3.x| E[PDF Ingestion & Miner]
    B -->|Google GenAI Client| F[Gemini API Service]
    E -->|Extracted Text| G[Regex & Rules Engine]
    G -->|Normalized Markers| H[Severity & Range Engine]
    H -->|Analysis Results| F
```

---

## 2. Database ER Diagram

The MySQL database contains constraints, foreign key mappings, and indexing on critical search parameters.

```mermaid
erDiagram
    users ||--o{ reports : uploads
    reports ||--o{ test_results : contains
    reports ||--o{ health_patterns : identifies
    reports ||--o{ doctor_questions : recommends
    reports ||--o{ analysis_history : logs
    reference_ranges ||--o{ test_results : bounds
    
    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar role
        timestamp created_at
        timestamp updated_at
    }
    
    reports {
        bigint id PK
        bigint user_id FK
        varchar file_name
        bigint file_size
        varchar file_type
        longtext raw_text
        varchar status
        int health_score
        timestamp created_at
        timestamp updated_at
    }

    reference_ranges {
        bigint id PK
        varchar test_name
        double min_value
        double max_value
        varchar unit
        varchar gender
        int min_age
        int max_age
        timestamp created_at
        timestamp updated_at
    }

    test_results {
        bigint id PK
        bigint report_id FK
        varchar test_name
        double value
        varchar unit
        bigint reference_range_id FK
        varchar severity
        double confidence
        timestamp created_at
        timestamp updated_at
    }

    health_patterns {
        bigint id PK
        bigint report_id FK
        varchar pattern_name
        text description
        double confidence
        varchar severity
        timestamp created_at
        timestamp updated_at
    }

    doctor_questions {
        bigint id PK
        bigint report_id FK
        varchar question_text
        text explanation
        timestamp created_at
        timestamp updated_at
    }

    analysis_history {
        bigint id PK
        bigint report_id FK
        varchar step_name
        varchar status
        text error_message
        timestamp created_at
        timestamp updated_at
    }

    audit_logs {
        bigint id PK
        bigint user_id
        varchar action
        text details
        varchar ip_address
        timestamp created_at
        timestamp updated_at
    }
```

---

## 3. REST API Contract Specification

All endpoints under `/api` (excluding `/api/auth/**`) require a valid Bearer JWT token in the `Authorization` header.

### Authentication Endpoints

#### `POST /api/auth/register`
- **Request Body**:
  ```json
  {
    "username": "jane_doe",
    "email": "jane@healthverify.com",
    "password": "strong_password123"
  }
  ```
- **Response (200 OK)**:
  ```json
  {
    "accessToken": "ey...",
    "refreshToken": "ey...",
    "tokenType": "Bearer",
    "username": "jane_doe",
    "email": "jane@healthverify.com",
    "role": "ROLE_USER"
  }
  ```

#### `POST /api/auth/login`
- **Request Body**:
  ```json
  {
    "username": "jane_doe",
    "password": "strong_password123"
  }
  ```
- **Response (200 OK)**: Same structure as `/register`.

#### `POST /api/auth/refresh`
- **Request Body**:
  ```json
  {
    "refreshToken": "ey..."
  }
  ```
- **Response (200 OK)**:
  ```json
  {
    "accessToken": "ey...",
    "refreshToken": "ey...",
    "tokenType": "Bearer"
  }
  ```

---

### Ingestion & Analysis Endpoints

#### `POST /api/reports/upload`
- **Content-Type**: `multipart/form-data`
- **Parameter**: `file` (PDF, max 10MB)
- **Response (201 Created)**:
  ```json
  {
    "id": 1,
    "fileName": "blood_report.pdf",
    "fileSize": 123456,
    "fileType": "application/pdf",
    "status": "ANALYZED",
    "healthScore": 85,
    "createdAt": "2026-06-24T15:20:18"
  }
  ```

#### `GET /api/reports/dashboard`
- **Response (200 OK)**:
  ```json
  {
    "totalReports": 3,
    "abnormalResultsCount": 4,
    "patternsCount": 1,
    "questionsCount": 2,
    "averageHealthScore": 88
  }
  ```

#### `GET /api/results/{reportId}`
- **Response (200 OK)**:
  ```json
  [
    {
      "id": 1,
      "testName": "Ferritin",
      "value": 12.0,
      "unit": "ng/mL",
      "minRange": 15.0,
      "maxRange": 150.0,
      "severity": "MILDLY_LOW",
      "confidence": 95.0
    }
  ]
  ```

#### `GET /api/patterns/{reportId}`
- **Response (200 OK)**:
  ```json
  [
    {
      "id": 1,
      "patternName": "Iron Deficiency Pattern",
      "description": "Low ferritin storage levels indicate depletion of iron stores...",
      "confidence": 90.0,
      "severity": "MODERATE"
    }
  ]
  ```

#### `GET /api/questions/{reportId}`
- **Response (200 OK)**:
  ```json
  [
    {
      "id": 1,
      "questionText": "Could my low Ferritin levels explain my fatigue?",
      "explanation": "Ferritin measures stored iron. Deficiencies commonly trigger fatigue..."
    }
  ]
  ```

---

## 4. Local Setup Instructions

### Prerequisites
- **Java**: JDK 21
- **Node.js**: v20 or higher
- **Docker**: Optional (highly recommended for MySQL setup)

### Step 1: Run the Database
You can spin up a local MySQL instance using Docker Compose:
```bash
docker-compose up -d db
```
Alternatively, create a local MySQL schema called `health_interpreter` on port `3306`, username `root`, password `password`.

### Step 2: Build & Start Backend API
Move into the backend directory, configure your Gemini API Key in `src/main/resources/application.yml` (or set `GEMINI_API_KEY` as an environment variable), and launch:
```bash
cd backend
./mvnw spring-boot:run
```
*(If no API Key is configured, the application automatically triggers the deterministic mock generator fallback).*

### Step 3: Launch React Frontend
Move into the frontend folder, install packages, and spin up the Vite development server:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

---

## 5. Production Deployment Instructions

### Database (Railway / AWS RDS)
1. Provision a MySQL 8.0 database.
2. Note down the JDBC Connection URL, username, and password.

### Backend REST API (Render / Elastic Beanstalk)
1. Deploy using Render's Blueprint (`render.yaml` provided). It compiles the multi-stage Docker build automatically.
2. In your Render control panel, supply these environment variables:
   - `DATABASE_URL`: `jdbc:mysql://<your_railway_host>:3306/<db_name>?useSSL=true`
   - `DATABASE_USER`: `<username>`
   - `DATABASE_PASSWORD`: `<password>`
   - `JWT_SECRET`: A long secure string (e.g. HS512 base)
   - `GEMINI_API_KEY`: Your live Google Gemini API key.

### Frontend SPA (Vercel)
1. Connect your git repository to Vercel.
2. Root directory: `frontend`.
3. Framework Preset: `Vite`.
4. Build command: `npm run build`.
5. Output directory: `dist`.
6. Deploy. The `vercel.json` ensures that all routing resolves to `index.html` and API requests are securely proxied.
