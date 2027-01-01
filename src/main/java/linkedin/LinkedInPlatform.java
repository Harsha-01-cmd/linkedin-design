package linkedin;

import linkedin.feed.FeedSortStrategy;
import linkedin.model.Connection;
import linkedin.model.ConnectionInvitation;
import linkedin.model.Member;
import linkedin.model.Notification;
import linkedin.model.NotificationType;
import linkedin.model.Post;
import linkedin.service.ConnectionService;
import linkedin.service.FeedService;
import linkedin.service.MemberDirectory;
import linkedin.service.NotificationService;
import linkedin.service.PostService;
import linkedin.feed.NewestFirst;

import java.util.List;

public final class LinkedInPlatform {
    private final MemberDirectory members = new MemberDirectory();
    private final ConnectionService connections = new ConnectionService();
    private final NotificationService notifications = new NotificationService();
    private final PostService posts = new PostService(notifications);
    private final FeedService feeds = new FeedService(connections, posts);

    public Member register(String name, String email) {
        return members.register(name, email);
    }

    public Member member(String memberId) {
        return members.get(memberId);
    }

    public ConnectionInvitation requestConnection(String senderId, String recipientId) {
        Member sender = members.get(senderId);
        Member recipient = members.get(recipientId);
        ConnectionInvitation invitation = connections.sendRequest(sender, recipient);
        notifications.notify(recipient, sender, NotificationType.CONNECTION_REQUEST,
                sender.name() + " sent you a connection invitation");
        return invitation;
    }

    public Connection acceptConnection(String invitationId, String recipientId) {
        Member recipient = members.get(recipientId);
        ConnectionInvitation invitation = connections.getInvitation(invitationId);
        Connection connection = connections.accept(invitationId, recipient);
        notifications.notify(invitation.sender(), recipient, NotificationType.CONNECTION_ACCEPTED,
                recipient.name() + " accepted your connection invitation");
        return connection;
    }

    public void rejectConnection(String invitationId, String recipientId) {
        connections.reject(invitationId, members.get(recipientId));
    }

    public void cancelConnectionRequest(String invitationId, String senderId) {
        connections.cancel(invitationId, members.get(senderId));
    }

    public Post publishPost(String authorId, String text) {
        return posts.publish(members.get(authorId), text);
    }

    public boolean likePost(String postId, String memberId) {
        return posts.like(postId, members.get(memberId));
    }

    public boolean unlikePost(String postId, String memberId) {
        return posts.unlike(postId, members.get(memberId));
    }

    public void commentOnPost(String postId, String memberId, String text) {
        posts.comment(postId, members.get(memberId), text);
    }

    public List<Post> feed(String memberId) {
        return feed(memberId, new NewestFirst(), 0, 20);
    }

    public List<Post> feed(String memberId, FeedSortStrategy sort, int offset, int limit) {
        return feeds.pageFor(members.get(memberId), sort, offset, limit);
    }

    public List<Member> searchMembers(String query) {
        return members.search(query);
    }

    public List<Member> connectionsOf(String memberId) {
        return connections.connectionsOf(members.get(memberId));
    }

    public boolean removeConnection(String firstMemberId, String secondMemberId) {
        return connections.removeConnection(members.get(firstMemberId), members.get(secondMemberId));
    }

    public List<Notification> notificationsFor(String memberId) {
        return notifications.inboxFor(members.get(memberId));
    }

    public List<Notification> unreadNotificationsFor(String memberId) {
        return notifications.unreadFor(members.get(memberId));
    }

    public void markNotificationRead(String memberId, String notificationId) {
        notifications.markRead(members.get(memberId), notificationId);
    }

    public void markAllNotificationsRead(String memberId) {
        notifications.markAllRead(members.get(memberId));
    }
}
