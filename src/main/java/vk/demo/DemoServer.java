package vk.demo;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

public class DemoServer implements AutoCloseable {
    private final HttpServer server;
    private final DataGenerator data = new DataGenerator();
    private final Gson gson = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();

    public DemoServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/method/", this::handle);
        server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String method = exchange.getRequestURI().getPath().substring("/method/".length());
            Map<String, String> params = new HashMap<>();
            for (String pair : exchange.getRequestURI().getQuery().split("&")) {
                String[] parts = pair.split("=", 2);
                params.put(parts[0], parts[1]);
            }
            byte[] body = gson.toJson(response(method, params)).getBytes(UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Connection", "close");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
        }
    }

    private Object response(String method, Map<String, String> params) {
        long id = Long.parseLong(params.getOrDefault("user_id", params.getOrDefault("owner_id", "0")));
        int count = Integer.parseInt(params.get("count"));
        int offset = Integer.parseInt(params.getOrDefault("offset", "0"));

        if (method.equals("friends.get") && count == 1) {
            return Map.of("response", Map.of("count", data.friendsCount(id), "items", List.of(1)));
        }
        List<?> items = switch (method) {
            case "users.search" -> data.users(Integer.parseInt(params.get("age_from")));
            case "friends.get" -> data.friends(id);
            case "groups.get" -> data.groups(id);
            case "wall.get" -> data.wall(id);
            default -> throw new IllegalArgumentException(method);
        };
        var page = items.stream().skip(offset).limit(count).toList();
        return Map.of("response", Map.of("count", items.size(), "items", page));
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
