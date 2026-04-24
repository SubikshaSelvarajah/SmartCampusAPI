#  Smart Campus Sensor & Room Management API

**Module:** 5COSC022W – Client-Server Architectures  
**Student:** Subiksha Selvarajah  
**Student ID:** 20240514 


---

##  API Overview

A fully RESTful API built with **JAX-RS (Jersey 2.41)** and an **embedded Grizzly HTTP server** to manage campus rooms and IoT sensors across the university's Smart Campus initiative. All data is stored in-memory using `HashMap` and `ArrayList` — no database is used, as per the coursework specification.

The API follows RESTful principles including:
- Resource-based URL hierarchy
- Correct HTTP status codes
- JSON request and response bodies
- Custom exception handling with no stack trace leakage
- HATEOAS-inspired discovery endpoint
- Sub-resource locator pattern for nested resources
- Request and response logging via JAX-RS filters

---

##  Base URL

```
http://localhost:8080/api/v1
```

---

##  Resource Hierarchy

```
/api/v1
│
├── GET  /                          → Discovery endpoint (API metadata + links)
│
├── /rooms
│   ├── GET    /                    → List all rooms
│   ├── POST   /                    → Create a new room
│   ├── GET    /{roomId}            → Get room by ID
│   └── DELETE /{roomId}            → Delete room (blocked if sensors exist → 409)
│
└── /sensors
    ├── GET    /                    → List all sensors (optional ?type= filter)
    ├── POST   /                    → Register a new sensor (validates roomId → 422)
    ├── GET    /{sensorId}          → Get sensor by ID
    ├── DELETE /{sensorId}          → Delete a sensor
    └── /{sensorId}/readings
        ├── GET  /                  → Get full reading history for sensor
        └── POST /                  → Post new reading (blocked if MAINTENANCE → 403)
```

---

##  Technology Stack

| Component | Technology |
|---|---|
| Language | Java 11 |
| Framework | JAX-RS 2.1 (Jersey 2.41 implementation) |
| HTTP Server | Embedded Grizzly (no Tomcat required) |
| Build Tool | Apache Maven |
| Data Storage | In-memory `HashMap` / `ArrayList` |
| JSON | Jackson via `jersey-media-json-jackson` |

---

##  How to Build & Run

### Prerequisites
- Java 11 or higher
- Apache Maven 3.6 or higher
- NetBeans 24 (recommended) or any IDE with Maven support

---

### Option A — NetBeans IDE (Recommended)

1. Download and unzip the project
2. Open **NetBeans** → `File` → `Open Project` → select the `SmartCampusAPI` folder
3. NetBeans auto-detects it as a Maven project
4. Right-click the project → **Clean and Build** (downloads all dependencies automatically)
5. Right-click `Main.java` → **Run File**
6. You will see this in the Output panel:

```
Smart Campus API started successfully!
Base URL : http://localhost:8080/api/v1/
Press CTRL+C to stop the server.
```

7. Open Postman and hit `http://localhost:8080/api/v1/`

>  **Important:** If you see `Address already in use: bind`, your server is already running from a previous launch. Click the **Stop (■)** button in the Output panel before running again.

---

### Option B — Maven Command Line

```bash
# Navigate to project root
cd SmartCampusAPI

# Run directly — no build step needed
mvn exec:java
```

---

###  Option C — Build a Fat JAR and Run Anywhere

```bash
# Build the fat JAR
mvn clean package

# Run the JAR — no Maven needed after this
java -jar target/SmartCampusAPI.jar
```

---

##  Pre-loaded Demo Data

The API starts with the following sample data for immediate testing without needing to create anything first:

| Type | ID | Name / Type | Status | Location |
|---|---|---|---|---|
| Room | `LIB-301` | Library Quiet Study (cap. 50) | — | — |
| Room | `LAB-101` | Computer Science Lab (cap. 30) | — | — |
| Sensor | `TEMP-001` | Temperature | ACTIVE | LIB-301 |
| Sensor | `CO2-001` | CO2 | ACTIVE | LAB-101 |
| Sensor | `OCC-001` | Occupancy | MAINTENANCE | LIB-301 |

---

##  Error Handling Summary

| Scenario | Exception Class | HTTP Code |
|---|---|---|
| Delete room that still has sensors | `RoomNotEmptyException` | 409 Conflict |
| POST sensor with non-existent roomId | `LinkedResourceNotFoundException` | 422 Unprocessable Entity |
| POST reading to MAINTENANCE sensor | `SensorUnavailableException` | 403 Forbidden |
| Sensor ID not found in readings path | `SensorNotFoundException` | 404 Not Found |
| Any unexpected runtime error | `GlobalExceptionMapper` | 500 Internal Server Error |

---

##  Sample curl Commands

### 1. Discovery Endpoint
```bash
curl -X GET http://localhost:8080/api/v1/
```

