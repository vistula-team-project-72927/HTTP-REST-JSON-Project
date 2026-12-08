package com.example.marketplace;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Order(
        int id,
        @JsonProperty("customer_name") String customerName,
        @JsonProperty("product_id") int productId,
        int quantity,
        @JsonProperty("unit_price") double unitPrice,
        double total,
        String status
) {}
