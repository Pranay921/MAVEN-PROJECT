package com.devops.multitool.controller;

import com.google.gson.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Controller for the API Tester (Mini Postman) tool.
 * Sends HTTP requests and returns formatted responses.
 */
public class ApiTesterController {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static final Gson prettyGson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    /**
     * Result from an API request.
     */
    public static class ApiResponse {
        private final int statusCode;
        private final String body;
        private final Map<String, java.util.List<String>> headers;
        private final long responseTimeMs;

        public ApiResponse(int statusCode, String body, Map<String, java.util.List<String>> headers, long responseTimeMs) {
            this.statusCode = statusCode;
            this.body = body;
            this.headers = headers;
            this.responseTimeMs = responseTimeMs;
        }

        public int getStatusCode() { return statusCode; }
        public String getBody() { return body; }
        public Map<String, java.util.List<String>> getHeaders() { return headers; }
        public long getResponseTimeMs() { return responseTimeMs; }

        public String getStatusText() {
            return switch (statusCode) {
                case 200 -> "200 OK";
                case 201 -> "201 Created";
                case 204 -> "204 No Content";
                case 301 -> "301 Moved Permanently";
                case 302 -> "302 Found";
                case 400 -> "400 Bad Request";
                case 401 -> "401 Unauthorized";
                case 403 -> "403 Forbidden";
                case 404 -> "404 Not Found";
                case 500 -> "500 Internal Server Error";
                case 502 -> "502 Bad Gateway";
                case 503 -> "503 Service Unavailable";
                default -> statusCode + "";
            };
        }

        /**
         * Try to pretty-print the body if it's JSON.
         */
        public String getPrettyBody() {
            try {
                JsonElement element = JsonParser.parseString(body);
                return prettyGson.toJson(element);
            } catch (Exception e) {
                return body;
            }
        }

        public String getStatusStyle() {
            if (statusCode >= 200 && statusCode < 300) return "-fx-text-fill: #4ecca3;";
            if (statusCode >= 300 && statusCode < 400) return "-fx-text-fill: #fbbf24;";
            return "-fx-text-fill: #ef4444;";
        }
    }

    /**
     * Send an HTTP request.
     */
    public ApiResponse sendRequest(String method, String url, Map<String, String> headers, String body) throws Exception {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30));

        // Add headers
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                if (!entry.getKey().isBlank() && !entry.getValue().isBlank()) {
                    builder.header(entry.getKey().trim(), entry.getValue().trim());
                }
            }
        }

        // Set method and body
        switch (method.toUpperCase()) {
            case "GET":
                builder.GET();
                break;
            case "POST":
                builder.POST(body != null && !body.isBlank()
                        ? HttpRequest.BodyPublishers.ofString(body)
                        : HttpRequest.BodyPublishers.noBody());
                if (!hasHeader(headers, "Content-Type")) {
                    builder.header("Content-Type", "application/json");
                }
                break;
            case "PUT":
                builder.PUT(body != null && !body.isBlank()
                        ? HttpRequest.BodyPublishers.ofString(body)
                        : HttpRequest.BodyPublishers.noBody());
                if (!hasHeader(headers, "Content-Type")) {
                    builder.header("Content-Type", "application/json");
                }
                break;
            case "DELETE":
                builder.DELETE();
                break;
            default:
                builder.GET();
        }

        long start = System.currentTimeMillis();
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        long elapsed = System.currentTimeMillis() - start;

        return new ApiResponse(
                response.statusCode(),
                response.body(),
                response.headers().map(),
                elapsed
        );
    }

    private boolean hasHeader(Map<String, String> headers, String key) {
        if (headers == null) return false;
        return headers.keySet().stream().anyMatch(k -> k.equalsIgnoreCase(key));
    }
}
