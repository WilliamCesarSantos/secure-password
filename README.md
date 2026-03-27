# Secure Password (Spring Boot 4 + Kotlin + Argon2)

Sample project that demonstrates user registration and login with passwords protected by **Argon2id**.

## Stack

- Spring Boot 4 (MVC + REST)
- Kotlin
- Spring Data JPA
- PostgreSQL
- `Argon2PasswordEncoder` (Spring Security Crypto)

## Main structure

- `src/main/kotlin/br/com/will/classes/securepassword/controller/UserController.kt`
- `src/main/kotlin/br/com/will/classes/securepassword/service/UserService.kt`
- `src/main/kotlin/br/com/will/classes/securepassword/config/PasswordEncoderConfig.kt`
- `src/main/kotlin/br/com/will/classes/securepassword/entity/User.kt`

## How Argon2 is applied

- **Registration** (`POST /api/users/register`):
  - receives the password in plain text
  - combines the password with the user email and the `PASSWORD_PEPPER` environment variable
  - generates a hash with `argon2Encoder.encode(...)`
  - persists only `passwordHash` in the `users` table

- **Login** (`POST /api/users/login`):
  - looks up the user by email
  - rebuilds the same password material with email + pepper
  - validates with `argon2Encoder.matches(typedPassword, storedHash)`
  - does not compare the password or hash manually

## Required environment variable

```bash
export PASSWORD_PEPPER="change-this-to-a-strong-secret"
```

## Start the PostgreSQL database

```bash
docker compose up -d
```

Database configured in `docker-compose.yml`:
- database: `securepassword`
- user: `postgres`
- password: `postgres`
- port: `5432`

## Run the application

```bash
export PASSWORD_PEPPER="change-this-to-a-strong-secret"
./gradlew bootRun
```

## Run the tests

```bash
export PASSWORD_PEPPER="test-password-pepper"
./gradlew test
```

## Endpoints

### Registration

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "William",
    "email": "william@example.com",
    "password": "minhasenha123"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "william@example.com",
    "password": "minhasenha123"
  }'
```

## Notes

- This project is educational and does not implement JWT/session handling.
- In production, use environment variables for database credentials.
- Keep `PASSWORD_PEPPER` outside the codebase and rotate it carefully, because changing it invalidates existing password verification.
- Never log plain-text passwords.

