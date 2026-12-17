package vk.service;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.GsonBuilder;
import vk.dto.City;
import vk.dto.Friend;
import vk.dto.Group;
import vk.dto.UserSearchResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Export {
    private record Report(String source, UserSearchResult user, Statistics statistics, String generatedAt) {}

    public static void save(UserSearchResult user, Statistics stats, List<Friend> friends,
                            List<Group> groups, Map<Long, Integer> counts) throws IOException {
        Path dir = Files.createDirectories(Path.of("exports"));
        LocalDateTime now = LocalDateTime.now().withNano(0);
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String suffix = user.id() + "_" + timestamp;

        var gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();

        Report report = new Report("synthetic", user, stats, now.toString());
        Files.writeString(dir.resolve("statistics_" + suffix + ".json"), gson.toJson(report));
        Files.write(dir.resolve("friends_" + suffix + ".csv"), friendRows(friends, counts));
        if (groups != null) {
            Files.write(dir.resolve("groups_" + suffix + ".csv"), groupRows(groups));
        }
    }

    private static List<String> friendRows(List<Friend> friends, Map<Long, Integer> counts) {
        List<String> rows = new ArrayList<>();
        rows.add("ID,FirstName,LastName,City,FriendsCount");
        for (Friend friend : friends) {
            String count = Objects.toString(counts.get(friend.id()), "");
            rows.add(String.join(",", String.valueOf(friend.id()), csv(friend.firstName()),
                    csv(friend.lastName()), city(friend.city()), count));
        }
        return rows;
    }

    private static List<String> groupRows(List<Group> groups) {
        List<String> rows = new ArrayList<>();
        rows.add("ID,Name,City,MembersCount");
        for (Group group : groups) {
            String count = Objects.toString(group.membersCount(), "");
            rows.add(String.join(",", String.valueOf(group.id()), csv(group.name()), city(group.city()), count));
        }
        return rows;
    }

    private static String city(City city) {
        return city == null ? "" : csv(city.title());
    }

    private static String csv(String text) {
        if (text == null) {
            return "";
        }
        if (text.matches("(?s)^[=+@-].*")) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
