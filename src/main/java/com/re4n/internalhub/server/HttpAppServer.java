package com.re4n.internalhub.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.re4n.internalhub.dao.RoleDAO;
import com.re4n.internalhub.dao.UserDAO;
import com.re4n.internalhub.server.handler.AuthHandler;
import com.re4n.internalhub.server.handler.ProfileHandler;
import com.re4n.internalhub.service.AuthenticationService;
import com.re4n.internalhub.service.AuthenticationServiceImpl;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class HttpAppServer {
    private static final int PORT = 8080;

    private static final String JWT_SECRET = System.getenv("JWT_SECRET");

    public static void main(String[] args) throws IOException{
        if(JWT_SECRET == null || JWT_SECRET.length() < 32){
            throw new IllegalStateException("JWT_SECRET must be set");
        }

        ObjectMapper objectMapper = new ObjectMapper();
        UserDAO userDAO = new UserDAO();
        RoleDAO roleDAO = new RoleDAO();
        AuthenticationService authenticationService = new AuthenticationServiceImpl(userDAO, roleDAO, JWT_SECRET);
        JsonResponder jsonResponder = new JsonResponder(objectMapper);
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        CorsFilter corsFilter = new CorsFilter(System.getenv("CORS_ORIGIN"), jsonResponder);
        AuthenticationFilter authFilter = new AuthenticationFilter(authenticationService, userDAO, jsonResponder);


        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


        registerContext(server, "/auth/login", new AuthHandler(authenticationService, objectMapper, jsonResponder), corsFilter, authFilter, false);
        registerContext(server, "/profile", new ProfileHandler(roleDAO, jsonResponder), corsFilter, authFilter, true);

        server.setExecutor(null);
        System.out.println("HTTP server running on: http://localhost:" + PORT);
        server.start();
    }

    private static void registerContext(
            HttpServer server,
            String path,
            HttpHandler handler,
            CorsFilter corsFilter,
            AuthenticationFilter authFilter,
            boolean requireAuth
    ) {
        var context = server.createContext(path, handler);
        context.getFilters().add(corsFilter);
        if (requireAuth) {
            context.getFilters().add(authFilter);
        }
    }

}
