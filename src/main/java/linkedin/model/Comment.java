package linkedin.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Comment(String id, Member author, String text, Instant createdAt) {
    public Comment {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(author, "author");
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Comment text must not be blank");
        }
        text = text.trim();
        Objects.requireNonNull(createdAt, "createdAt");
    }

    public Comment(Member author, String text) {
        this(UUID.randomUUID().toString(), author, text, Instant.now());
    }
}
