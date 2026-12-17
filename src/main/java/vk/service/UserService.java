package vk.service;

import vk.api.VkApi;
import vk.dto.Friend;
import vk.dto.UserSearchResult;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserService {
    private static final int SAMPLE_SIZE = 5000;

    private final VkApi api;
    private final Map<Long, Integer> counts = new HashMap<>();

    public UserService(VkApi api) {
        this.api = api;
    }

    private List<UserSearchResult> loadUsers() throws IOException, InterruptedException {
        Map<Long, UserSearchResult> users = new LinkedHashMap<>();

        for (int age = 18; age <= 80; age++) {
            for (var user : api.searchUsers(age)) {
                if (user.city() == null || !"Саратов".equals(user.city().title())) {
                    continue;
                }
                users.put(user.id(), user);
                if (users.size() == SAMPLE_SIZE) {
                    return List.copyOf(users.values());
                }
            }
        }
        throw new IOException("В Саратове найдено только " + users.size() + " профилей");
    }

    public UserSearchResult findUser() throws IOException, InterruptedException {
        UserSearchResult best = null;
        int maxFriends = -1;
        int checked = 0;

        for (var user : loadUsers()) {
            showProgress(++checked, SAMPLE_SIZE);
            if (user.isClosed() || user.deactivated() != null) {
                continue;
            }

            Integer count = user.counters() == null ? null : user.counters().friends();
            if (count == null) {
                count = api.friendsCount(user.id());
            }
            if (count == null) {
                continue;
            }

            counts.put(user.id(), count);
            if (count > maxFriends) {
                maxFriends = count;
                best = user;
            }
        }
        if (best == null) {
            throw new IOException("Нет открытых профилей с доступным списком друзей");
        }
        return best;
    }

    public Map<Long, Integer> friendCounts(List<Friend> friends) throws IOException, InterruptedException {
        int checked = 0;
        for (Friend friend : friends) {
            showProgress(++checked, friends.size());
            if (friend.isClosed() || friend.deactivated() != null || counts.containsKey(friend.id())) {
                continue;
            }
            counts.put(friend.id(), api.friendsCount(friend.id()));
        }
        return counts;
    }

    private void showProgress(int checked, int total) {
        if (checked % 250 == 0) {
            System.out.printf("Проверено профилей: %d из %d%n", checked, total);
        }
    }
}
