package vk.dto;

import java.util.List;

public record GroupsResponse(int count, List<Group> items) {}
