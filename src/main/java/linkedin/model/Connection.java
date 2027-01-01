package linkedin.model;

import java.time.Instant;
import java.util.Objects;

public record Connection(Member first, Member second, Instant connectedAt) {
    public Connection {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        Objects.requireNonNull(connectedAt, "connectedAt");
        if (first.equals(second)) {
            throw new IllegalArgumentException("A member cannot connect to themselves");
        }
    }

    public boolean includes(Member member) {
        return first.equals(member) || second.equals(member);
    }

    public Member other(Member member) {
        if (first.equals(member)) return second;
        if (second.equals(member)) return first;
        throw new IllegalArgumentException("Member is not part of this connection");
    }
}
