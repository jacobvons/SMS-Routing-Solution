# SMS Routing Service

A Spring Boot application that handles SMS message routing with opt-out management and carrier selection based on phone number prefixes.

## Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Setup](#setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
  - [1. Send Message](#1-send-message)
  - [2. Get Message Status](#2-get-message-status)
  - [3. Opt-out Phone Number](#3-opt-out-phone-number)
- [Routing Rules](#routing-rules)
- [Message Status Flow](#message-status-flow)
- [Opt-out Behavior](#opt-out-behavior)
- [Error Handling](#error-handling)
- [Testing](#testing)
  - [Test Coverage](#test-coverage)
- [Assumptions](#assumptions)
- [Project Structure](#project-structure)
- [Design Decisions](#design-decisions)
  - [MessageFormat Enum](#messageformat-enum)
  - [OptOutService - In-Memory Storage](#optoutservice---in-memory-storage)
  - [Content Encoding and Internationalization](#content-encoding-and-internationalization)
  - [Monolithic Architecture](#monolithic-architecture)
  - [Synchronous Processing](#synchronous-processing)
  - [Single-Tenant Architecture](#single-tenant-architecture)
  - [Single-Instance Concurrency](#single-instance-concurrency)
  - [No Authentication or Authorization](#no-authentication-or-authorization)
- [Technologies Used](#technologies-used)
- [License](#license)

## Features

- **Send Message API** - `POST /messages` - Send SMS messages with automatic carrier routing
- **Get Message Status** - `GET /messages/{id}` - Retrieve message status and details
- **Opt-out Management** - `POST /optout/{phoneNumber}` - Add phone numbers to opt-out list
- **Carrier Routing** - Automatic routing based on phone number country code
- **Message Status Tracking** - Track messages through PENDING → SENT → DELIVERED/BLOCKED states

## Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use the included Maven wrapper `./mvnw`)

## Setup

1. Clone the repository
2. Navigate to the `smsRouting` directory
3. Build the project:
   ```bash
   ./mvnw clean install
   ```

## Running the Application

Run the application using Maven:
```bash
./mvnw spring-boot:run
```

Or run the JAR file:
```bash
./mvnw package
java -jar target/smsRouting-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080` by default.

## API Documentation

### 1. Send Message

**Endpoint:** `POST /messages`

**Request Body:**
```json
{
  "destination_number": "+61491570156",
  "content": "Hello world",
  "format": "SMS"
}
```

**Note:** The `format` field accepts one of the following enum values: `SMS`, `MMS`, `RCS` (Sinch-supported formats). See the Design Decisions section for more details.

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SENT",
  "carrier": "TELSTRA"
}
```

**Example using curl:**
```bash
curl -X POST http://localhost:8080/messages \
  -H "Content-Type: application/json; charset=UTF-8" \
  -d '{
    "destination_number": "+61491570156",
    "content": "Hello world",
    "format": "SMS"
  }'
```

**Example with Unicode content (Chinese, Arabic, emojis):**
```bash
curl -X POST http://localhost:8080/messages \
  -H "Content-Type: application/json; charset=UTF-8" \
  -d '{
    "destination_number": "+61491570156",
    "content": "你好世界 🌍 مرحبا",
    "format": "SMS"
  }'
```

### 2. Get Message Status

**Endpoint:** `GET /messages/{id}`

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SENT",
  "carrier": "TELSTRA"
}
```

**Example using curl:**
```bash
curl http://localhost:8080/messages/550e8400-e29b-41d4-a716-446655440000
```

**Error Response (404 Not Found):**
```json
{
  "error": "Message Not Found",
  "message": "No message found with ID: 550e8400-e29b-41d4-a716-446655440000"
}
```

**Error Response (400 Bad Request) - Invalid UUID Format:**
```json
{
  "error": "Invalid Request",
  "message": "Invalid message ID format. Expected UUID format, but received: invalid-id"
}
```

### 3. Opt-out Phone Number

**Endpoint:** `POST /optout/{phoneNumber}`

**Response (201 Created):**
```json
{
  "message": "Phone number +61491570156 has been opted out",
  "phoneNumber": "+61491570156"
}
```

**Example using curl:**
```bash
curl -X POST http://localhost:8080/optout/+61491570156
```

## Routing Rules

The service routes messages to carriers based on phone number country codes:

- **AU (+61)**: Routes to "TELSTRA" or "OPTUS" (alternates between the two)
- **NZ (+64)**: Routes to "SPARK"
- **Other**: Routes to "GLOBAL"

## Message Status Flow

Messages progress through the following statuses:

1. **PENDING** - Initial status when message is created (immediately transitions to SENT or BLOCKED)
2. **SENT** - Message has been routed to a carrier
3. **DELIVERED** - Message delivery confirmed (not implemented in current version)
4. **BLOCKED** - Message blocked due to opt-out

## Opt-out Behavior

- When a phone number is opted out, all subsequent messages to that number will be blocked
- Blocked messages have status `BLOCKED` and no carrier assigned
- Opt-out status persists for the lifetime of the application (in-memory storage)

## Error Handling

The API returns appropriate HTTP status codes:

- **200 OK** - Successful GET request
- **201 Created** - Successful POST request
- **400 Bad Request** - Validation errors (e.g., invalid phone number format, invalid UUID format)
- **404 Not Found** - Message ID not found
- **500 Internal Server Error** - Unexpected server errors

**Example Error Responses:**

**Validation Error (400 Bad Request) - Request Body Validation:**
```json
{
  "error": "Validation Failed",
  "errors": {
    "destination_number": "Invalid phone number format"
  }
}
```

**Invalid Phone Number (400 Bad Request):**
```json
{
  "error": "Invalid Phone Number",
  "message": "Invalid phone number format. Expected E.164 format: +[country code][number] (e.g., +61491570156)"
}
```

**Invalid UUID Format (400 Bad Request):**
```json
{
  "error": "Invalid Request",
  "message": "Invalid message ID format. Expected UUID format, but received: invalid-id"
}
```

**Message Not Found (404 Not Found):**
```json
{
  "error": "Message Not Found",
  "message": "No message found with ID: 550e8400-e29b-41d4-a716-446655440000"
}
```

## Testing

Run all tests:
```bash
./mvnw test
```

### Test Coverage

The test suite covers:
- Carrier routing logic (AU, NZ, Other)
- Opt-out functionality
- Message creation and retrieval
- API endpoint validation
- Error handling

## Assumptions

1. **Phone Number Format**: 
   - Phone numbers must be in E.164 format (e.g., `+61491570156`)
   - Validation uses regex pattern: `^\+[1-9]\d{1,14}$`
   - No specific validation for AU/NZ number length beyond E.164 standard

2. **Carrier Alternation**:
   - AU numbers alternate between Telstra and Optus using a round-robin approach
   - First AU number → Telstra, second → Optus, third → Telstra, etc.

3. **In-Memory Storage**:
   - Messages and opt-out lists are stored in memory
   - Data is lost when the application restarts
   - Suitable for demonstration/testing purposes
   - **Future Improvement Required**: See "Future Improvements" section below

4. **Status Transitions**:
   - Messages immediately transition from PENDING to SENT (or BLOCKED) upon creation
   - DELIVERED status is not automatically set (would require async processing or external callback)

5. **Thread Safety**:
   - Uses `ConcurrentHashMap` for thread-safe in-memory storage
   - Suitable for concurrent requests

6. **Message Format**:
   - The `format` field uses a `MessageFormat` enum instead of a free-form string
   - Supported formats: `SMS`, `MMS`, `RCS` (Sinch-supported formats only)
   - This provides type safety, compile-time validation, and prevents invalid format values
   - The API accepts format values as strings (e.g., `"SMS"`), which are automatically deserialized to the enum

7. **Content Encoding**:
   - The `content` field uses Java `String` type, which internally uses UTF-16 and can represent all Unicode characters
   - The REST API accepts content as UTF-8 encoded JSON (standard for HTTP/JSON)
   - Spring Boot is configured to use UTF-8 for all HTTP requests and responses
   - The service stores content as-is and does not perform encoding conversion
   - Actual SMS encoding (GSM-7 vs UCS-2) is handled by the carrier when the message is sent
   - **Note**: SMS encoding affects message segmentation:
     - GSM-7: 160 characters per SMS (basic Latin characters)
     - UCS-2: 70 characters per SMS (full Unicode including Chinese, Arabic, emojis, etc.)
   - Content length validation is not enforced at the routing layer (carriers handle segmentation)

## Project Structure

```
src/main/java/com/jacob/smsRouting/
├── SmsRoutingApplication.java
├── controller/
│   ├── MessageController.java
│   └── OptOutController.java
├── service/
│   ├── MessageService.java
│   ├── OptOutService.java
│   └── RoutingService.java
├── model/
│   ├── Message.java
│   ├── MessageRequest.java
│   ├── MessageResponse.java
│   ├── MessageStatus.java (enum)
│   ├── MessageFormat.java (enum)
│   └── Carrier.java (enum)
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── MessageNotFoundException.java
│   └── InvalidPhoneNumberException.java
└── util/
    └── PhoneNumberValidator.java
```

## Design Decisions

### MessageFormat Enum

**Decision:** The `format` field in `MessageRequest` and `Message` uses a `MessageFormat` enum instead of a free-form string.

**Rationale:**
- **Type Safety**: Compile-time checking prevents invalid format values
- **API Clarity**: Self-documenting API that clearly shows supported formats
- **Validation**: Automatic validation at the API boundary (invalid enum values result in 400 Bad Request)
- **Maintainability**: Easy to add new formats by extending the enum
- **Consistency**: Ensures all parts of the system use the same format values

**Supported Formats (Sinch Platform):**
- `SMS` - Short Message Service (text messages, 160 characters for GSM-7, 70 for UCS-2)
- `MMS` - Multimedia Messaging Service (text + media attachments)
- `RCS` - Rich Communication Services (enhanced messaging with rich features)

**Implementation Note:** Spring Boot automatically deserializes JSON string values (e.g., `"SMS"`) to the corresponding enum value, so the API remains JSON-friendly while providing type safety internally.

### OptOutService - In-Memory Storage

**Decision:** The `OptOutService` currently uses in-memory `ConcurrentHashMap` for storing opted-out phone numbers.

**Note:** See `FUTURE_IMPROVEMENTS.md` for detailed analysis of limitations and planned improvements including:
- External data store migration
- Concurrency, scalability, and throughput considerations
- Production-ready enhancements

### Content Encoding and Internationalization

**Decision:** The `content` field uses Java `String` type without explicit encoding conversion.

**Rationale:**
- **Java String**: Internally uses UTF-16, which can represent all Unicode characters (including Chinese, Arabic, emojis, etc.)
- **JSON/HTTP Standard**: REST API uses UTF-8 encoding (configured in `application.properties`), which is the standard for JSON
- **Separation of Concerns**: This routing service is responsible for routing, not encoding conversion
- **Carrier Responsibility**: Actual SMS encoding (GSM-7 vs UCS-2) is handled by carriers when messages are sent
- **Simplicity**: No need for encoding detection or conversion at the routing layer

**SMS Encoding Considerations:**
- **GSM-7**: Used for basic Latin characters (A-Z, 0-9, some special chars)
  - 160 characters per SMS segment
  - Lower cost per message
- **UCS-2/UTF-16**: Used for full Unicode support (Chinese, Arabic, emojis, etc.)
  - 70 characters per SMS segment
  - Higher cost per message
  - Automatically used when content contains non-GSM-7 characters

**Current Implementation:**
- Content is stored as-is in UTF-8 (from JSON) / UTF-16 (in Java)
- No encoding detection or conversion performed
- No content length validation (carriers handle segmentation)
- Suitable for a routing service that delegates encoding to carriers

**Future Enhancements (if needed):**
- Add optional `encoding` field to track detected encoding
- Add content length validation based on encoding
- Add encoding detection utility for cost estimation

### Monolithic Architecture

**Decision:** The application is built as a monolithic Spring Boot application with all services (Message, Opt-Out, Routing) in a single deployment unit.

**Rationale:**
- **Simplicity**: Single codebase and deployment simplifies development, testing, and operations
- **Performance**: Direct method calls between services eliminate network latency
- **Consistency**: Shared in-memory state ensures immediate consistency across services
- **Development Speed**: No need for service discovery, API gateways, or inter-service communication setup
- **Suitable for Current Scale**: For a take-home assessment and initial development, monolithic architecture is appropriate

**Current Architecture:**
- All services (`MessageService`, `OptOutService`, `RoutingService`) run in the same JVM
- Direct dependency injection between services
- Shared in-memory storage (`ConcurrentHashMap`)
- Single deployment artifact (JAR file)

**Trade-offs:**
- **Pros**: Simple deployment, fast inter-service communication, easier debugging, single transaction boundaries
- **Cons**: Cannot scale services independently, tight coupling, shared failure domain, limited technology diversity

**When to Consider Microservices:**
- Need for independent scaling of different services
- Multiple teams working on different services
- Different performance or availability requirements per service
- Need for technology diversity (e.g., different databases per service)
- Large-scale production deployment with high traffic

**Note:** See `FUTURE_IMPROVEMENTS.md` for discussion on microservices architecture and migration strategies.

### Synchronous Processing

**Decision:** All message processing is synchronous - message creation, opt-out checking, and routing happen in the same request thread.

**Rationale:**
- **Simplicity**: No need for async frameworks, message queues, or event handling
- **Immediate Response**: Client receives message status immediately after creation
- **Easier Debugging**: Synchronous flow is easier to trace and debug
- **Suitable for Current Scale**: For a take-home assessment, synchronous processing is sufficient

**Current Implementation:**
- Message creation, opt-out check, and routing all execute synchronously
- HTTP request thread blocks until message is created and stored
- No background processing or async tasks
- No message queue or event-driven architecture

**Limitations:**
- **Blocking Operations**: Long-running operations block the request thread
- **No Background Processing**: Cannot offload heavy operations (e.g., status updates, webhooks)
- **Scalability**: Limited by request thread pool size
- **No Retry Mechanism**: Failed operations cannot be retried asynchronously
- **No Event Notifications**: Cannot notify external systems of status changes

**Future Enhancements:**
- Implement `@Async` for non-blocking operations
- Add message queue (RabbitMQ/Kafka) for async processing
- Event-driven architecture for status updates
- Webhook notifications for delivery status changes
- Retry mechanisms with exponential backoff

### Single-Tenant Architecture

**Decision:** The application is designed for single-tenant use - all data is shared without tenant isolation.

**Rationale:**
- **Simplicity**: No need for tenant identification, data isolation, or multi-tenant security
- **Suitable for Assessment**: Take-home exercise doesn't require multi-tenancy complexity
- **Faster Development**: No tenant context management or data partitioning needed

**Current Implementation:**
- All messages and opt-outs are stored in shared in-memory maps
- No tenant identification in requests or data models
- No data isolation or access control per tenant
- Single shared namespace for all data

**Limitations:**
- **No Tenant Isolation**: All clients share the same data space
- **Security Risk**: One client could access another client's data
- **Scalability**: Cannot support multiple organizations/tenants
- **Compliance**: Cannot meet multi-tenant data isolation requirements
- **Billing**: Cannot track usage or billing per tenant

**Future Enhancements:**
- Add tenant identification (API key, header, subdomain)
- Implement tenant context management
- Data isolation per tenant (separate tables, schemas, or databases)
- Tenant-specific configuration and routing rules
- Per-tenant rate limiting and quotas

### Single-Instance Concurrency

**Decision:** Concurrency is handled using `ConcurrentHashMap` for single JVM instance - no distributed locking.

**Rationale:**
- **Simplicity**: `ConcurrentHashMap` provides thread-safety for single instance
- **Performance**: In-memory operations are fast without network overhead
- **Suitable for Assessment**: Take-home exercise doesn't require distributed systems

**Current Implementation:**
- `ConcurrentHashMap` for thread-safe in-memory storage
- `AtomicBoolean` for simple state management (carrier alternation)
- No distributed locking mechanism
- No coordination across multiple application instances

**Limitations:**
- **Single Instance Only**: Cannot run multiple instances with shared state
- **No Distributed Coordination**: Concurrent updates across instances are not coordinated
- **Race Conditions**: Multiple instances could create duplicate messages or inconsistent opt-out state
- **Load Balancing Issues**: Cannot use load balancers with multiple instances
- **Data Consistency**: Each instance maintains separate state

**Future Enhancements:**
- Redis distributed locks for cross-instance coordination
- Idempotency keys to prevent duplicate processing
- Distributed state management (Redis, database)
- Leader election for singleton tasks
- Optimistic locking with version fields

### No Authentication or Authorization

**Decision:** The API has no authentication or authorization mechanisms - all endpoints are publicly accessible.

**Rationale:**
- **Simplicity**: No need for security configuration, token management, or user management
- **Faster Development**: Focus on core functionality without security overhead
- **Suitable for Assessment**: Take-home exercise doesn't require production-grade security

**Current Implementation:**
- All endpoints are publicly accessible without authentication
- No API keys, tokens, or credentials required
- No user roles or permissions
- No rate limiting or access control
- No audit logging of who performed actions

**Limitations:**
- **Security Risk**: Anyone can access all endpoints
- **No Access Control**: Cannot restrict who can send messages or manage opt-outs
- **No Audit Trail**: Cannot track who performed which operations
- **Abuse Potential**: No protection against abuse, DoS attacks, or unauthorized access
- **Compliance**: Cannot meet security compliance requirements (SOC2, ISO27001, etc.)

**Future Enhancements:**
- API key authentication
- OAuth 2.0 / JWT token-based authentication
- Role-based access control (RBAC)
- Per-API-key rate limiting
- Audit logging for all operations
- IP whitelisting/blacklisting
- Request signing for additional security

## Technologies Used

- Spring Boot 3.3.5
- Spring Web (REST API)
- Spring Validation
- JUnit 5 (Testing)
- Maven (Build Tool)

## License

This project is part of a coding assessment.
