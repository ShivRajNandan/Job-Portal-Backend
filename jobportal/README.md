# Job Portal Backend System

A scalable RESTful backend for a job portal supporting job posting, search with filtering and pagination, and application tracking — built with Spring Boot, Spring Security, JWT, and MySQL.

---

## Tech Stack

- **Java 17**
- **Spring Boot 3.2**
- **Spring Security + JWT** — stateless authentication
- **Spring Data JPA + Hibernate** — ORM and database interaction
- **MySQL** — relational database with indexing for optimized queries
- **Docker** — containerized deployment
- **Lombok** — boilerplate reduction
- **Maven** — build tool

---

## Project Structure

```
src/main/java/com/jobportal/
├── JobPortalApplication.java
├── config/
│   └── SecurityConfig.java               # Spring Security + JWT filter chain
├── controller/
│   ├── AuthController.java               # Register, Login
│   ├── JobController.java                # Job CRUD + search with pagination
│   ├── ApplicationController.java        # Apply, track, update status
│   └── AdminController.java              # Admin user management
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── JobRequest.java
│   │   └── ApplicationRequest.java
│   └── response/
│       └── AuthResponse.java
├── entity/
│   ├── User.java
│   ├── Role.java                         # Enum: ROLE_ADMIN, ROLE_RECRUITER, ROLE_CANDIDATE
│   ├── Job.java                          # Indexed on title, location, company, jobType
│   ├── JobType.java                      # Enum: FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP, REMOTE
│   ├── JobApplication.java               # Unique constraint: one application per candidate per job
│   └── ApplicationStatus.java            # Enum: APPLIED, UNDER_REVIEW, SHORTLISTED, REJECTED, HIRED
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   ├── UnauthorizedException.java
│   └── GlobalExceptionHandler.java       # Centralized error handling
├── repository/
│   ├── UserRepository.java
│   ├── JobRepository.java                # Custom JPQL query with multi-filter + pagination
│   └── JobApplicationRepository.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtAuthFilter.java
│   └── UserDetailsServiceImpl.java
└── service/
    ├── AuthService.java
    ├── JobService.java
    ├── ApplicationService.java
    └── impl/
        ├── AuthServiceImpl.java
        ├── JobServiceImpl.java
        └── ApplicationServiceImpl.java
```

---

## Setup and Installation

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8+

### 1. Clone the Repository

```bash
git clone https://github.com/ShivRajNandan/Job-Portal-Backend.git
cd Job-Portal-Backend
```

### 2. Configure the Database

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/job_portal_db?createDatabaseIfNotExist=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run the Application

```bash
mvn clean install
mvn spring-boot:run
```

Application starts at: `http://localhost:8080`

---

## Docker Deployment

```bash
docker build -t job-portal-backend .

docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/job_portal_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  job-portal-backend
```

---

## Role-Based Access Control

| Role | Permissions |
|------|-------------|
| `ROLE_CANDIDATE` | Register, Login, Search jobs, Apply to jobs, Track own applications |
| `ROLE_RECRUITER` | Register, Login, Post/Update/Delete own jobs, View applicants, Update application status |
| `ROLE_ADMIN` | All permissions + Manage all users |

> Admin role must be assigned directly in the database. Candidates and Recruiters self-register with their chosen role.

---

## API Endpoints

### Authentication — `/api/auth`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register as CANDIDATE or RECRUITER |
| POST | `/api/auth/login` | Public | Login and receive JWT token |

**Register Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secret123",
  "role": "ROLE_CANDIDATE"
}
```

**Login Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "john@example.com",
  "role": "ROLE_CANDIDATE"
}
```

---

### Jobs — `/api/jobs`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/jobs/all` | Public | Get all active jobs (paginated) |
| GET | `/api/jobs/{id}` | Public | Get job by ID |
| GET | `/api/jobs/search` | Public | Search with filters + pagination |
| POST | `/api/jobs/post` | RECRUITER | Post a new job |
| PUT | `/api/jobs/update/{id}` | RECRUITER | Update own job |
| DELETE | `/api/jobs/delete/{id}` | RECRUITER | Deactivate own job |
| GET | `/api/jobs/my-jobs` | RECRUITER | View own posted jobs (paginated) |

**Search Endpoint — Query Parameters:**

```
GET /api/jobs/search?title=developer&location=bangalore&jobType=FULL_TIME&experienceLevel=fresher&page=0&size=10&sort=createdAt,desc
```

**Post Job Request:**
```json
{
  "title": "Backend Developer",
  "company": "TechCorp",
  "location": "Bangalore",
  "description": "We are looking for a Java developer...",
  "requirements": "Spring Boot, MySQL, REST APIs",
  "jobType": "FULL_TIME",
  "minSalary": 400000,
  "maxSalary": 800000,
  "experienceLevel": "Fresher"
}
```

---

### Applications — `/api/applications`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/applications/apply` | CANDIDATE | Apply to a job |
| GET | `/api/applications/my-applications` | CANDIDATE | View own applications (paginated) |
| GET | `/api/applications/{id}` | CANDIDATE | View application by ID |
| GET | `/api/applications/job/{jobId}` | RECRUITER | View applicants for a job |
| GET | `/api/applications/job/{jobId}?status=SHORTLISTED` | RECRUITER | Filter applicants by status |
| PATCH | `/api/applications/{id}/status?status=` | RECRUITER / ADMIN | Update application status |

**Apply Request:**
```json
{
  "jobId": 1,
  "coverLetter": "I am excited to apply for this position...",
  "resumeLink": "https://drive.google.com/myresume"
}
```

**Application Status Values:** `APPLIED`, `UNDER_REVIEW`, `SHORTLISTED`, `REJECTED`, `HIRED`

---

### Admin — `/api/admin`

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/admin/users` | ADMIN | Get all users (paginated) |
| GET | `/api/admin/users/{id}` | ADMIN | Get user by ID |
| DELETE | `/api/admin/users/{id}` | ADMIN | Delete user |

---

## Key Features

- **JWT Authentication** — stateless token-based security
- **3-Role RBAC** — ADMIN, RECRUITER, CANDIDATE with endpoint-level access control
- **Pagination and Filtering** — all list endpoints support `page`, `size`, and `sort` query params
- **Optimized Search** — custom JPQL query with multi-field filtering backed by database indexes on `title`, `location`, `company`, and `jobType`
- **Duplicate Prevention** — unique constraint prevents a candidate from applying to the same job twice
- **Soft Delete for Jobs** — deactivating a job sets `active = false` instead of deleting records
- **Global Exception Handling** — consistent JSON error responses
- **Bean Validation** — all request DTOs validated on entry

---

## Example Flow

**Candidate Flow:**
1. Register → `POST /api/auth/register` with `role: ROLE_CANDIDATE`
2. Login → `POST /api/auth/login` → copy token
3. Search jobs → `GET /api/jobs/search?title=java&location=bangalore`
4. Apply → `POST /api/applications/apply`
5. Track → `GET /api/applications/my-applications`

**Recruiter Flow:**
1. Register → `POST /api/auth/register` with `role: ROLE_RECRUITER`
2. Login → get token
3. Post job → `POST /api/jobs/post`
4. View applicants → `GET /api/applications/job/{jobId}`
5. Shortlist → `PATCH /api/applications/{id}/status?status=SHORTLISTED`

---

## Author

**Shiv Raj Nandan**  
GitHub: [github.com/ShivRajNandan](https://github.com/ShivRajNandan)
