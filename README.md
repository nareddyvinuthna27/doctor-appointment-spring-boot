# Doctor Appointment Management System (Spring Boot Backend)

Scalable RESTful healthcare appointment backend built with **Java 17, Spring Boot, Spring Data JPA, Spring Security (JWT), and MySQL/H2**.

## Key Features
- **3 Role-Based Modules:** `ADMIN`, `DOCTOR`, `PATIENT` secured with stateless JWT authentication and BCrypt password hashing.
- **Double-Booking Prevention:** Normalized schema (`users`, `doctors`, `appointments`) with composite unique constraint `uk_doctor_date_slot(doctor_id, appointment_date, time_slot)`.
- **Centralized Error Handling:** `@RestControllerAdvice` cleanly handles validation errors, bad requests, and slot conflicts (`409 Conflict`).

## REST Endpoints (7 Endpoints)
- `POST /api/auth/register` — Register Admin, Doctor, or Patient
- `POST /api/auth/login` — Authenticate and receive JWT token
- `GET /api/doctors` — List all doctors (optional `?specialization=...` filter)
- `POST /api/appointments` — Book appointment slot (`ROLE_PATIENT`)
- `GET /api/appointments/my` — View patient's appointments (`ROLE_PATIENT`)
- `PATCH /api/appointments/{id}/cancel` — Cancel appointment (`ROLE_PATIENT` / `ROLE_ADMIN`)
