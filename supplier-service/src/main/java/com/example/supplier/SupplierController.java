package com.example.supplier;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class SupplierController {

    private final ProductRepository repository;

    public SupplierController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "ok",
                "service", "supplier-service"
        );
    }

    @GetMapping("/api/products")
    public ResponseEntity<List<Product>> listProducts() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/api/products/{productId}")
    public ResponseEntity<?> getProduct(@PathVariable int productId) {
        return repository.findById(productId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Product not found", "product_id", productId)));
    }

    @PostMapping("/api/products")
    public ResponseEntity<?> createProduct(@RequestBody(required = false) Map<String, Object> data) {
        if (data == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Request body must be a JSON object"));
        }
        if (!data.containsKey("name") || !data.containsKey("price") || !data.containsKey("stock")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Required fields: name, price, stock"));
        }

        ValidatedProduct input;
        try {
            input = parseAndValidate(data);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid product values"));
        }

        Product created = repository.create(input.name, input.description, input.price, input.stock);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create("/api/products/" + created.id()));
        return new ResponseEntity<>(created, headers, HttpStatus.CREATED);
    }

    @PutMapping("/api/products/{productId}")
    public ResponseEntity<?> replaceProduct(@PathVariable int productId,
                                            @RequestBody(required = false) Map<String, Object> data) {
        if (data == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Request body must be a JSON object"));
        }

        ValidatedProduct input;
        try {
            if (!data.containsKey("name") || !data.containsKey("price") || !data.containsKey("stock")) {
                throw new IllegalArgumentException();
            }
            input = parseAndValidate(data);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Provide valid name, price and stock"));
        }

        return repository.update(productId, input.name, input.description, input.price, input.stock)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Product not found")));
    }

    @DeleteMapping("/api/products/{productId}")
    public ResponseEntity<?> deleteProduct(@PathVariable int productId) {
        if (!repository.deleteById(productId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Product not found"));
        }
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson() {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Request body must be a JSON object"));
    }

    private ValidatedProduct parseAndValidate(Map<String, Object> data) {
        Object rawName = data.get("name");
        Object rawPrice = data.get("price");
        Object rawStock = data.get("stock");
        if (rawName == null || rawPrice == null || rawStock == null) {
            throw new IllegalArgumentException();
        }

        String name = String.valueOf(rawName).trim();
        double price = parseDouble(rawPrice);
        int stock = parseInt(rawStock);
        Object rawDesc = data.get("description");
        String description = rawDesc == null ? "" : String.valueOf(rawDesc);

        if (name.isEmpty() || Double.isNaN(price) || Double.isInfinite(price) || price < 0 || stock < 0) {
            throw new IllegalArgumentException();
        }
        return new ValidatedProduct(name, description, price, stock);
    }

    private double parseDouble(Object val) {
        if (val instanceof Number n) {
            return n.doubleValue();
        }
        if (val instanceof String s) {
            return Double.parseDouble(s.trim());
        }
        throw new IllegalArgumentException();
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

    private record ValidatedProduct(String name, String description, double price, int stock) {}
}
