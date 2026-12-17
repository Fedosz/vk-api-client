package vk;

import org.junit.jupiter.api.Test;
import vk.dto.*;
import vk.service.Statistics;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsTest {
    @Test
    void friendsWithHiddenCity() {
        City city = new City(125, "Саратов");
        var friends = List.of(new Friend(1, "Иван", "Иванов", city, false, null),
                new Friend(2, "Анна", "Петрова", null, true, null));

        var result = Statistics.friends(friends, Map.of(1L, 80));
        assertEquals(2, result.total());
        assertEquals(50, result.closedPercent());
        assertEquals("Саратов", result.topCities().get(0).city());
        assertEquals(50, result.topCities().get(0).percent());
        assertEquals(80.0, result.averageFriendsFirst50());
    }

    @Test
    void onlyFirst50Friends() {
        var friends = IntStream.rangeClosed(1, 51)
                .mapToObj(i -> new Friend(i, "Имя", "Фамилия", null, false, null)).toList();
        var result = Statistics.friends(friends, Map.of(1L, 10, 50L, 30, 51L, 500));
        assertEquals(2, result.availableInFirst50());
        assertEquals(20.0, result.averageFriendsFirst50());
    }

    @Test
    void groupsBySize() {
        var groups = IntStream.rangeClosed(1, 11)
                .mapToObj(i -> new Group(i, "Группа " + i, null, i * 10)).toList();
        var result = Statistics.groups(groups);
        assertEquals(10, result.topGroups().size());
        assertEquals(110, result.largest().membersCount());
        assertEquals(10, result.smallest().membersCount());
        assertEquals(60.0, result.averageSize());
    }

    @Test
    void postActivity() {
        var first = new Post(1, "АБ", "post", null, null, null);
        var second = new Post(2, "Тест", "copy", new Post.Counter(10),
                new Post.Counter(2), new Post.Counter(4));
        var result = Statistics.posts(List.of(first, second));
        assertEquals(8, result.averageActivity());
        assertEquals(3, result.averageTextLength());
        assertEquals(2, result.topPosts().get(0).id());
        assertEquals(Map.of("post", 1L, "copy", 1L), result.types());
    }

    @Test
    void emptyAndPrivateData() {
        assertTrue(Statistics.friends(List.of(), Map.of()).topCities().isEmpty());
        assertNull(Statistics.groups(List.of()).smallest());
        assertEquals(0, Statistics.posts(List.of()).averageActivity());
        assertNull(Statistics.groups(null));
        assertNull(Statistics.posts(null));
    }
}