### 2. Get All Rooms
```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

### 3. Create a New Room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"CS-201","name":"CS Lecture Hall","capacity":120}'
```

### 4. Create a Sensor (linked to existing room)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"HUM-001","type":"Humidity","status":"ACTIVE","currentValue":55.0,"roomId":"LAB-101"}'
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

### 8. Attempt to Delete a Room with Sensors (triggers 409)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 9. Create Sensor with Invalid roomId (triggers 422)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"BAD-001","type":"CO2","status":"ACTIVE","currentValue":0,"roomId":"FAKE-999"}'
```

### 10. Post Reading to MAINTENANCE Sensor (triggers 403)
```bash
curl -X POST http://localhost:8080/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":5.0}'
```

---

## 📝 Report — Question Answers

### Part 1.1 — JAX-RS Resource Lifecycle & In-Memory Data Management

By default, JAX-RS follows a **request-scoped lifecycle**. The container — in this case the embedded Grizzly server — instantiates a brand new instance of each resource class for each incoming HTTP request. Once the response is sent, that instance is discarded. No state is preserved between calls at the instance level.

This directly impacts how shared data must be managed. Any instance variable declared inside a resource class would be reinitialised on each request, making it impossible to persist data across calls. To solve this, I centralised all shared state inside a dedicated `DataStore` class using **static fields**. Since static members belong to the class itself rather than any individual instance, every request-scoped resource object reads from and writes to the exact same underlying maps regardless of how many instances are created.

This does introduce a concurrency risk — multiple simultaneous requests on different threads could cause race conditions during compound check-then-insert operations. The production solution would be `ConcurrentHashMap` with `synchronized` blocks around multi-step logic, or replacing the in-memory store with a transactional database entirely.

---

### Part 1.2 — HATEOAS and Hypermedia-Driven APIs

HATEOAS — Hypermedia as the Engine of Application State — is the principle that API responses should embed navigational links telling the client what actions and resources are available next, rather than simply returning raw data.

Without HATEOAS, developers rely on static external documentation and hardcode URLs like `/api/v1/rooms` directly into client applications. If the API restructures those URLs in a future version, every client breaks and requires manual updates. Documentation also goes stale and may no longer reflect the actual implementation.

With HATEOAS, my discovery endpoint at `GET /api/v1` returns the actual resource URLs directly in the response body. A well-built client reads those links at runtime rather than hardcoding them, making it resilient to API changes with zero client-side code changes. This also reduces integration errors since the links in the response are guaranteed to be live and valid — something a static document can never guarantee. This is why HATEOAS is considered the hallmark of a Level 3 RESTful API on the Richardson Maturity Model.

---

### Part 2.1 — Returning IDs vs Full Objects in List Responses

Returning **only IDs** keeps the list response lightweight but immediately introduces the **N+1 problem**. To render a list of room names, the client must make one call to `GET /rooms` for the IDs, then N individual `GET /rooms/{id}` calls for the details. For 200 rooms that is 201 HTTP requests, each carrying its own network latency and server processing overhead.

Returning **full objects**, as implemented, solves N+1 by giving the client everything in a single request. The downside at scale is payload size — for thousands of rooms with large nested data, responses can reach several megabytes, increasing bandwidth cost and client parse time significantly.

The industry best practice is a **summary projection with pagination** — the list endpoint returns a lightweight version of each object (id, name, capacity only — omitting large arrays like sensorIds) alongside pagination parameters like `?page=1&size=20`. Full detail is only fetched on demand via `GET /rooms/{id}`. This caps response size while eliminating unnecessary round-trips.

---

### Part 2.2 — Idempotency of DELETE

Yes, DELETE is **idempotent** in my implementation. Idempotency means repeated identical requests produce the same **server state** — it makes no guarantee about identical response codes.

- **First DELETE** on `/rooms/CS-201` — room exists, no sensors assigned, room is removed. Server state: CS-201 does not exist. Response: 200 OK.
- **Second DELETE** on `/rooms/CS-201` — room already gone, returns 404 Not Found. Server state: CS-201 still does not exist.

The server state after both calls is identical. The response code differs (200 vs 404) but this does not violate idempotency — RFC 7231 explicitly defines idempotency as a property of the effect on the server, not a guarantee of a consistent response. This matters practically because network failures can cause clients to retry requests automatically. An idempotent DELETE means a client can safely retry without risk of unintended side effects.

---

### Part 3.1 — @Consumes and Content-Type Mismatch Behaviour

The `@Consumes(MediaType.APPLICATION_JSON)` annotation declares a binding contract — this endpoint will only process requests carrying a `Content-Type: application/json` header.

If a client sends `Content-Type: text/plain` or `Content-Type: application/xml`, JAX-RS enforces this contract automatically at the **container level** before the resource method is ever invoked. The Jersey runtime inspects the incoming `Content-Type` header during request matching, finds no registered method declaring `@Consumes` for that media type, and immediately returns **HTTP 415 Unsupported Media Type**.

This means the developer needs no defensive parsing code inside the method — format enforcement is handled as a cross-cutting concern by the framework. The client also receives a precise, standards-compliant error rather than a cryptic 500, which is a key advantage of annotation-driven JAX-RS over raw servlet code where the Content-Type check would need to be written manually in every handler.

---

### Part 3.2 — Query Parameters vs Path Parameters for Filtering

The distinction is semantic. **Path parameters** identify a specific unique resource — `/sensors/TEMP-001` uses a path param because `TEMP-001` is a resource identity. Using `/sensors/type/CO2` as a path implies `CO2` is also a resource identifier, which it is not — it is a filter criterion applied to a collection.

**Query parameters** are designed precisely for optional, non-identifying modifications — filtering, sorting, and pagination. Using `@QueryParam("type")` means `GET /sensors` still functions perfectly without any parameter, returning all sensors. A path-based approach would require a completely separate route for the unfiltered case.

Query parameters also compose naturally — filtering by both type and status simply becomes `?type=CO2&status=ACTIVE` with no new endpoint needed. Path-based multi-filtering produces unwieldy URLs that are semantically confusing and difficult to extend. Following REST conventions — path segments identify, query strings filter — makes the API immediately intuitive to any developer.

---

### Part 4.1 — Sub-Resource Locator Pattern and Architectural Benefits

The Sub-Resource Locator is a JAX-RS mechanism where a method carries no HTTP verb annotation but instead returns an object instance whose own annotated methods handle further routing. In my implementation, `SensorResource` contains a locator for `/{sensorId}/readings` that validates the sensor exists and returns a `SensorReadingResource` instance. JAX-RS then delegates all HTTP method handling for that path to the returned object.

Without this pattern, every nested endpoint would be defined inside `SensorResource` alongside sensor CRUD logic. As the API grows to include alerts, calibration records, and maintenance logs, this single class balloons into an unmaintainable monolith.

The pattern enforces **Single Responsibility** at the class level — `SensorResource` handles sensor identity and lifecycle, `SensorReadingResource` handles reading history exclusively. Each class can be unit tested in isolation. New nested resources are added by creating a new dedicated class without touching existing code — following the **Open/Closed Principle**.

---

### Part 5.2 — Why 422 Unprocessable Entity Rather Than 404

**404 Not Found** communicates that the URL the client requested does not exist on the server. If `POST /sensors` returns a 404, the natural interpretation is that the `/sensors` endpoint itself is missing.

**422 Unprocessable Entity** communicates something fundamentally different — the endpoint was found, the request arrived successfully, and the JSON body was syntactically valid, but the semantic content cannot be processed. In this case, the `roomId` field references a resource that does not exist. The request structure is correct; the data inside it is not actionable.

Returning 404 here would actively mislead the client about where the problem lies. Returning 422 points debugging effort in exactly the right direction — there is a broken reference inside the request body, not a routing problem. This aligns with RFC 4918's definition of 422, which describes it as a response where the server understands the syntax of the request but cannot process it due to **semantic errors**.

---

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces

Exposing raw Java stack traces falls under **information disclosure** — one of the OWASP Top 10 vulnerability categories — and provides attackers with several categories of exploitable intelligence.

- **Internal structure disclosure:** Class names and line numbers like `com.smartcampus.resource.SensorResource:47` reveal project architecture and allow attackers to reason about surrounding logic
- **Library/version fingerprinting:** Third-party library names and exact versions enable attackers to query the National Vulnerability Database for known CVEs affecting those specific versions
- **Error-based enumeration:** Repeated intentional error triggering allows an attacker to map internal system behaviour by observing which inputs produce which exceptions
- **Logic flow exposure:** Execution paths visible in traces help attackers identify exploitable branches without source code access

My `GlobalExceptionMapper<Throwable>` eliminates all of these risks by intercepting every unhandled exception before the response is written, returning only a generic 500 message to the client while logging full detail server-side exclusively.

---

### Part 5.5 — Why Filters Are Better Than Manual Logging

Placing `Logger.info()` calls inside individual resource methods introduces duplication and inconsistency. With multiple endpoints across several resource classes, each developer writes log statements slightly differently — varying format, detail level, and completeness. Adding a new endpoint means remembering to add logging; removing one means remembering to clean it up. This violates the DRY principle fundamentally.

A JAX-RS filter registers once and executes automatically for each request and response without exception. My `LoggingFilter` implements both `ContainerRequestFilter` and `ContainerResponseFilter` in a single class — providing a capability per-method logging cannot achieve: **correlating a request with its response**. The URI and method are only known at request time; the status code is only known after the resource method returns. A filter has access to both contexts simultaneously.

Additionally, a consistent log format is critical for log aggregation tools like Splunk or ELK Stack which parse log lines by pattern — inconsistent manual logging produces unstructured output that cannot be queried or alerted on reliably.


