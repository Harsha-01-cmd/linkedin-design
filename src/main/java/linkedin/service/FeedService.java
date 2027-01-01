package linkedin.service;

import linkedin.feed.FeedSortStrategy;
import linkedin.model.Member;
import linkedin.model.Post;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class FeedService {
    private final ConnectionService connections;
    private final PostService posts;

    public FeedService(ConnectionService connections, PostService posts) {
        this.connections = Objects.requireNonNull(connections, "connections");
        this.posts = Objects.requireNonNull(posts, "posts");
    }

    public List<Post> pageFor(Member member, FeedSortStrategy sort, int offset, int limit) {
        Objects.requireNonNull(member, "member");
        Objects.requireNonNull(sort, "sort");
        if (offset < 0 || limit < 1) {
            throw new IllegalArgumentException("Feed offset must be non-negative and limit must be positive");
        }

        List<Member> authors = new ArrayList<>(connections.connectionsOf(member));
        authors.add(member);
        return posts.authoredByAny(authors).stream()
                .sorted(sort.comparator())
                .skip(offset)
                .limit(limit)
                .toList();
    }
}
