package com.example.darijatranslatorservice.dto;

public class TranslationResponse {
    private String originalText;
    private String translatedText;

    public TranslationResponse() {
    }

    public TranslationResponse(String originalText, String translatedText) {
        this.originalText = originalText;
        this.translatedText = translatedText;
    }

    public String getOriginalText() {
        return originalText;
    }

    public void setOriginalText(String originalText) {
        this.originalText = originalText;
    }

    public String getTranslatedText() {
        return translatedText;
    }

    public void setTranslatedText(String translatedText) {
        this.translatedText = translatedText;
    }
}
















/*L-hadaf mn DTO: Jakarta EE (b JSON-B) kat-converti automatiquement l-JSON l objet Java (Deserialization) w l-objet Java l JSON (Serialization).

public TranslationRequest() {} w public TranslationResponse() {}: Constructeur vide (par défaut) darori bzaf! Bla bih JSON-B may9drch y-créer l-objet mli yjih JSON mn l-client.

Getters & Setters: Homa li kayst3mlhom Jakarta EE bach y3mmer l-attribut text mn l-JSON li ja, w y9ra originalText o translatedText bach y7wlhom l JSON f l-jawab.*/