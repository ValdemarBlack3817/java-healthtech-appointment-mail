package com.example.healthmail;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public final class InfraiEmailClient {
    private final String key;
    private final HttpClient http;

    public InfraiEmailClient(String key) {
        this.key = key;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String send(String to, EmailTemplate template) throws IOException, InterruptedException {
        String body = "{\"to\":\"" + json(to) + "\",\"subject\":\"" + json(template.subject())
                + "\",\"html\":\"" + json(template.html()) + "\"}";
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/email/send"))
                .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (!envelope.contains("\"ok\":true")) {
                throw new IOException("Infrai email rejected the request: " + envelope);
            }
            if (response.statusCode() == 429) {
                Thread.sleep((long) Math.pow(2, attempt) * 500);
                continue;
            }
            return extractMessageId(envelope);
        }
        throw new IOException("Email delivery did not complete after retries");
    }

    private String extractMessageId(String envelope) {
        String marker = "\"message_id\":\"";
        int start = envelope.indexOf(marker);
        if (start < 0) return "returned-in-envelope";
        int valueStart = start + marker.length();
        int end = envelope.indexOf('"', valueStart);
        return envelope.substring(valueStart, end);
    }

    private String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
