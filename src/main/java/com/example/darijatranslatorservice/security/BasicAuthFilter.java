package com.example.darijatranslatorservice.security;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@WebFilter("/api/*")
public class BasicAuthFilter implements Filter {

    private static final String VALID_USER = "darijaUser";
    private static final String VALID_PASS = "darijaPass123";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // N-khlliw OPTIONS ydoz (mohim l-Chrome Extension / CORS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            sendUnauthorized(response);
            return;
        }

        try {
            String base64Part = authHeader.substring("Basic ".length()).trim();
            String decoded = new String(Base64.getDecoder().decode(base64Part), StandardCharsets.UTF_8);

            int colonIndex = decoded.indexOf(':');
            if (colonIndex == -1) {
                sendUnauthorized(response);
                return;
            }

            String username = decoded.substring(0, colonIndex);
            String password = decoded.substring(colonIndex + 1);

            if (VALID_USER.equals(username) && VALID_PASS.equals(password)) {
                chain.doFilter(req, res);
            } else {
                sendUnauthorized(response);
            }
        } catch (IllegalArgumentException e) {
            sendUnauthorized(response);
        }
    }

    private void sendUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("WWW-Authenticate", "Basic realm=\"DarijaTranslatorRealm\"");
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write("{\"error\":\"Unauthorized: Basic authentication required\"}");
    }
}


/*Chra7 dyal kola bloc f BasicAuthFilter.java:
@WebFilter("/api/*"): Kay-3lem l-Servlet container bli ay request kat-mchi l /api/* khassha tdoz 3la had l-filter lowel.

request.getHeader("Authorization"): Kay-jbed l-header li kay-sifto Postman / client mli kat-khtar Basic Auth.

Base64.getDecoder().decode(...): Kay-fok username:password li m-codés b Base64 w kay-far9hom b :.

chain.doFilter(req, res): Ila username o password s7a7, kay-khlli l-request ywssel l TranslatorResource o y-rje3 200 OK.

sendUnauthorized(response): Ila ma kanch header ola ghalat, kay-9te3 l-request hna w kay-rje3 401 Unauthorized b JSON message w header WWW-Authenticate.*/