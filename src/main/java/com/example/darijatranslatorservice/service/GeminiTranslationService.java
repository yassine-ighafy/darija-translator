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
                    "GEMINI_API_KEY man9osach. 7et variable d'environnement GEMINI_API_KEY ola system property gemini.api.key."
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
                        "Gemini API rj3at status " + response.statusCode() + ": " + response.body()
                );
            }

            return extractTextFromResponse(response.body());
        } catch (IOException e) {
            throw new RuntimeException("Mochkil f l-connexion m3a Gemini API", e);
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
                throw new RuntimeException("Gemini ma rj3at 7ta candidate f l-jawab: " + responseBody);
            }

            JsonObject content = candidates.getJsonObject(0).getJsonObject("content");
            if (content == null) {
                throw new RuntimeException("L-jawab dyal Gemini ma fihch content: " + responseBody);
            }

            JsonArray parts = content.getJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                throw new RuntimeException("L-jawab dyal Gemini ma fihch parts: " + responseBody);
            }

            String translated = parts.getJsonObject(0).getString("text", "").trim();
            if (translated.isEmpty()) {
                throw new RuntimeException("L-tarjama rj3at khawiya.");
            }
            return translated;
        }
    }
}



/* Chra7 dyal kola bloc f GeminiTranslationService.java:
@ApplicationScoped: Kaykhlli CDI (f Jakarta EE / WildFly) y-créer instance wa7da m-partagée f l-application o y-injectiha f TranslatorResource b @Inject.

HttpClient w HttpRequest: Kay-sifto POST request b JSON l endpoint dyal Gemini, w kay-3tiw x-goog-api-key f l-header bch l-key matb9ach bayna f l-URL.

        jakarta.json (Json.createObjectBuilder() w JsonReader): Kaybni l-body JSON dyal Gemini (systemInstruction + contents) w kay-parser l-jawab bach yjbed ghir candidates[0].content.parts[0].text bla ma n9ddo n7tajou bibliothèque externe dyal JSON.

resolveApiKey(): Kay9lb lowel 3la variable d'environnement GEMINI_API_KEY (ola -Dgemini.api.key=...), bach l-API key matkonch m-hardcodia f l-code w mat-t-pushach l GitHub b l-ghalat.*/