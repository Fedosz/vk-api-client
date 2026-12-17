package vk.demo;

import vk.dto.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class DataGenerator {
    private static final City SARATOV = new City(125, "Саратов");
    private static final City[] CITIES = {
            SARATOV, new City(1, "Москва"), new City(2, "Санкт-Петербург"),
            new City(123, "Самара"), new City(60, "Казань"), new City(10, "Волгоград"),
            new City(99, "Пенза"), new City(158, "Уфа")
    };

    private static final String[] NAMES = {
            "Иван", "Андрей", "Антон", "Виктор", "Артём", "Михаил", "Денис", "Никита",
            "Анна", "Ирина", "Мария", "Ольга", "Алёна", "Вера", "Лиза", "Полина"
    };
    private static final String[] SURNAMES = {
            "Смирнов", "Соколов", "Козлов", "Волков", "Макаров", "Зайцев", "Орлов",
            "Лебедев", "Сергеев", "Морозов", "Белов", "Новиков", "Ильин", "Попов"
    };

    private UserSearchResult profile(long id, City city) {
        Random random = new Random(9 + id * 31);
        int name = random.nextInt(NAMES.length);
        String surname = SURNAMES[random.nextInt(SURNAMES.length)];
        if (name >= NAMES.length / 2) {
            surname += "а";
        }
        boolean closed = random.nextInt(5) == 0;
        int friends = 10 + (int) (800 * Math.pow(random.nextDouble(), 3));
        return new UserSearchResult(id, NAMES[name], surname, closed, null, city,
                new UserSearchResult.Counters(friends));
    }

    List<UserSearchResult> users(int age) {
        List<UserSearchResult> result = new ArrayList<>();
        int start = (age - 18) * 1000;
        for (int i = 1; i <= 1000; i++) {
            result.add(profile(start + i, SARATOV));
        }
        return result;
    }

    int friendsCount(long id) {
        return profile(id, SARATOV).counters().friends();
    }

    List<Friend> friends(long id) {
        Random random = new Random(id);
        List<Friend> result = new ArrayList<>();
        int count = friendsCount(id);
        for (int i = 1; i <= count; i++) {
            City city = random.nextBoolean() ? SARATOV : CITIES[random.nextInt(CITIES.length)];
            var user = profile(10000 + id * 1000 + i, city);
            result.add(new Friend(user.id(), user.firstName(), user.lastName(), city, user.isClosed(), null));
        }
        return result;
    }

    List<Group> groups(long id) {
        Random random = new Random(id);
        String[] topics = {"Афиша", "Городские новости", "Футбол", "Велоклуб", "Куда сходить"};
        List<Group> result = new ArrayList<>();
        for (String topic : topics) {
            for (City city : CITIES) {
                String name = topic + " | " + city.title();
                int members = 50 + (int) (250000 * Math.pow(random.nextDouble(), 3));
                result.add(new Group(result.size() + 1, name, city, members));
            }
        }
        return result;
    }

    List<Post> wall(long id) {
        Random random = new Random(id);
        String[] types = {"post", "copy", "reply", "postpone", "suggest"};
        String[] places = {"на набережной", "у консерватории", "в городском парке", "на Соколовой горе",
                "на проспекте Столыпина", "у моста", "в Липках", "на пляже", "в центре", "у фонтана"};
        String[] texts = {"Закат %s. Самое время для фотографий.", "Кто сегодня гуляет %s?",
                "В субботу встречаемся %s, берите велосипеды!", "Снял короткое видео %s.",
                "Нашёл уютное кафе %s. Советую попробовать пироги.", "Утро %s после дождя.",
                "Вечером %s играет живая музыка.", "Пробежка %s. Сегодня получилось пять километров.",
                "Кто знает, что за выставка %s?", "Фото с воскресной прогулки %s."};
        List<Post> posts = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            String text = texts[i / places.length].formatted(places[i % places.length]);
            String type = random.nextInt(10) < 7 ? "post" : types[random.nextInt(types.length)];
            posts.add(new Post(100 - i, text, type, new Post.Counter(random.nextInt(300)),
                    new Post.Counter(random.nextInt(30)), new Post.Counter(random.nextInt(55))));
        }
        return posts;
    }
}
