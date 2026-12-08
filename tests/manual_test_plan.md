# Manual test plan

Start the supplier on port 5001 and marketplace on port 5000.

| ID | Request | Expected result |
|---|---|---|
| T01 | GET /health on both services | 200 and service status |
| T02 | GET marketplace /api/catalog | 200 and supplier product array |
| T03 | GET supplier /api/products/1 | 200 and one product |
| T04 | GET supplier /api/products/9999 | 404 JSON error |
| T05 | POST supplier /api/products with valid JSON | 201, Location header, created product |
| T06 | POST supplier /api/products with missing fields | 400 JSON validation error |
| T07 | PUT supplier /api/products/1 with valid JSON | 200 and updated product |
| T08 | DELETE supplier /api/products/1 | 204 with empty response |
| T09 | POST marketplace /api/orders with valid product and quantity | 201 order |
| T10 | POST marketplace /api/orders with unknown product | 404 |
| T11 | POST marketplace /api/orders with invalid quantity | 400 |
| T12 | Stop supplier, then GET marketplace /api/catalog | 503 supplier unavailable |

Example order body:
```json
{"customer_name":"Alex","product_id":1,"quantity":2}
```

The sample app checks availability before accepting an order. It does not reserve or decrement stock; that would require a supplier-side inventory reservation endpoint and a distributed transaction or compensating workflow.
