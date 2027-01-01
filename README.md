# LinkedIn Network LLD

A Java 17 in-memory professional networking application. Members maintain profiles, form connections, share posts, interact with updates, receive notifications, view a personalized feed, and discover other members.

## Features

- Member and professional profile management
- Skills, education, and work history
- Connection invitations with accept, reject, and cancel flows
- Posts, likes, and comments
- Activity notifications for network interactions
- Read and unread notification inbox management
- Chronological feed from a member and their connections
- Case-insensitive member search by profile information

## Design

The project separates member/profile data from the services that manage invitations, posts, notifications, feeds, and discovery. Observer callbacks distribute activity notifications; feed ordering is replaceable through a sorting strategy.

## Requirements

- Java 17 or later
- Maven 3.8 or later

## Build and run

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

Run the focused checks:

```bash
mvn test-compile exec:java -Dexec.classpathScope=test -Dexec.mainClass="linkedin.LinkedInChecks"
```

This project is an in-memory learning design; it does not provide authentication, persistence, real-time delivery, or production privacy controls.
