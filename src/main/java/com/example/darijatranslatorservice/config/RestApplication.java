package com.example.darijatranslatorservice.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api")
public class RestApplication extends Application {
}






















/*package ma.example.translator.config;: Kay7dded l-blassa dyal had l-class dakh src/main/java bach tkon m-organisée.

import jakarta.ws.rs.ApplicationPath; w import jakarta.ws.rs.core.Application;: Kan-importiw l-annotation @ApplicationPath w l-class l-asasiya Application mn Jakarta REST (jakarta.ws.rs).

@ApplicationPath("/api"): Kaygoul l-Jakarta REST bli ay resource f had l-application ghadi ybda l-masar dyalo mn /api. M3a <finalName>darija-translator</finalName> f pom.xml, l-URL l-base ghadi ykon: http://localhost:8080/darija-translator/api.

public class RestApplication extends Application {}: Kat-3ref had l-class bli hiya point d'entrée dyal JAX-RS bla ma n7tajo n3mro configuration twila f web.xml.*/