package linkedin.observer;

import linkedin.model.PostActivity;

@FunctionalInterface
public interface PostActivityObserver {
    void onActivity(PostActivity activity);
}
