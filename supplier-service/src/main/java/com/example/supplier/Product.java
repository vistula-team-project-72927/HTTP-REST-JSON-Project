package com.example.supplier;

public record Product(
        int id,
        String name,
        String description,
        double price,
        int stock
) {}
