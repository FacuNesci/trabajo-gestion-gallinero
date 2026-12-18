package com.gallinero;

import com.gallinero.controller.LoteController;
import com.gallinero.repository.LoteDAO;
import com.gallinero.repository.LoteDAOjdbc;
import com.gallinero.service.LoteService;
import com.gallinero.util.GsonFactory;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws IOException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontró el driver de PostgreSQL en el classpath", e);
        }
        int port = resolvePort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        Gson gson = GsonFactory.crearGson(); // JSON configurado con LocalDAte

        LoteDAO loteDAO = new LoteDAOjdbc();
        LoteService loteService = new LoteService(loteDAO); // "cableado de dos capas (DAO -> service)"

        server.createContext("/health", App::handleHealth);
        server.createContext("/api/lotes", new LoteController(loteService, gson)); // registro de rutas

        server.start();
        System.out.println("API Gallinero escuchando en http://localhost:" + port);
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        byte[] body = "{\"status\":\"ok\",\"service\":\"gallinero-backend\"}"
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static int resolvePort() {
        String value = System.getenv("PORT");
        if (value == null || value.isBlank()) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
