package linkedin.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Post {
    private final String id = UUID.randomUUID().toString();
    private final Member author;
    private final String text;
    private final Instant createdAt = Instant.now();
    private final CopyOnWriteArrayList<Comment> comments = new CopyOnWriteArrayList<>();
    private final java.util.Set<String> likedBy = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public Post(Member author, String text) {
        this.author = Objects.requireNonNull(author, "author");
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Post text must not be blank");
        }
        this.text = text.trim();
    }

    public boolean like(Member member) {
        return likedBy.add(Objects.requireNonNull(member, "member").id());
    }

    public boolean unlike(Member member) {
        return likedBy.remove(Objects.requireNonNull(member, "member").id());
    }

    public void addComment(Comment comment) {
        comments.add(Objects.requireNonNull(comment, "comment"));
    }

    public String id() { return id; }
    public Member author() { return author; }
    public String text() { return text; }
    public Instant createdAt() { return createdAt; }
    public int likeCount() { return likedBy.size(); }
    public boolean isLikedBy(Member member) { return likedBy.contains(member.id()); }
    public java.util.List<Comment> comments() { return java.util.List.copyOf(comments); }
}
