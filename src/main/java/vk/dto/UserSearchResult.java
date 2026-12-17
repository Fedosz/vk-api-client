package vk.dto;

public record UserSearchResult(long id, String firstName, String lastName,
                               boolean isClosed, String deactivated, City city, Counters counters) {
    public record Counters(Integer friends) {}
}
