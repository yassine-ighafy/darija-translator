package com.example.darijatranslatorservice.resource;

import com.example.darijatranslatorservice.dto.TranslationRequest;
import com.example.darijatranslatorservice.dto.TranslationResponse;
import com.example.darijatranslatorservice.service.GeminiTranslationService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/translate")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TranslatorResource {

    @Inject
    private GeminiTranslationService translationService;

    @POST
    public Response translate(TranslationRequest request) {
        if (request == null || request.getText() == null || request.getText().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "L-champ 'text' darori w maymknch ykon khawi."))
                    .build();
        }

        String originalText = request.getText().trim();

        try {
            String translated = translationService.translateToDarija(originalText);
            TranslationResponse responseBody = new TranslationResponse(originalText, translated);
            return Response.ok(responseBody).build();
        } catch (IllegalStateException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity(Map.of("error", "Tra mochkile f l-tarjama: " + e.getMessage()))
                    .build();
        }
    }
}





/*Chra7 dyal kola bloc f TranslatorResource.java:
@Path("/translate"): Kay7dded l-chemin dyal had l-resource. M3a @ApplicationPath("/api") f RestApplication, l-endpoint kamel ghadi ykon: POST http://localhost:8080/darija-translator/api/translate.

@Consumes(MediaType.APPLICATION_JSON) w @Produces(MediaType.APPLICATION_JSON): Kaygolo bli had l-endpoint kay-sta9bel JSON w kay-rje3 JSON.

@Inject private GeminiTranslationService translationService;: Kay-injecti l-instance dyal GeminiTranslationService li 9adnaha f l-étape li fatet.

@POST + public Response translate(TranslationRequest request):

Kay-vérifier wach request o text machi null ola khawin (isBlank()). Ila kan khawi kay-rje3 400 Bad Request.

Kay-3ayet l translationService.translateToDarija(originalText) bach ytrjem l-Darija.

Ila nj7at kay-rje3 200 OK m3a TranslationResponse ({"originalText": "...", "translatedText": "..."}).

Ila w9a3 chi mochkile f l-key (IllegalStateException) kay-rje3 500, wila w9a3 mochkile f l-appel dyal Gemini kay-rje3 502 Bad Gateway.*/