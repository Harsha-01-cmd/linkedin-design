package linkedin.service;

import linkedin.model.Connection;
import linkedin.model.ConnectionInvitation;
import linkedin.model.ConnectionStatus;
import linkedin.model.Member;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class ConnectionService {
    private final Map<String, ConnectionInvitation> invitations = new ConcurrentHashMap<>();
    private final Map<String, Connection> accepted = new ConcurrentHashMap<>();

    public synchronized ConnectionInvitation sendRequest(Member sender, Member recipient) {
        Objects.requireNonNull(sender, "sender");
        Objects.requireNonNull(recipient, "recipient");
        if (areConnected(sender, recipient)) {
            throw new IllegalStateException("Members are already connected");
        }
        boolean pendingPair = invitations.values().stream()
                .anyMatch(invitation -> invitation.status() == ConnectionStatus.PENDING
                        && samePair(invitation.sender(), invitation.recipient(), sender, recipient));
        if (pendingPair) {
            throw new IllegalStateException("A pending invitation already exists for these members");
        }
        ConnectionInvitation invitation = new ConnectionInvitation(sender, recipient);
        invitations.put(invitation.id(), invitation);
        return invitation;
    }

    public synchronized Connection accept(String invitationId, Member actor) {
        ConnectionInvitation invitation = requireInvitation(invitationId);
        invitation.accept(Objects.requireNonNull(actor, "actor"));
        Connection connection = new Connection(invitation.sender(), invitation.recipient(), Instant.now());
        accepted.put(pairKey(connection.first(), connection.second()), connection);
        return connection;
    }

    public void reject(String invitationId, Member actor) {
        requireInvitation(invitationId).reject(Objects.requireNonNull(actor, "actor"));
    }

    public void cancel(String invitationId, Member actor) {
        requireInvitation(invitationId).cancel(Objects.requireNonNull(actor, "actor"));
    }

    public boolean areConnected(Member first, Member second) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        return accepted.containsKey(pairKey(first, second));
    }

    public boolean removeConnection(Member first, Member second) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        return accepted.remove(pairKey(first, second)) != null;
    }

    public List<Member> connectionsOf(Member member) {
        Objects.requireNonNull(member, "member");
        return accepted.values().stream()
                .filter(connection -> connection.includes(member))
                .map(connection -> connection.other(member))
                .toList();
    }

    public List<ConnectionInvitation> pendingFor(Member recipient) {
        Objects.requireNonNull(recipient, "recipient");
        return invitations.values().stream()
                .filter(invitation -> invitation.recipient().equals(recipient))
                .filter(invitation -> invitation.status() == ConnectionStatus.PENDING)
                .toList();
    }

    public ConnectionInvitation getInvitation(String id) {
        return requireInvitation(id);
    }

    private ConnectionInvitation requireInvitation(String id) {
        ConnectionInvitation invitation = invitations.get(Objects.requireNonNull(id, "invitationId"));
        if (invitation == null) {
            throw new IllegalArgumentException("Invitation not found: " + id);
        }
        return invitation;
    }

    private static boolean samePair(Member a1, Member b1, Member a2, Member b2) {
        return (a1.equals(a2) && b1.equals(b2)) || (a1.equals(b2) && b1.equals(a2));
    }

    private static String pairKey(Member first, Member second) {
        return first.id().compareTo(second.id()) < 0
                ? first.id() + ":" + second.id()
                : second.id() + ":" + first.id();
    }
}
