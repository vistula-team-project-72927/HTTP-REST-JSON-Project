# Architecture overview

```text
Browser / API client
       |
       | HTTP + JSON
       v
Marketplace service :5000 (Spring Boot + java.net.http.HttpClient)
       |  - catalog endpoint
       |  - order endpoint
       |  - order database (SQLite)
       |
       | HTTP GET /api/products/{id}
       v
Supplier service :5001 (Spring Boot)
       |  - product CRUD endpoints
       |  - product database (SQLite)
       v
JSON response
```

The marketplace and supplier are independent deployable processes. The marketplace acts as an HTTP client when it needs supplier product data, and as an HTTP server for its own consumers. This illustrates both sides of API integration.
