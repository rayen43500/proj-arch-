package com.arch.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/users", new ProxyHandler("http://localhost:8081"));
        server.createContext("/judge", new ProxyHandler("http://localhost:8084"));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        System.out.println("API Gateway running on http://localhost:8080");
        server.start();
    }

    static class ProxyHandler implements HttpHandler {
        private final String targetBase;

        ProxyHandler(String targetBase) {
            this.targetBase = targetBase;
        }

        @Override
        public void handle(HttpExchange exchange) {
            try {
                URI requestUri = exchange.getRequestURI();
                String path = requestUri.getPath();
                String query = requestUri.getQuery();
                String forwardUrl = targetBase + path + (query != null ? "?" + query : "");

                URL url = new URL(forwardUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(exchange.getRequestMethod());
                // copy headers
                Headers reqHeaders = exchange.getRequestHeaders();
                for (Map.Entry<String, List<String>> e : reqHeaders.entrySet()) {
                    for (String v : e.getValue()) conn.addRequestProperty(e.getKey(), v);
                }
                conn.setDoInput(true);

                if (exchange.getRequestBody() != null && ("POST".equals(exchange.getRequestMethod()) || "PUT".equals(exchange.getRequestMethod()))) {
                    conn.setDoOutput(true);
                    try (OutputStream os = conn.getOutputStream(); InputStream is = exchange.getRequestBody()) {
                        is.transferTo(os);
                    }
                }

                int rc = conn.getResponseCode();
                InputStream responseStream = rc >= 400 ? conn.getErrorStream() : conn.getInputStream();
                byte[] body = responseStream != null ? responseStream.readAllBytes() : new byte[0];

                Headers resp = exchange.getResponseHeaders();
                conn.getHeaderFields().forEach((k, v) -> { if (k != null && v != null) resp.put(k, v); });
                exchange.sendResponseHeaders(rc, body.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(body); }
                conn.disconnect();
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
