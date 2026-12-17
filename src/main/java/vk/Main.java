package vk;

import vk.api.VkApi;
import vk.demo.DemoServer;
import vk.dto.*;
import vk.service.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.*;

public class Main {
    private static final Logger logger = Logger.getLogger("VkApi");

    public static void main(String[] args) {
        try (DemoServer server = new DemoServer()) {
            setupLog();
            run(new VkApi(server.port()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Работа прервана");
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        } finally {
            for (Handler handler : logger.getHandlers()) {
                handler.close();
                logger.removeHandler(handler);
            }
        }
    }

    private static void run(VkApi api) throws IOException, InterruptedException {
        UserService service = new UserService(api);

        System.out.println("Саратов, 5000 синтетических профилей");
        var user = service.findUser();
        System.out.println("Собираю статистику для id" + user.id());
        var friends = api.getFriends(user.id());
        var groups = api.getGroups(user.id());
        var posts = api.getWall(user.id());
        var counts = service.friendCounts(friends);

        var stats = new Statistics(Statistics.friends(friends, counts),
                Statistics.groups(groups), Statistics.posts(posts));
        print(user, stats);
        Export.save(user, stats, friends, groups, counts);
        System.out.println("Результаты сохранены в exports");
    }

    private static void print(UserSearchResult user, Statistics stats) {
        System.out.printf("%n=== %s %s (id%d) ===%n", user.firstName(), user.lastName(), user.id());
        printFriends(stats.friends());
        printGroups(stats.groups());
        printPosts(stats.posts());
    }

    private static void printFriends(Statistics.Friends friends) {
        System.out.printf("%n[ДРУЗЬЯ]%nВсего: %d, закрытых: %.1f%%%n", friends.total(), friends.closedPercent());
        System.out.println("Топ-5 городов:");
        for (var city : friends.topCities()) {
            System.out.printf("%s: %d (%.1f%%)%n", city.city(), city.count(), city.percent());
        }
        System.out.println("Среднее число друзей у первых 50: " + average(friends.averageFriendsFirst50())
                + " (доступно: " + friends.availableInFirst50() + ")");
    }

    private static void printGroups(Statistics.Groups groups) {
        System.out.println("\n[ГРУППЫ]");
        if (groups == null) {
            System.out.println("Нет доступа к группам");
        } else {
            System.out.println("Всего: " + groups.total() + ", средний размер: " + average(groups.averageSize()));
            if (groups.largest() != null) {
                System.out.println("Самая маленькая: " + groupInfo(groups.smallest()));
                System.out.println("Самая большая: " + groupInfo(groups.largest()));
                System.out.println("Топ-10 групп:");
                groups.topGroups().forEach(group -> System.out.println(groupInfo(group)));
            }
        }
    }

    private static void printPosts(Statistics.Posts posts) {
        System.out.println("\n[ПОСТЫ]");
        if (posts == null) {
            System.out.println("Нет доступа к стене");
        } else {
            System.out.printf("Всего: %d, средняя активность: %.1f%n", posts.total(), posts.averageActivity());
            System.out.printf("Средняя длина текста: %.1f%n", posts.averageTextLength());
            System.out.println("Типы постов: " + posts.types());
            System.out.println("Топ-3 поста:");
            for (var post : posts.topPosts()) {
                String text = post.text() == null ? "" : post.text().replaceAll("\\s+", " ");
                System.out.printf("№%d (активность %d) %.80s%n", post.id(), post.activity(), text);
            }
        }
    }

    private static String groupInfo(Group group) {
        return group.name() + " — " + group.membersCount();
    }

    private static String average(Double value) {
        return value == null ? "нет данных" : String.format("%.1f", value);
    }

    private static void setupLog() throws IOException {
        Files.createDirectories(Path.of("logs"));
        FileHandler file = new FileHandler("logs/vk-api-client.log", true);
        file.setEncoding("UTF-8");
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "[%1$tF %1$tT] [%4$s] [%3$s] - %5$s%n");
        file.setFormatter(new SimpleFormatter());
        logger.setUseParentHandlers(false);
        logger.addHandler(file);
    }
}
