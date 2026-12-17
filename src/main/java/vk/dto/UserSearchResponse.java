package vk.dto;

import java.util.List;

public record UserSearchResponse(int count, List<UserSearchResult> items) {}
