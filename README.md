# Smart Campus Sensor & Room Management API

**Module:** 5COSC022W – Client-Server Architectures  
**Student:** [Your Name]  
**Student ID:** [Your Student ID]  

---

## API Overview

A RESTful API built with **JAX-RS (Jersey)** to manage campus rooms and IoT sensors. All data is stored in-memory using `HashMap` and `ArrayList` — no database is used.

### Base URL
```
http://localhost:8080/api/v1
```

### Resource Hierarchy
```
/api/v1
├── /rooms
│   ├── GET    /              → List all rooms
│   ├── POST   /              → Create a room
│   ├── GET    /{roomId}      → Get room by ID
│   └── DELETE /{roomId}      → Delete room (blocked if sensors exist)
└── /sensors
    ├── GET    /              → List all sensors (optional ?type= filter)
    ├── POST   /              → Register a new sensor
    ├── GET    /{sensorId}    → Get sensor by ID
    └── /{sensorId}/readings
        ├── GET  /            → Get reading history
        └── POST /            → Post a new reading
```

---

## How to Build & Run

### Prerequisites
- Java 11+
- Maven 3.6+
- Apache Tomcat 9 (for NetBeans deployment)

### Option A: NetBeans IDE (Recommended for Coursework)

1. Open **NetBeans** → `File` → `Open Project` → select the `SmartCampusAPI` folder
2. NetBeans will auto-detect the Maven project
3. Right-click the project → `Clean and Build`
4. Make sure you have **Tomcat 9** configured:
   - Go to `Tools` → `Servers` → `Add Server` → `Apache Tomcat or TomEE`
   - Point it to your Tomcat installation directory
5. Right-click the project → `Run` (deploys to Tomcat automatically)
6. API is live at: `http://localhost:8080/api/v1`

### Option B: Maven Command Line

```bash
# Clone/navigate to project root
cd SmartCampusAPI

# Build the WAR file
mvn clean package

# Deploy the WAR to Tomcat manually:
# Copy target/SmartCampusAPI.war → <TOMCAT_HOME>/webapps/
# Then start Tomcat: <TOMCAT_HOME>/bin/startup.sh  (or startup.bat on Windows)
```

### Option C: Embedded Tomcat via Maven plugin

```bash
mvn tomcat7:run
```

---

## Sample curl Commands

### 1. Discovery Endpoint
```bash
curl -X GET http://localhost:8080/api/v1
```

### 2. Create a Room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"CS-201","name":"CS Lecture Hall","capacity":120}'
```

### 3. Get All Rooms
```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

### 4. Create a Sensor (linked to existing room)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-099","type":"Temperature","status":"ACTIVE","currentValue":20.0,"roomId":"CS-201"}'
```

### 5. Filter Sensors by Type
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"
```

### 6. Post a Sensor Reading
```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.7}'
```

### 7. Get Reading History
```bash
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

### 8. Attempt to delete a room with sensors (triggers 409)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 9. Create sensor with invalid roomId (triggers 422)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"BAD-001","type":"CO2","status":"ACTIVE","currentValue":0,"roomId":"FAKE-999"}'
```

### 10. Post reading to MAINTENANCE sensor (triggers 403)
```bash
curl -X POST http://localhost:8080/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":5.0}'
```

---

## Report — Question Answers

### Part 1.1 — JAX-RS Resource Lifecycle & In-Memory Data

By default, JAX-RS creates a **new instance** of each resource class for **every incoming HTTP request** (request-scoped). This means instance-level fields are not shared between requests. 

To maintain shared state (our in-memory rooms and sensors), we use **static fields** inside a `DataStore` class. All resource instances access the same static `HashMap` references, so data persists across requests. In a concurrent environment, multiple threads could read/write the maps simultaneously, causing race conditions (e.g., two threads adding the same sensor). In production, this is solved with `ConcurrentHashMap` or `synchronized` blocks. For this coursework, atomic put/get operations on `LinkedHashMap` are sufficient given low concurrency.

---

### Part 1.2 — HATEOAS

HATEOAS (Hypermedia as the Engine of Application State) means the API response includes **links** that tell the client where to go next — similar to how a website has clickable links rather than expecting you to guess URLs.

**Benefits over static documentation:**
- Clients are self-guided and don't need to hard-code URLs
- The API can change link structures without breaking clients that follow links dynamically
- Reduces coupling between client and server
- New resources are discoverable at runtime

---

### Part 2.1 — IDs vs Full Objects in List Responses

Returning **full objects** (as implemented) means the client gets all data in one request, reducing round-trips. However, for thousands of rooms this increases response size significantly (bandwidth cost).

Returning **only IDs** keeps the list response tiny, but forces the client to make N additional GET requests to fetch details — known as the N+1 problem. The best practice for large APIs is **pagination with full objects** or a summary object (id + name only), balancing payload size and usability.

---

### Part 2.2 — Idempotency of DELETE

Yes, DELETE is **idempotent** in this implementation. Idempotency means repeated identical calls produce the same server state.

- **First call:** Room exists → deleted → server state: room gone → returns 200 OK
- **Second call:** Room does not exist → returns 404 Not Found → server state: room still gone

