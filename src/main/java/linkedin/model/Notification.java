package linkedin.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Notification {
    private final String id = UUID.randomUUID().toString();
    private final Member recipient;
    private final Member actor;
    private final NotificationType type;
    private final String message;
    private final Instant createdAt = Instant.now();
    private volatile boolean read;

    public Notification(Member recipient, Member actor, NotificationType type, String message) {
        this.recipient = Objects.requireNonNull(recipient, "recipient");
        this.actor = Objects.requireNonNull(actor, "actor");
        this.type = Objects.requireNonNull(type, "type");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Notification message must not be blank");
        }
        this.message = message.trim();
    }

    public void markRead() {
        read = true;
    }

    public String id() { return id; }
    public Member recipient() { return recipient; }
    public Member actor() { return actor; }
    public NotificationType type() { return type; }
    public String message() { return message; }
    public Instant createdAt() { return createdAt; }
    public boolean isRead() { return read; }
}
