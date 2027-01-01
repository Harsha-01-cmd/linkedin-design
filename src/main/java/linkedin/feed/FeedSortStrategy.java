package linkedin.feed;

import linkedin.model.Post;

import java.util.Comparator;

@FunctionalInterface
public interface FeedSortStrategy {
    Comparator<Post> comparator();
}
