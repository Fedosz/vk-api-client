package vk.service;

import vk.dto.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static java.util.stream.Collectors.*;

public record Statistics(Friends friends, Groups groups, Posts posts) {
    public record CityStat(String city, long count, double percent) {}
    public record Friends(int total, List<CityStat> topCities, double closedPercent,
                          Double averageFriendsFirst50, int availableInFirst50) {}
    public record Groups(int total, List<Group> topGroups, Double averageSize,
                         Group smallest, Group largest) {}
    public record PopularPost(long id, String text, int activity) {}
    public record Posts(int total, double averageActivity, List<PopularPost> topPosts,
                        double averageTextLength, Map<String, Long> types) {}

    public static Friends friends(List<Friend> friends, Map<Long, Integer> counts) {
        int total = friends.size();
        long closed = friends.stream().filter(Friend::isClosed).count();
        var cities = friends.stream()
                .filter(f -> f.city() != null && f.city().title() != null)
                .collect(groupingBy(f -> f.city().title(), counting()));

        var top = cities.entrySet().stream()
                .map(e -> new CityStat(e.getKey(), e.getValue(), 100.0 * e.getValue() / total))
                .sorted(Comparator.comparingLong(CityStat::count).reversed().thenComparing(CityStat::city))
                .limit(5)
                .toList();

        var first = friends.stream()
                .limit(50)
                .map(f -> counts.get(f.id()))
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue).summaryStatistics();
        return new Friends(total, top, total == 0 ? 0 : 100.0 * closed / total,
                first.getCount() == 0 ? null : first.getAverage(), (int) first.getCount());
    }

    public static Groups groups(List<Group> groups) {
        if (groups == null) {
            return null;
        }
        var sorted = groups.stream().filter(g -> g.membersCount() != null)
                .sorted(Comparator.comparing(Group::membersCount).reversed()).toList();
        if (sorted.isEmpty()) {
            return new Groups(groups.size(), List.of(), null, null, null);
        }

        double avg = sorted.stream().mapToInt(Group::membersCount).average().orElse(0);
        return new Groups(groups.size(), sorted.stream().limit(10).toList(), avg,
                sorted.get(sorted.size() - 1), sorted.get(0));
    }

    public static Posts posts(List<Post> posts) {
        if (posts == null) {
            return null;
        }
        var recent = posts.stream().limit(100).toList();
        var top = recent.stream()
                .sorted(Comparator.comparingInt(Post::activity).reversed())
                .limit(3)
                .map(p -> new PopularPost(p.id(), p.text(), p.activity()))
                .toList();
        double avg = recent.stream().mapToInt(Post::activity).average().orElse(0);
        double length = recent.stream().mapToInt(p -> p.text() == null ? 0 : p.text().length())
                .average().orElse(0);
        var types = recent.stream().collect(groupingBy(
                p -> p.postType() == null ? "unknown" : p.postType(), counting()));
        return new Posts(recent.size(), avg, top, length, types);
    }
}
