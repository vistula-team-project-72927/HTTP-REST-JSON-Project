package com.example.marketplace;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

@Component
public class SupplierClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String supplierBaseUrl;

    public SupplierClient(ObjectMapper objectMapper,
                          @Value("${supplier.base-url:http://127.0.0.1:5001}") String supplierBaseUrl) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        this.objectMapper = objectMapper;
        this.supplierBaseUrl = supplierBaseUrl;
    }

    public record UpstreamResponse(int statusCode, JsonNode body) {}

    public Optional<UpstreamResponse> get(String path) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(supplierBaseUrl + path))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode parsedBody = response.body() == null || response.body().isBlank()
                    ? objectMapper.createObjectNode()
                    : objectMapper.readTree(response.body());
            return Optional.of(new UpstreamResponse(response.statusCode(), parsedBody));
        } catch (IOException e) {
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }
}
