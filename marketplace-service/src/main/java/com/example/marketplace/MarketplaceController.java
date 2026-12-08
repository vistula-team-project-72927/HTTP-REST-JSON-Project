package com.example.marketplace;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class MarketplaceController {

    private final SupplierClient supplierClient;
    private final OrderRepository orderRepository;

    public MarketplaceController(SupplierClient supplierClient, OrderRepository orderRepository) {
        this.supplierClient = supplierClient;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "ok",
                "service", "marketplace-service"
        );
    }

    @GetMapping("/api/catalog")
    public ResponseEntity<?> catalog() {
        Optional<SupplierClient.UpstreamResponse> upstreamOpt = supplierClient.get("/api/products");
        if (upstreamOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Supplier service unavailable"));
        }

        SupplierClient.UpstreamResponse upstream = upstreamOpt.get();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("source", "external supplier service");
        payload.put("products", upstream.body());
        return ResponseEntity.status(upstream.statusCode()).body(payload);
    }

    @GetMapping("/api/catalog/{productId}")
    public ResponseEntity<?> catalogItem(@PathVariable int productId) {
        Optional<SupplierClient.UpstreamResponse> upstreamOpt = supplierClient.get("/api/products/" + productId);
        if (upstreamOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Supplier service unavailable"));
        }

        SupplierClient.UpstreamResponse upstream = upstreamOpt.get();
        return ResponseEntity.status(upstream.statusCode()).body(upstream.body());
    }

    @PostMapping("/api/orders")
    public ResponseEntity<?> createOrder(@RequestBody(required = false) Map<String, Object> data) {
        if (data == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Request body must be a JSON object"));
        }

        String customer;
        int productId;
        int quantity;
        try {
            if (!data.containsKey("customer_name") || !data.containsKey("product_id") || !data.containsKey("quantity")) {
                throw new IllegalArgumentException();
            }
            Object rawCustomer = data.get("customer_name");
            if (rawCustomer == null) {
                throw new IllegalArgumentException();
            }
            customer = String.valueOf(rawCustomer).trim();
            productId = parseInt(data.get("product_id"));
            quantity = parseInt(data.get("quantity"));
            if (customer.isEmpty() || quantity <= 0) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Provide customer_name, product_id and positive quantity"));
        }

        Optional<SupplierClient.UpstreamResponse> upstreamOpt = supplierClient.get("/api/products/" + productId);
        if (upstreamOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Supplier service unavailable"));
        }

        SupplierClient.UpstreamResponse upstream = upstreamOpt.get();
        if (upstream.statusCode() == 404) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Product does not exist"));
        }
        if (upstream.statusCode() != 200) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Supplier returned an unexpected response"));
        }

        JsonNode product = upstream.body();
        int availableStock = product.path("stock").asInt(0);
        if (availableStock < quantity) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Insufficient stock", "available", availableStock));
        }

        double unitPrice = product.path("price").asDouble();
        double total = BigDecimal.valueOf(unitPrice)
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        Order created = orderRepository.create(customer, productId, quantity, unitPrice, total);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/api/orders")
    public ResponseEntity<List<Order>> listOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson() {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Request body must be a JSON object"));
    }

    private int parseInt(Object val) {
        if (val instanceof Integer i) {
            return i;
        }
        if (val instanceof Long l) {
            return Math.toIntExact(l);
        }
        if (val instanceof String s) {
            return Integer.parseInt(s.trim());
        }
        throw new IllegalArgumentException();
    }
}
