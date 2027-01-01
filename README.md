# LinkedIn Network LLD

A Java 17, in-memory low-level design for a professional networking platform. Members build profiles, connect with one another, share posts, interact with updates, receive notifications, and browse a personalized feed.

## Features

- Register members with unique, case-normalized email addresses
- Maintain profile headlines, summaries, skills, education, and employment history
- Send, accept, reject, or cancel connection invitations; remove accepted connections
- Publish posts, add likes, and comment
- Deliver notifications for connection and post activity; mark individual or all notifications as read
- Browse a paginated, newest-first feed containing your own posts and posts from accepted connections
- Search members by name, headline, summary, or skill

## Design overview

`LinkedInPlatform` is the application facade. It validates member identity at service boundaries and coordinates the focused in-memory services.

| Component | Responsibility |
| --- | --- |
| `model` | Members, profiles, work and education history, invitations, posts, comments, and notifications |
| `service.MemberDirectory` | Registration, lookup, email uniqueness, and profile search |
| `service.ConnectionService` | Invitation lifecycle and accepted connection graph |
| `service.PostService` | Post publishing and member interactions |
| `service.NotificationService` | Notification inboxes and post activity observation |
| `service.FeedService` | Network-scoped feed assembly and pagination |
| `feed.FeedSortStrategy` | Replaceable feed ordering |

### Main interaction flows

**Connect:** A member sends an invitation; only the recipient can accept or reject it, and only the sender can cancel it. A pending invitation becomes an accepted connection only after acceptance.

**Share:** Members publish updates. Likes are unique per member and post. Comments and new likes notify the post author, while a member's activity on their own post does not generate a self-notification.

**Read the feed:** Feed queries include the viewer's posts and posts from currently accepted connections. Results are ordered newest first by default and support offset/limit pagination.

## Requirements

- JDK 17 or later
- Maven 3.8 or later

There are no third-party runtime dependencies.

## Run

Compile and launch the demonstration:

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

The demo creates member profiles, accepts a connection invitation, publishes and reacts to a post, and shows the personalized feed and member search.

## Verify

Run the standalone integration checks:

```bash
mvn test-compile exec:java -Dexec.classpathScope=test -Dexec.mainClass="linkedin.LinkedInChecks"
```

The checks cover invitation authorization, connection lifecycle, profile search, post interactions, notification state, and feed visibility and pagination.

## Scope and limitations

This project is an educational in-memory model, not a production social network. Data is lost when the process exits. It does not implement authentication, database persistence, messaging, job listings, rate limiting, or real-time notification delivery.
