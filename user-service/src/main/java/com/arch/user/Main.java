package com.arch.user;

import com.arch.user.model.User;
import com.arch.user.repository.InMemoryUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
    // Use the repository via its interface (DIP)
    com.arch.user.repository.UserRepository repo = new InMemoryUserRepository();
        server.createContext("/users", new UserHandler(repo));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        System.out.println("User Service running on http://localhost:8081");
        server.start();
    }

    static class UserHandler implements HttpHandler {
    private final com.arch.user.repository.UserRepository repo;
        private final ObjectMapper mapper = new ObjectMapper();

    UserHandler(com.arch.user.repository.UserRepository repo) { this.repo = repo; }

        @Override
        public void handle(HttpExchange exchange) {
            try {
                String method = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath();
                if ("POST".equalsIgnoreCase(method) && path.equals("/users")) {
                    try (InputStream is = exchange.getRequestBody()) {
                        User u = mapper.readValue(is, User.class);
                        User saved = repo.save(u);
                        byte[] b = mapper.writeValueAsBytes(saved);
                        Headers h = exchange.getResponseHeaders();
                        h.add("Content-Type", "application/json");
                        exchange.sendResponseHeaders(201, b.length);
                        try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
                    }
                    return;
                }

                if ("GET".equalsIgnoreCase(method) && path.startsWith("/users/")) {
                    String id = path.substring("/users/".length());
                    User u = repo.findById(Long.parseLong(id));
                    if (u == null) {
                        byte[] b = "{\"error\":\"not found\"}".getBytes();
                        exchange.sendResponseHeaders(404, b.length);
                        try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
                        return;
                    }
                    byte[] b = mapper.writeValueAsBytes(u);
                    exchange.getResponseHeaders().add("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, b.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
                    return;
                }

                byte[] b = "{\"error\":\"unsupported\"}".getBytes();
                exchange.sendResponseHeaders(405, b.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
            } catch (Exception ex) {
                try {
                    byte[] b = ("{\"error\":\"" + ex.getMessage() + "\"}").getBytes();
                    exchange.sendResponseHeaders(500, b.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
                } catch (Exception ignore) {}
            }
        }
    }
}