The server state after both calls is identical (room does not exist). The HTTP response code differs (200 vs 404) but this does not violate idempotency, which is about **state**, not response code. This matches the HTTP specification (RFC 7231).

---

### Part 3.1 — @Consumes and Content-Type Mismatch

The `@Consumes(MediaType.APPLICATION_JSON)` annotation tells JAX-RS that this endpoint **only accepts** JSON-formatted request bodies.

If a client sends `Content-Type: text/plain` or `Content-Type: application/xml`, JAX-RS automatically returns **HTTP 415 Unsupported Media Type** before the method is even invoked. The framework inspects the `Content-Type` header, finds no matching `@Consumes` declaration, and rejects the request at the container level. This protects the resource method from receiving malformed or unexpected data formats.

---

### Part 3.2 — Query Parameters vs Path Parameters for Filtering

`@QueryParam` (`/sensors?type=CO2`) is preferred over a path segment (`/sensors/type/CO2`) for filtering because:

- **Semantics:** Path parameters identify a **specific resource**. Query parameters **modify/filter** a collection. A sensor type is a filter criterion, not a resource identifier.
- **Optionality:** Query params are naturally optional. Without `?type=`, `/sensors` still returns all sensors. A path-based filter requires a separate endpoint for the unfiltered case.
- **Multiple filters:** Query params compose easily: `?type=CO2&status=ACTIVE`. Path-based filtering becomes unwieldy with multiple criteria.
- **REST conventions:** REST best practice uses path params for resource identity and query params for search/filter/pagination.

---

### Part 4.1 — Sub-Resource Locator Pattern

The sub-resource locator delegates path handling to a separate class (`SensorReadingResource`) rather than defining all nested routes in one controller.

**Benefits:**
- **Single Responsibility:** `SensorResource` handles sensors; `SensorReadingResource` handles readings. Each class has one job.
- **Reduced complexity:** One massive controller with all nested paths becomes difficult to read and maintain as the API grows.
- **Independent testing:** Each resource class can be unit-tested in isolation.
- **Reusability:** The sub-resource class could theoretically be reused in other locators.
- **Scalability:** Adding new nested resources (e.g., `/readings/{id}/metadata`) only requires changes to the sub-resource class.

---

### Part 5.2 — Why 422 Instead of 404 for Missing roomId Reference

- **404 Not Found** means the **URL** the client requested does not exist on the server.
- **422 Unprocessable Entity** means the URL is valid, the JSON is syntactically correct, but the **semantic content** of the payload is invalid — specifically, a reference inside the payload (`roomId`) points to a non-existent resource.

Using 404 would mislead the client into thinking the `/sensors` endpoint doesn't exist. 422 accurately communicates: "your request arrived fine, but I cannot process it because a referenced entity is missing." This helps client developers debug the actual problem faster.

---

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces

Exposing Java stack traces to API consumers is a serious security risk:

1. **Internal structure disclosure:** Class names and package paths reveal the project's architecture (e.g., `com.smartcampus.resource.SensorResource:47`)
2. **Library/version fingerprinting:** Stack traces include third-party library names and versions, allowing attackers to look up known CVEs for those exact versions
3. **Logic flow exposure:** Attackers can trace execution paths to understand business logic and find exploitable branches
4. **Error-based enumeration:** Repeated intentional errors with varying inputs can map internal system behaviour
5. **Database/query leakage:** In DB-backed systems, stack traces may include SQL fragments or ORM internals

The `GlobalExceptionMapper` prevents all of this by catching every unhandled `Throwable` and returning a generic 500 message, while logging the full detail server-side only.

---

### Part 5.5 — Why Filters Are Better Than Manual Logging

Using JAX-RS filters for cross-cutting concerns like logging is superior to inserting `Logger.info()` in every resource method because:

- **DRY Principle:** One filter covers all endpoints automatically — no repeated code
- **Separation of Concerns:** Resource methods focus on business logic; filters handle infrastructure concerns
- **Consistency:** Every request/response is logged identically, with no risk of a developer forgetting to add logging to a new endpoint
- **Easy toggling:** Logging can be disabled by removing the filter registration in one place
- **Non-invasive:** Adding/removing the filter doesn't require touching any resource class

---

## Pre-loaded Demo Data

The API starts with sample data for immediate testing:

| Type | ID | Details |
|------|----|---------|
| Room | LIB-301 | Library Quiet Study, capacity 50 |
| Room | LAB-101 | Computer Science Lab, capacity 30 |
| Sensor | TEMP-001 | Temperature, ACTIVE, in LIB-301 |
| Sensor | CO2-001 | CO2, ACTIVE, in LAB-101 |
| Sensor | OCC-001 | Occupancy, MAINTENANCE, in LIB-301 |

---

## Technology Stack

- **Language:** Java 11
- **Framework:** JAX-RS 2.1 (Jersey 2.41 implementation)
- **Server:** Apache Tomcat 9
- **Build Tool:** Maven
- **Data Storage:** In-memory `HashMap` / `ArrayList` (no database)
- **JSON:** Jackson via jersey-media-json-jackson
