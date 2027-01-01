package linkedin.service;

import linkedin.model.Notification;
import linkedin.model.NotificationType;
import linkedin.model.PostActivity;
import linkedin.model.Member;
import linkedin.observer.PostActivityObserver;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class NotificationService implements PostActivityObserver {
    private final Map<String, CopyOnWriteArrayList<Notification>> inboxes = new ConcurrentHashMap<>();

    public Notification notify(Member recipient, Member actor, NotificationType type, String message) {
        Notification notification = new Notification(recipient, actor, type, message);
        inboxes.computeIfAbsent(recipient.id(), ignored -> new CopyOnWriteArrayList<>()).add(notification);
        return notification;
    }

    public List<Notification> inboxFor(Member member) {
        Objects.requireNonNull(member, "member");
        return List.copyOf(inboxes.getOrDefault(member.id(), new CopyOnWriteArrayList<>()));
    }

    public List<Notification> unreadFor(Member member) {
        return inboxFor(member).stream().filter(notification -> !notification.isRead()).toList();
    }

    public void markRead(Member member, String notificationId) {
        Notification found = inboxFor(member).stream()
                .filter(notification -> notification.id().equals(notificationId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        found.markRead();
    }

    public void markAllRead(Member member) {
        inboxFor(member).forEach(Notification::markRead);
    }

    @Override
    public void onActivity(PostActivity activity) {
        Member recipient = activity.post().author();
        if (recipient.equals(activity.actor())) {
            return;
        }
        NotificationType type = activity.type() == PostActivity.ActivityType.LIKE
                ? NotificationType.POST_LIKED
                : NotificationType.POST_COMMENTED;
        notify(recipient, activity.actor(), type,
                activity.actor().name() + (activity.type() == PostActivity.ActivityType.LIKE
                        ? " liked your post"
                        : " commented on your post"));
    }
}
