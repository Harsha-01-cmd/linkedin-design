package linkedin;

import linkedin.model.ConnectionStatus;
import linkedin.model.Member;
import linkedin.model.NotificationType;
import linkedin.model.Skill;
import linkedin.model.Post;

import java.util.List;

public final class LinkedInChecks {
    private LinkedInChecks() {}

    public static void main(String[] args) {
        LinkedInPlatform platform = new LinkedInPlatform();
        Member sam = platform.register("Sam Rivera", "SAM@example.test");
        Member jo = platform.register("Jo Chen", "jo@example.test");
        Member lee = platform.register("Lee Morgan", "lee@example.test");

        check(sam.email().equals("sam@example.test"), "Email should be normalized");
        sam.profile().addSkill(new Skill("Java"));
        check(platform.searchMembers("JAVA").contains(sam), "Member search should include profile skills");

        var invite = platform.requestConnection(sam.id(), jo.id());
        check(invite.status() == ConnectionStatus.PENDING, "New invitation should be pending");
        check(platform.unreadNotificationsFor(jo.id()).size() == 1,
                "Recipient should receive a connection invitation notification");
        expectIllegalArgument(() -> platform.acceptConnection(invite.id(), lee.id()));
        platform.acceptConnection(invite.id(), jo.id());
        check(platform.connectionsOf(sam.id()).contains(jo), "Accepted connection should be mutual");
        expectIllegalState(() -> platform.requestConnection(jo.id(), sam.id()));

        Post joPost = platform.publishPost(jo.id(), "Sharing a Java service design note.");
        Post samPost = platform.publishPost(sam.id(), "Learning about distributed systems.");
        platform.publishPost(lee.id(), "A private-to-this-network example.");
        check(platform.likePost(joPost.id(), sam.id()), "First like should be recorded");
        check(!platform.likePost(joPost.id(), sam.id()), "Repeated like should be idempotent");
        platform.commentOnPost(joPost.id(), sam.id(), "Useful write-up.");
        check(joPost.likeCount() == 1, "Like count should reflect distinct members");
        check(joPost.comments().size() == 1, "Post comment should be persisted");

        List<Post> feed = platform.feed(sam.id());
        check(feed.size() == 2, "Feed should contain self and accepted connections only");
        check(feed.stream().anyMatch(post -> post.author().equals(sam)),
                "Feed should contain member's own posts");
        check(feed.stream().anyMatch(post -> post.author().equals(jo)),
                "Feed should contain accepted connection posts");
        check(feed.stream().noneMatch(post -> post.author().equals(lee)),
                "Feed should exclude unrelated members");
        check(platform.feed(sam.id(), new linkedin.feed.NewestFirst(), 1, 1).size() == 1,
                "Feed pagination should return requested page size");
        expectIllegalArgument(() -> platform.feed(sam.id(), new linkedin.feed.NewestFirst(), -1, 2));
        check(platform.notificationsFor(jo.id()).stream()
                        .anyMatch(notification -> notification.type() == NotificationType.POST_LIKED),
                "Post reaction should notify its author");
        check(platform.notificationsFor(jo.id()).stream()
                        .anyMatch(notification -> notification.type() == NotificationType.POST_COMMENTED),
                "Post comment should notify its author");
        check(platform.removeConnection(sam.id(), jo.id()), "Either member should be able to remove a connection");
        check(platform.connectionsOf(sam.id()).isEmpty(), "Removed connection should no longer appear in the network");
        check(platform.feed(sam.id()).size() == 1, "Removed member posts should leave the personalized feed");

        var cancelable = platform.requestConnection(lee.id(), sam.id());
        platform.cancelConnectionRequest(cancelable.id(), lee.id());
        check(cancelable.status() == ConnectionStatus.CANCELED, "Sender should be able to cancel invitation");

        var notification = platform.unreadNotificationsFor(jo.id()).get(0);
        platform.markNotificationRead(jo.id(), notification.id());
        check(platform.notificationsFor(jo.id()).stream()
                        .filter(item -> item.id().equals(notification.id())).findFirst().orElseThrow().isRead(),
                "Member should be able to mark notification as read");
        platform.markAllNotificationsRead(jo.id());
        check(platform.unreadNotificationsFor(jo.id()).isEmpty(),
                "Member should be able to clear all unread notifications");
        check(samPost.author().equals(sam), "Post author should be preserved");

        System.out.println("LinkedIn checks passed.");
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    private static void expectIllegalState(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalStateException");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
