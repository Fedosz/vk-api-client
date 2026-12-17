package vk.dto;

public record Friend(long id, String firstName, String lastName, City city,
                     boolean isClosed, String deactivated) {}
