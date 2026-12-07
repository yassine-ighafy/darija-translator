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

    private static final String VALID_USER = "IGH";
    private static final String VALID_PASS = "123";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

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


