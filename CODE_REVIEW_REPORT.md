# Code Review Report - Netflix Atlas

**Date:** June 21, 2026
**Reviewer:** Jules (AI Assistant)
**Repository:** Netflix Atlas

---

## 1. Code Structure & Architecture

### Module Hierarchy
The repository is organized into several functional modules:
- **`atlas-core`**: Core data models (Query, TimeSeries), in-memory database, and stack-based language (`stacklang`).
- **`atlas-webapi`**: Main HTTP interface, including Publish, Graph, and Tags APIs.
- **`atlas-pekko`**: Utilities for integrating with Pekko HTTP, including custom directives and error handling.
- **`atlas-eval`**: Evaluation engine for complex expressions and streaming data.
- **`atlas-standalone`**: Main entry point for running Atlas as a standalone service.
- **`atlas-postgres`**: Optional storage backend using PostgreSQL.

### Entry Points & Public APIs
- **Entry Point**: `com.netflix.atlas.standalone.Main` (in `atlas-standalone`)
- **Public APIs** (defined in `atlas-webapi`):
    - `POST /api/v1/publish`: Ingest datapoints.
    - `GET /api/v1/graph`: Render graphs based on expressions.
    - `GET /api/v1/tags`: Query tag keys and values.
    - `GET /api/v1/expr`: Debug and normalize Atlas expressions.

### Data Flow
1. **Publish Flow**:
   - `PublishApi` (HTTP Route) receives JSON/Smile payload.
   - `PublishPayloads` decodes and performs initial validation.
   - `LocalPublishActor` receives `PublishRequest`.
   - `DatapointProcessor` updates `NormalizationCache`.
   - `NormalizationCache` feeds processed data into `MemoryDatabase`.

2. **Graph Flow**:
   - `GraphApi` receives request and spawns a `GraphRequestActor`.
   - `GraphRequestActor` sends a `DataRequest` to `LocalDatabaseActor`.
   - `LocalDatabaseActor` executes the query against `MemoryDatabase`.
   - `GraphRequestActor` renders the result using `Grapher` and returns an image (PNG/JSON).

---

## 2. Input Validation Review

### Findings
- **Robust Validation in `PublishApi`**: The publish endpoint uses a sophisticated rule-based system (`com.netflix.atlas.core.validation`). Rules include `KeyLengthRule`, `MaxUserTagsRule`, and `ValidCharactersRule`.
  - *Location*: `atlas-webapi/src/main/scala/com/netflix/atlas/webapi/PublishApi.scala:72`
- **Minimal Validation in `TagsApi`**: Query parameters like `q` (query) and `offset` are passed directly to the interpreter or database without pre-validation.
  - *Location*: `atlas-webapi/src/main/scala/com/netflix/atlas/webapi/TagsApi.scala:83`
- **Missing Range Checks**: The `limit` parameter in `TagsApi` is capped by `ApiSettings.maxTagLimit` but does not prevent negative values or zero in a clean way before hitting the logic.

### Recommendations
- Implement similar validation rules for `TagsApi` and `ExprApi` to prevent resource exhaustion from overly complex queries.

---

## 3. Error Handling Review

### Findings
- **Centralized Handling**: `RequestHandler` uses Pekko's `ExceptionHandler` and `RejectionHandler` to provide consistent error responses via `DiagnosticMessage`.
  - *Location*: `atlas-pekko/src/main/scala/com/netflix/atlas/pekko/RequestHandler.scala:193`
- **Information Leakage**: `DiagnosticMessage.error(t: Throwable)` includes the exception message. For certain internal exceptions (e.g., database connection errors), this might leak internal paths or configuration details.
  - *Code*: `def error(t: Throwable): DiagnosticMessage = { error(s"${t.getClass.getSimpleName}: ${t.getMessage}") }`
  - *Location*: `atlas-pekko/src/main/scala/com/netflix/atlas/pekko/DiagnosticMessage.scala:44`
- **Bare Catches**: Some actors use a general `catch { case t: Throwable => ... }` which is appropriate for top-level actor safety but could swallow specific fatal errors if not logged correctly.

---

## 4. Test Coverage Analysis

### Current Status
- Existing test suite is extensive in `atlas-core` and `atlas-webapi`.
- Identified critical untested functions in `LocalPublishActor` and `TagsApi` request handling.

### New Tests Implemented
I have added 15 new test cases to cover previously untested logic:
1. `LocalPublishActorSuite.scala`: Tests `DatapointProcessor` and its handling of different `ds-type` values.
2. `TagsApiRequestSuite.scala`: Tests conversion of HTTP parameters to database requests.
3. `LocalDatabaseActorSuite.scala`: Tests actor message handling and error propagation.
4. `PublishPayloadsExtraSuite.scala`: Covered `decodeList`, `encodeList`, and `decodeCompactBatch`.

---

## 5. Dependency & Configuration Review

### Dependencies
- **Pekko**: `1.6.0`
- **Jackson**: `3.1.4`
- **Spring**: `7.0.7`
- **Scala**: `2.13.18`

### Configuration Issues
- **Insecure CORS Default**: `atlas.pekko.cors-host-patterns = ["*"]` is enabled by default in `atlas-pekko`. This allows any website to make requests to the Atlas instance.
  - *Location*: `atlas-pekko/src/main/resources/reference.conf:34`
- **Verbose Errors**: `pekko.http.server.verbose-error-messages = on` is enabled, which may provide more information than necessary to external users.
  - *Location*: `atlas-pekko/src/main/resources/reference.conf:184`

---

## 6. Access Control Review

### Findings
- **CRITICAL**: There is **NO authentication or authorization** implemented for the public APIs.
- **State-Changing Functions**: The `/api/v1/publish` endpoint, which modifies the internal state of the database, is completely open.
- **Data Access**: All tag data and time-series data can be queried by anyone with network access to the service.

### Recommendations
- Integrate an authentication layer (e.g., Mutual TLS or Header-based Auth) especially for the `publish` and `tags` endpoints.

---

## 7. External Call Review

### Findings
- **`PekkoHttpClient`**: A well-structured wrapper for external calls with built-in:
  - Backoff and Retries (via `RetryFlow`).
  - Instrumentation (Metrics and Access Logging).
  - *Location*: `atlas-pekko/src/main/scala/com/netflix/atlas/pekko/PekkoHttpClient.scala`
- **Postgres Calls**: Uses `HikariCP` for connection pooling, which is a best practice.
  - *Location*: `atlas-postgres/src/main/scala/com/netflix/atlas/postgres/PostgresService.scala`

---

## Summary of Critical Findings
1. **Missing Access Control**: The entire API is open to unauthorized access and modification.
2. **Insecure CORS Policy**: Defaulting to `*` allows cross-origin attacks if the service is exposed to a browser environment.
3. **Information Leakage**: Exception messages are returned to the user, potentially revealing internal system details.
