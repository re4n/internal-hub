package com.re4n.internalhub.server;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Objects;

public class CorsFilter extends Filter {
    private final String allowedOrigin;
    private final JsonResponder jsonResponder;

    public CorsFilter(String allowedOrigin, JsonResponder jsonResponder) {
        this.allowedOrigin = (allowedOrigin == null) || allowedOrigin.isBlank() ? "http://localhost:5173" : allowedOrigin.trim();
        this.jsonResponder = Objects.requireNonNull(jsonResponder) ;
    }
    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", allowedOrigin);
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS, PUT, DELETE");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            jsonResponder.sendEmpty(exchange, 204);
            return;
        }
        chain.doFilter(exchange);
    }

    @Override
    public String description() {
        return "CORS headers and preflight OPTIONS handling filter";
    }
}
