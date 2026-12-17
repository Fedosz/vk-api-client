package vk.dto;

public record Post(long id, String text, String postType, Counter likes,
                   Counter reposts, Counter comments) {
    public record Counter(int count) {}

    private int count(Counter counter) {
        return counter == null ? 0 : counter.count();
    }

    public int activity() {
        return count(likes) + count(reposts) + count(comments);
    }
}
