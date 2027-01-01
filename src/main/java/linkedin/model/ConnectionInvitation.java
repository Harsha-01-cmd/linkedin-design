package linkedin.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class ConnectionInvitation {
    private final String id = UUID.randomUUID().toString();
    private final Member sender;
    private final Member recipient;
    private final Instant createdAt = Instant.now();
    private volatile ConnectionStatus status = ConnectionStatus.PENDING;

    public ConnectionInvitation(Member sender, Member recipient) {
        this.sender = Objects.requireNonNull(sender, "sender");
        this.recipient = Objects.requireNonNull(recipient, "recipient");
        if (sender.equals(recipient)) {
            throw new IllegalArgumentException("A member cannot invite themselves");
        }
    }

    public synchronized void accept(Member actor) {
        requireRecipient(actor);
        transition(ConnectionStatus.ACCEPTED);
    }

    public synchronized void reject(Member actor) {
        requireRecipient(actor);
        transition(ConnectionStatus.REJECTED);
    }

    public synchronized void cancel(Member actor) {
        if (!sender.equals(actor)) {
            throw new IllegalArgumentException("Only the sender can cancel an invitation");
        }
        transition(ConnectionStatus.CANCELED);
    }

    private void requireRecipient(Member actor) {
        if (!recipient.equals(actor)) {
            throw new IllegalArgumentException("Only the recipient can respond to an invitation");
        }
    }

    private void transition(ConnectionStatus next) {
        if (status != ConnectionStatus.PENDING) {
            throw new IllegalStateException("Invitation is no longer pending");
        }
        status = next;
    }

    public String id() { return id; }
    public Member sender() { return sender; }
    public Member recipient() { return recipient; }
    public Instant createdAt() { return createdAt; }
    public ConnectionStatus status() { return status; }
}
