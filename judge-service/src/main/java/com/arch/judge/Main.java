package com.arch.judge;

import com.arch.judge.validator.CompilationValidator;
import com.arch.judge.validator.SyntaxValidator;
import com.arch.judge.validator.TestCaseValidator;
import com.arch.judge.validator.SubmissionValidator;
import com.arch.judge.model.Submission;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8084), 0);
        server.createContext("/judge/evaluate", new EvaluateHandler());
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        System.out.println("Judge Service running on http://localhost:8084");
        server.start();
    }

    static class EvaluateHandler implements HttpHandler {
        private final ObjectMapper mapper = new ObjectMapper();

        @Override
        public void handle(HttpExchange exchange) {
            try {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }
                try (InputStream is = exchange.getRequestBody()) {
                    Submission s = mapper.readValue(is, Submission.class);

                    // build validator chain
                    SubmissionValidator syntax = new SyntaxValidator();
                    SubmissionValidator compile = new CompilationValidator();
                    SubmissionValidator test = new TestCaseValidator();
                    syntax.setNext(compile);
                    compile.setNext(test);

                    var result = syntax.validate(s);
                    byte[] b = mapper.writeValueAsBytes(result);
                    Headers h = exchange.getResponseHeaders();
                    h.add("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, b.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
                }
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
