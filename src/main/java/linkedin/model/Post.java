package linkedin.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import linkedin.observer.PostActivityObserver;

public final class Post {
    private final String id = UUID.randomUUID().toString();
    private final Member author;
    private final String text;
    private final Instant createdAt = Instant.now();
    private final CopyOnWriteArrayList<Comment> comments = new CopyOnWriteArrayList<>();
    private final java.util.Set<String> likedBy = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final CopyOnWriteArrayList<PostActivityObserver> observers = new CopyOnWriteArrayList<>();

    public Post(Member author, String text) {
        this.author = Objects.requireNonNull(author, "author");
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Post text must not be blank");
        }
        this.text = text.trim();
    }

    public boolean like(Member member) {
        Member actor = Objects.requireNonNull(member, "member");
        if (!likedBy.add(actor.id())) {
            return false;
        }
        notifyObservers(actor, PostActivity.ActivityType.LIKE);
        return true;
    }

    public boolean unlike(Member member) {
        return likedBy.remove(Objects.requireNonNull(member, "member").id());
    }

    public void addComment(Comment comment) {
        Comment added = Objects.requireNonNull(comment, "comment");
        comments.add(added);
        notifyObservers(added.author(), PostActivity.ActivityType.COMMENT);
    }

    public void addObserver(PostActivityObserver observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer, "observer"));
    }

    public void removeObserver(PostActivityObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(Member actor, PostActivity.ActivityType type) {
        PostActivity activity = new PostActivity(this, actor, type, Instant.now());
        observers.forEach(observer -> observer.onActivity(activity));
    }

    public String id() { return id; }
    public Member author() { return author; }
    public String text() { return text; }
    public Instant createdAt() { return createdAt; }
    public int likeCount() { return likedBy.size(); }
    public boolean isLikedBy(Member member) { return likedBy.contains(member.id()); }
    public java.util.List<Comment> comments() { return java.util.List.copyOf(comments); }
}
