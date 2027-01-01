package linkedin.model;

import java.time.Instant;
import java.util.Objects;

public record PostActivity(Post post, Member actor, ActivityType type, Instant occurredAt) {
    public PostActivity {
        Objects.requireNonNull(post, "post");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(occurredAt, "occurredAt");
    }

    public enum ActivityType {
        LIKE,
        COMMENT
    }
}
