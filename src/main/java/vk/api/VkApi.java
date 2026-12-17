package vk.api;

import com.google.gson.*;
import vk.dto.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static java.nio.charset.StandardCharsets.UTF_8;

public class VkApi {
    private static final int SARATOV_ID = 125;
    private static final Logger log = Logger.getLogger("VkApi");
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
    private final String baseUrl;

    public VkApi(int port) {
        baseUrl = "http://127.0.0.1:" + port + "/method/";
    }

    private JsonObject request(String method, String params) throws IOException, InterruptedException {
        URI uri = URI.create(baseUrl + method + "?" + params);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).GET().build();
        long start = System.nanoTime();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString(UTF_8));
        } catch (IOException e) {
            log.severe("GET " + request.uri() + " " + e.getMessage());
            throw e;
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        log.info("GET " + request.uri() + " HTTP " + response.statusCode() + " (" + ms
                + " ms, " + response.body().length() + " chars)");

        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode() + " при вызове " + request.uri());
        }
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        if (json.has("error")) {
            JsonObject error = json.getAsJsonObject("error");
            String message = method + " [" + error.get("error_code") + "] " + error.get("error_msg").getAsString();
            log.warning(message);
            throw new IOException(message);
        }
        return json.getAsJsonObject("response");
    }

    public List<UserSearchResult> searchUsers(int age) throws IOException, InterruptedException {
        String params = "city=" + SARATOV_ID + "&count=1000&fields=city,counters"
                + "&age_from=" + age + "&age_to=" + age;
        JsonObject json = request("users.search", params);
        return gson.fromJson(json, UserSearchResponse.class).items();
    }

    public Integer friendsCount(long id) throws IOException, InterruptedException {
        JsonObject json = request("friends.get", "user_id=" + id + "&count=1");
        return json.get("count").getAsInt();
    }

    public List<Friend> getFriends(long id) throws IOException, InterruptedException {
        List<Friend> friends = new ArrayList<>();
        while (true) {
            JsonObject json = request("friends.get", "user_id=" + id
                    + "&fields=city&count=1000&offset=" + friends.size());
            FriendsResponse page = gson.fromJson(json, FriendsResponse.class);
            friends.addAll(page.items());
            if (page.items().isEmpty() || friends.size() >= page.count()) {
                return friends;
            }
        }
    }

    public List<Group> getGroups(long id) throws IOException, InterruptedException {
        List<Group> groups = new ArrayList<>();
        while (true) {
            JsonObject json = request("groups.get", "user_id=" + id
                    + "&extended=1&fields=members_count,city&count=1000&offset=" + groups.size());
            GroupsResponse page = gson.fromJson(json, GroupsResponse.class);
            groups.addAll(page.items());
            if (page.items().isEmpty() || groups.size() >= page.count()) {
                return groups;
            }
        }
    }

    public List<Post> getWall(long id) throws IOException, InterruptedException {
        JsonObject json = request("wall.get", "owner_id=" + id + "&count=100");
        return gson.fromJson(json, WallResponse.class).items();
    }
}
