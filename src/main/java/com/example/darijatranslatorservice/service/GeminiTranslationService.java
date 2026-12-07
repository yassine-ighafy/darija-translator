package com.example.darijatranslatorservice.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ApplicationScoped
public class GeminiTranslationService {

    // Model standard rapide pour la traduction; vérifiable sur la doc Gemini
    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final String GEMINI_ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final HttpClient httpClient;

    public GeminiTranslationService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public String translateToDarija(String text) {
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "The GEMINI_API_KEY is missing. Please set the GEMINI_API_KEY environment variable or the gemini.api.key system property."
            );
        }

        String systemPrompt =
                "You are an expert translator from English (or source text) into natural Moroccan Arabic dialect (Darija). " +
                        "Translate accurately and naturally as spoken in Morocco. " +
                        "Return ONLY the translated Darija text without extra commentary, quotes, or markdown.";

        JsonObject payload = Json.createObjectBuilder()
                .add("systemInstruction", Json.createObjectBuilder()
                        .add("parts", Json.createArrayBuilder()
                                .add(Json.createObjectBuilder().add("text", systemPrompt))))
                .add("contents", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("role", "user")
                                .add("parts", Json.createArrayBuilder()
                                        .add(Json.createObjectBuilder().add("text", text)))))
                .build();

        String url = String.format(GEMINI_ENDPOINT_TEMPLATE, MODEL);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey.trim())
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException(
                        "Gemini API return status " + response.statusCode() + ": " + response.body()
                );
            }

            return extractTextFromResponse(response.body());
        } catch (IOException e) {
            throw new RuntimeException("ereur connexion avec Gemini API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("L-appel l Gemini API t-9ta3", e);
        }
    }

    private String resolveApiKey() {
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey;
        }
        return System.getProperty("gemini.api.key");
    }

    private String extractTextFromResponse(String responseBody) {
        try (JsonReader reader = Json.createReader(new StringReader(responseBody))) {
            JsonObject root = reader.readObject();
            JsonArray candidates = root.getJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new RuntimeException("Gemini did not return any candidates in the response: " + responseBody);
            }

            JsonObject content = candidates.getJsonObject(0).getJsonObject("content");
            if (content == null) {
                throw new RuntimeException("Gemini's response does not contain any content: " + responseBody);
            }

            JsonArray parts = content.getJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                throw new RuntimeException("L-Gemini's response does not contain any parts . : " + responseBody);
            }

            String translated = parts.getJsonObject(0).getString("text", "").trim();
            if (translated.isEmpty()) {
                throw new RuntimeException("The translation returned an empty result.");
            }
            return translated;
        }
    }
}

