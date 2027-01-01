package linkedin.feed;

import linkedin.model.Post;

import java.util.Comparator;

public final class NewestFirst implements FeedSortStrategy {
    @Override
    public Comparator<Post> comparator() {
        return Comparator.comparing(Post::createdAt).reversed();
    }
}
