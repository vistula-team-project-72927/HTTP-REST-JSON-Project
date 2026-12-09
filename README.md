# HTTP, REST and JSON — Cross-Application Integration Demo (Java)

## Presentation topic
**HTTP, REST and JSON**

## Authors
- Tanatswa Mukombe 74330
- Nenyasha Brendon Chipango 72927
## Individual contributions
- Tanatswa: Slides 1 to 11
- Brendon: Slides 12 to 21

## Contents
- `pom.xml` — root multi-module Maven project file
- `presentation/TIMING_GUIDE.md` — presentation pacing guide
- `supplier-service/` — independent supplier API (Spring Boot + SQLite, port 5001)
- `marketplace-service/` — marketplace API that consumes the supplier API (Spring Boot + `java.net.http.HttpClient` + SQLite, port 5000)
- `tests/manual_test_plan.md` — test cases (T01–T12) and expected outcomes
- `docs/architecture.md` — supporting architecture diagram and overview

## Recording and presentation links
- YouTube recording: [Add unlisted YouTube URL]
- PowerPoint presentation: [Add accessible PowerPoint URL]
- GitHub repository: [Add repository URL]

## Architecture
The supplier service exposes product resources over HTTP using REST-style endpoints. The marketplace service consumes those endpoints using Java's `HttpClient` and exposes a catalog and order API of its own. JSON is used for request and response bodies.

- Supplier service: `http://127.0.0.1:5001`
- Marketplace service: `http://127.0.0.1:5000`

## Requirements
- Java 17 or newer (JDK 17+)
- Apache Maven 3.9+ (or IntelliJ IDEA / Eclipse with Maven support)

## Build the entire project
From the project root:
```bash
mvn clean package
```

## Run the demo
Open two terminals from the project root.

### Terminal 1 — supplier
```bash
mvn -pl supplier-service spring-boot:run
```

### Terminal 2 — marketplace
```bash
mvn -pl marketplace-service spring-boot:run
```

## Demonstration requests
List products through the supplier directly:
```bash
curl http://127.0.0.1:5001/api/products
```

Retrieve supplier products through the marketplace (cross-application call):
```bash
curl http://127.0.0.1:5000/api/catalog
```

Create a product:
```bash
curl -X POST http://127.0.0.1:5001/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Webcam","description":"1080p webcam","price":179.99,"stock":8}'
```

Create an order:
```bash
curl -X POST http://127.0.0.1:5000/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customer_name":"Alex","product_id":1,"quantity":2}'
```

List orders:
```bash
curl http://127.0.0.1:5000/api/orders
```

## API endpoint summary

### Supplier service
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/health` | Health check |
| GET | `/api/products` | List products |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Replace product |
| DELETE | `/api/products/{id}` | Delete product |

### Marketplace service
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/health` | Health check |
| GET | `/api/catalog` | Fetch supplier catalog |
| GET | `/api/catalog/{id}` | Fetch one supplier product |
| POST | `/api/orders` | Create an order after checking supplier product |
| GET | `/api/orders` | List orders |

## Design notes and limitations
- The two services run as separate JVM processes and maintain separate SQLite databases (`supplier.db` and `marketplace.db`).
- The marketplace calls the supplier over HTTP and forwards JSON data.
- The demo includes input validation, status codes, a 3-second timeout and an upstream-unavailable (`503`) response.
- It is an educational demonstration, not a production commerce platform.
- It does not implement authentication, payment processing, stock reservation, rate limiting, TLS termination, or distributed transaction handling. These are discussed in the presentation as production concerns.
- For production, use HTTPS, authentication and authorization, secrets management, schema validation, logging, monitoring, rate limits, retries with backoff where safe, and stronger inventory consistency controls.

## References
1. Fielding, R. T. (2000). *Architectural Styles and the Design of Network-based Software Architectures*. University of California, Irvine. https://www.ics.uci.edu/~fielding/pubs/dissertation/top.htm
2. Fielding, R., Nottingham, M., & Reschke, J. (2022). *HTTP Semantics (RFC 9110)*. IETF. https://www.rfc-editor.org/rfc/rfc9110
3. Nottingham, M., & Reschke, J. (2022). *HTTP Caching (RFC 9111)*. IETF. https://www.rfc-editor.org/rfc/rfc9111
4. Bray, T. (2017). *The JavaScript Object Notation (JSON) Data Interchange Format (RFC 8259)*. IETF. https://www.rfc-editor.org/rfc/rfc8259
5. Massé, M. (2011). *REST API Design Rulebook*. O'Reilly Media.
6. OWASP Foundation. *OWASP API Security Top 10*. https://owasp.org/www-project-api-security/
7. MDN Web Docs. *HTTP overview*. https://developer.mozilla.org/en-US/docs/Web/HTTP/Overview
8. MDN Web Docs. *HTTP request methods*. https://developer.mozilla.org/en-US/docs/Web/HTTP/Methods
9. MDN Web Docs. *HTTP response status codes*. https://developer.mozilla.org/en-US/docs/Web/HTTP/Status
10. JSON Schema. *JSON Schema documentation*. https://json-schema.org/learn/getting-started-step-by-step
11. OpenAPI Initiative. *OpenAPI Specification*. https://spec.openapis.org/oas/latest.html
12. Spring Boot Documentation. https://docs.spring.io/spring-boot/
13. Java `HttpClient` Documentation. https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpClient.html

Distributed E-Commerce System Using REST API Integration

Project Overview

This project demonstrates communication between two independent Java Spring Boot applications using REST APIs.

The system consists of a Marketplace Service and a Supplier Service. The Marketplace retrieves product information from the Supplier through HTTP requests, allowing both applications to exchange data using JSON.

Applications

1. Supplier Service (Port 5001)

* Manages product information.
* Uses SQLite for data storage.
* Provides REST API endpoints for CRUD operations (Create, Read, Update, Delete).
* Returns product information in JSON format.

2. Marketplace Service (Port 5000)

* Communicates with the external Supplier Service.
* Retrieves supplier product information.
* Provides a product catalog through its REST API.

Technologies Used

* Java
* Spring Boot
* Spring Web
* REST API
* JSON
* SQLite
* JDBC
* Maven
* IntelliJ IDEA
* GitHub

How to Run

1. Open both applications in IntelliJ IDEA.
2. Start SupplierApplication first (port 5001).
3. Start MarketplaceApplication second (port 5000).
4. Open the following URL in your browser to test the integration:
    http://127.0.0.1:5000/api/catalog

Project Objective

The objective is to demonstrate REST API integration, independent application communication, database management and data exchange between distributed Java applications.

PowerPoint Presentation
https://vistulaedu-my.sharepoint.com/:p:/g/personal/tmukomb1_stu_vistula_edu_pl/IQCijdH-mupqS5rw6t1KFWDyAYuFF8Qepy7wwX_DtRcqCSY?e=4jQfIi

 
Youtube Video
https://youtu.be/92XDGgbnduw?is=9TJSrLYmAx6g2Efm

 
Github ReadMe
https://github.com/vistula-team-project-72927/HTTP-REST-JSON-Project
    
