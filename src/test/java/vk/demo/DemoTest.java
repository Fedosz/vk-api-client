package vk.demo;

import org.junit.jupiter.api.Test;
import vk.api.VkApi;
import vk.dto.Friend;
import vk.dto.UserSearchResult;
import vk.service.UserService;

import java.util.ArrayList;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class DemoTest {
    @Test
    void sampleHas5000DifferentUsers() {
        var generator = new DataGenerator();
        var users = new ArrayList<UserSearchResult>();
        for (int age = 18; age <= 22; age++) {
            users.addAll(generator.users(age));
        }
        assertEquals(5000, users.stream().map(UserSearchResult::id).distinct().count());
        assertTrue(users.stream().allMatch(u -> u.city().title().equals("Саратов")));
        assertTrue(users.stream().anyMatch(UserSearchResult::isClosed));
    }

    @Test
    void clientReadsGeneratedData() throws Exception {
        try (var server = new DemoServer()) {
            VkApi api = new VkApi(server.port());
            var generator = new DataGenerator();
            var users = new ArrayList<UserSearchResult>();
            for (int age = 18; age <= 22; age++) {
                users.addAll(generator.users(age));
            }
            var best = users.stream().filter(u -> !u.isClosed())
                    .max(Comparator.comparingInt(u -> u.counters().friends())).orElseThrow();
            var user = new UserService(api).findUser();
            assertEquals(best, user);

            var friends = api.getFriends(user.id());
            assertEquals(user.counters().friends(), friends.size());
            assertEquals(friends.size(), friends.stream().map(Friend::id).distinct().count());
            assertEquals(generator.friendsCount(friends.get(0).id()), api.friendsCount(friends.get(0).id()));
            assertEquals(40, api.getGroups(user.id()).size());
            assertEquals(100, api.getWall(user.id()).size());
        }
    }
}
