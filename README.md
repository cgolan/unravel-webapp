# Unravel WebApp Challenge (Java 21 + Spring Boot)

This project implements the Unravel backend coding challenge in a small Spring Boot app using Java 21.

It focuses on:

- Thread-safe session management
- Fixing a memory leak caused by large per-session data
- Priority-based producer–consumer concurrency
- Avoiding deadlocks in multi-threaded code
- Database connection pooling with HikariCP and basic monitoring

---

## Tech Stack

- Java 21
- Spring Boot 4.x (web, JDBC, scheduling)
- HikariCP (connection pooling)
- H2 in-memory database (for simplicity)
- JUnit 5

---

## Build & Run

### Requirements

- JDK 21
- Maven 3.x

### Build

```bash 
 mvn clean package
```

### Run

```bash
 mvn spring-boot:run
```

The application starts on **http://localhost:8080**.

---

## Session API (Task 1 + 2)

Thread-safe, in-memory session management exposed via REST.

### Endpoints

- **Login**

  ```http
  POST /api/sessions/login/{userId}
  ```

  Returns a session ID for the given user. Multiple concurrent logins for the same user will return the **same** session ID (no race conditions).

- **Get session**

  ```http
  GET /api/sessions/{userId}
  ```

  Returns the session ID for a user.  
  If no session exists, a `404 Session not found` error is returned.

- **Logout**

  ```http
  POST /api/sessions/logout/{userId}
  ```

  Removes the session and its associated cached data (see Task 2).

### Implementation Notes

- `Session` (`com.unravel.model`)
  - Immutable session model (sessionId, userId, timestamps).
- `SessionService` (`com.unravel.service`)
  - Uses `ConcurrentHashMap` via `SessionRepository`.
  - Uses `compute` to atomically create or get sessions, avoiding check-then-act races.
- `SessionRepository` + `InMemorySessionRepository` (`com.unravel.repository`)
  - Thread-safe access to session store.
- `SessionController`, `SessionExceptionHandler` (`com.unravel.controller`)
  - Simple REST controller and `@RestControllerAdvice` mapping missing sessions to HTTP 404.

---

## Manual API Testing (curl / Postman)

Assuming the app is running on `http://localhost:8080`.

### 1) Login – create/get session

**Request**

- Method: `POST`  
- URL: `http://localhost:8080/api/sessions/login/user123`

**curl**

```bash
curl -X POST "http://localhost:8080/api/sessions/login/user123"
```

**Example response**

```text
Login successful. Session ID: SESSION_3b8a7f94-4c0b-4c64-a1be-1c9e2c7b4e30
```

Calling this multiple times for the same `user123` should return the **same** session ID.

---

### 2) Get session details

**Request**

- Method: `GET`  
- URL: `http://localhost:8080/api/sessions/user123`

**curl**

```bash
curl "http://localhost:8080/api/sessions/user123"
```

**Example response**

```text
Session ID for user user123: SESSION_3b8a7f94-4c0b-4c64-a1be-1c9e2c7b4e30
```

If the session does not exist:

- Status: `404`
- Body:

```text
Session not found for user user123
```

---

### 3) Logout

**Request**

- Method: `POST`  
- URL: `http://localhost:8080/api/sessions/logout/user123`

**curl**

```bash
curl -X POST "http://localhost:8080/api/sessions/logout/user123"
```

**Example response**

```text
Logout successful.
```

After logout, a `GET /api/sessions/user123` should return `404`.

---

## Memory Management & Caching (Task 2)

The original challenge simulates a memory leak by storing large `byte[]` blobs per session in a static `HashMap`.

This project replaces it with:

- `SessionDataCache` (`com.unravel.cache`)
  - Uses `ConcurrentHashMap` for thread-safe access.
  - Stores large blobs per `sessionId`.
  - Enforces a **maximum number of entries** to prevent unbounded growth.
  - Provides simple introspection (`entryCount()`, `totalBytes()`).

Integration with sessions:

- On **login**, `SessionService` stores a large blob into `SessionDataCache` for that session.
- On **logout**, the blob is removed from the cache.

This ties memory usage directly to the session lifecycle and avoids the original leak.

---

## Concurrency – Priority Producer–Consumer (Task 3)

Implements a priority-based producer–consumer pipeline using Java concurrency utilities.

- `Priority` (`com.unravel.concurrency`)
  - Enum representing CRITICAL / HIGH / MEDIUM / LOW priorities.
- `PriorityLogProcessor` (`com.unravel.concurrency`)
  - Uses a `PriorityBlockingQueue` to store tasks, ordered by priority and FIFO within the same level.
  - Uses an `ExecutorService` with a fixed worker pool to consume tasks.
  - Producers call `submit(Priority, Runnable)`; workers take tasks and execute them.

Properties:

- Higher-priority tasks are processed before lower-priority ones once they are in the queue.
- The implementation uses concurrent collections instead of manual `synchronized` + `wait/notify`.
- A simple JUnit test verifies that critical tasks are processed before later low-priority tasks.

---

## Deadlock Avoidance (Task 4)

The original example used two locks in opposite order, which can deadlock.

This project:

- `DeadlockSimulator` (`com.unravel.concurrency`)
  - Uses two `ReentrantLock` instances.
  - Both `method1()` and `method2()` acquire locks in the **same global order** (lock1 → lock2).
  - This removes the circular wait condition and prevents deadlocks.

A JUnit test runs both methods in parallel and asserts that both threads complete within a timeout, confirming there is no deadlock.

---

## Database Connection Pooling with HikariCP (Task 5)

The DB layer is intentionally simple and uses H2 instead of an external MySQL instance to keep the project self-contained.

### Configuration

In `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL
spring.datasource.username=sa
spring.datasource.password=

spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000

logging.level.com.unravel.challenge=INFO
```

### Components

- `DatabaseManager` (`com.unravel.repository`)
  - Thin wrapper around Spring’s `DataSource` / HikariCP.
  - Provides `getConnection()` / `closeConnection()` with basic error handling.

- `HikariPoolMonitor` (`com.unravel.repository`)
  - `@Component` + `@Scheduled` bean that periodically logs:
    - active connections
    - idle connections
    - total connections
    - threads waiting for a connection
  - Uses `HikariPoolMXBean` to query the Hikari pool.
  - Handles the case where the pool is not fully initialized without failing the app.

This setup shows how to configure and monitor a Hikari pool and provides the information needed to tune pool size based on real usage patterns.

---

## Tests

Run all tests:

```bash
mvn test
```

Key tests:

- `SessionServiceConcurrencyTest`
  - Verifies that concurrent logins for the same user end up with a single stored session and a consistent session ID.

- `SessionDataCacheTest`
  - Verifies that cached session data is stored and removed correctly.

- `PriorityLogProcessorTest`
  - Verifies that critical tasks are processed before later submitted low-priority tasks.

- `DeadlockSimulatorTest`
  - Verifies that both methods complete within a timeout (no deadlock).
