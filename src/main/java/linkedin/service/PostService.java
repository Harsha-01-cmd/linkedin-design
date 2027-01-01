package linkedin.service;

import linkedin.model.Comment;
import linkedin.model.Member;
import linkedin.model.Post;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class PostService {
    private final Map<String, Post> posts = new ConcurrentHashMap<>();
    private final NotificationService notifications;

    public PostService(NotificationService notifications) {
        this.notifications = Objects.requireNonNull(notifications, "notifications");
    }

    public Post publish(Member author, String text) {
        Post post = new Post(author, text);
        post.addObserver(notifications);
        posts.put(post.id(), post);
        return post;
    }

    public boolean like(String postId, Member actor) {
        return requirePost(postId).like(Objects.requireNonNull(actor, "actor"));
    }

    public boolean unlike(String postId, Member actor) {
        return requirePost(postId).unlike(Objects.requireNonNull(actor, "actor"));
    }

    public Comment comment(String postId, Member actor, String text) {
        Comment comment = new Comment(actor, text);
        requirePost(postId).addComment(comment);
        return comment;
    }

    public Post get(String postId) {
        return requirePost(postId);
    }

    public List<Post> authoredBy(Member member) {
        Objects.requireNonNull(member, "member");
        return posts.values().stream().filter(post -> post.author().equals(member)).toList();
    }

    public List<Post> authoredByAny(Collection<Member> members) {
        Objects.requireNonNull(members, "members");
        var authorIds = members.stream().map(Member::id).collect(java.util.stream.Collectors.toSet());
        return posts.values().stream().filter(post -> authorIds.contains(post.author().id())).toList();
    }

    private Post requirePost(String postId) {
        Post post = posts.get(Objects.requireNonNull(postId, "postId"));
        if (post == null) {
            throw new IllegalArgumentException("Post not found: " + postId);
        }
        return post;
    }
}
