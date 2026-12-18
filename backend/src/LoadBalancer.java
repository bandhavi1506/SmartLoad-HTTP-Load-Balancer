
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.Executors;

public class LoadBalancer {

    static String[] servers = {
        "http://localhost:8091",
        "http://localhost:8092",
        "http://localhost:8093"
    };

    static RoundRobin roundRobin = new RoundRobin();
    static HttpClient client = HttpClient.newHttpClient();

    static Path frontendFolder =
        Path.of("D:/SmartLoad/frontend");

    public static String getHealthyServer() {

        for (int i = 0; i < servers.length; i++) {

            int index = roundRobin.getNextServer(servers.length);
            String server = servers[index];

            if (HealthMonitor.isServerAlive(server)) {
                return server;
            }

            System.out.println(server + " is OFFLINE. Skipping...");
        }

        return null;
    }

    public static void sendResponse(
        HttpExchange exchange,
        int statusCode,
        String response,
        String contentType
    ) {

        try {

            byte[] data = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", contentType
            );

            exchange.sendResponseHeaders(statusCode, data.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }

        } catch (Exception e) {
            System.out.println("Response error: " + e.getMessage());
        }
    }

    public static void serveFrontend(
        HttpExchange exchange,
        String fileName,
        String contentType
    ) {

        try {

            Path file = frontendFolder.resolve(fileName);
            byte[] data = Files.readAllBytes(file);

            exchange.getResponseHeaders().set(
                "Content-Type", contentType
            );

            exchange.sendResponseHeaders(200, data.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }

        } catch (Exception e) {

            sendResponse(
                exchange, 500,
                "Unable to load frontend file",
                "text/plain; charset=UTF-8"
            );
        }
    }

    public static void forwardRequest(HttpExchange exchange) {

        String selectedServer = getHealthyServer();

        if (selectedServer == null) {

            sendResponse(
                exchange, 503,
                "No healthy backend servers available",
                "text/plain; charset=UTF-8"
            );

            return;
        }

        try {

            HttpRequest request =
                HttpRequest.newBuilder()
                    .uri(URI.create(selectedServer))
                    .GET()
                    .build();

            HttpResponse<String> response =
                client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
                );

            int statusCode = response.statusCode();

            if (statusCode == 200) {

                int serverIndex =
                    Arrays.asList(servers).indexOf(selectedServer);

                Statistics.recordRequest(serverIndex);
            }

            System.out.println(
                "Request forwarded to " + selectedServer
            );

            sendResponse(
                exchange, statusCode,
                response.body(),
                "text/plain; charset=UTF-8"
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            sendResponse(
                exchange, 500,
                "Request interrupted",
                "text/plain"
            );

        } catch (Exception e) {

            sendResponse(
                exchange, 502,
                "Backend server error",
                "text/plain"
            );
        }
    }

    public static void main(String[] args) throws Exception {

        HttpServer loadBalancer = HttpServer.create(
            new InetSocketAddress(8085), 0
        );

        loadBalancer.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            if (path.equals("/api/stats")) {

                String json =
                    "{"
                    + "\"totalRequests\":" + Statistics.getTotalRequests() + ","
                    + "\"serverA\":" + Statistics.getServerRequests(0) + ","
                    + "\"serverB\":" + Statistics.getServerRequests(1) + ","
                    + "\"serverC\":" + Statistics.getServerRequests(2)
                    + "}";

                sendResponse(exchange, 200, json, "application/json");
            }

            else if (path.equals("/api/health")) {

                StringBuilder json = new StringBuilder("{");

                for (int i = 0; i < servers.length; i++) {

                    boolean alive =
                        HealthMonitor.isServerAlive(servers[i]);

                    String status = alive ? "ONLINE" : "OFFLINE";

                    json.append("\"server")
                        .append((char) ('A' + i))
                        .append("\":\"")
                        .append(status)
                        .append("\"");

                    if (i < servers.length - 1) {
                        json.append(",");
                    }
                }

                json.append("}");

                sendResponse(
                    exchange, 200, json.toString(), "application/json"
                );
            }

            else if (path.equals("/api/request")) {

                forwardRequest(exchange);
            }

            else if (path.equals("/") || path.equals("/index.html")) {

                serveFrontend(
                    exchange, "index.html", "text/html; charset=UTF-8"
                );
            }

            else if (path.equals("/style.css")) {

                serveFrontend(
                    exchange, "style.css", "text/css; charset=UTF-8"
                );
            }

            else if (path.equals("/script.js")) {

                serveFrontend(
                    exchange, "script.js",
                    "application/javascript; charset=UTF-8"
                );
            }

            else {

                sendResponse(
                    exchange, 404,
                    "Endpoint not found",
                    "text/plain"
                );
            }

        });

        loadBalancer.setExecutor(
            Executors.newFixedThreadPool(10)
        );

        loadBalancer.start();

        System.out.println(
            "Load Balancer running on port 8085"
        );
    }
}
