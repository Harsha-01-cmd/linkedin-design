package linkedin;

import linkedin.model.Education;
import linkedin.model.Employment;
import linkedin.model.Member;
import linkedin.model.Post;
import linkedin.model.Skill;

import java.time.LocalDate;
import java.util.List;

public final class LinkedInDemo {
    private LinkedInDemo() {}

    public static void main(String[] args) {
        LinkedInPlatform platform = new LinkedInPlatform();
        Member maya = platform.register("Maya Patel", "maya@example.com");
        Member noah = platform.register("Noah Kim", "noah@example.com");
        Member ava = platform.register("Ava Brooks", "ava@example.com");

        maya.profile().updateHeadline("Backend Engineer | Distributed Systems");
        maya.profile().updateSummary("Building reliable services and developer tools.");
        maya.profile().addSkill(new Skill("Java"));
        maya.profile().addSkill(new Skill("Distributed Systems"));
        maya.profile().addEducation(new Education("North State University", "BSc Computer Science", 2015, 2019));
        maya.profile().addEmployment(new Employment("Example Labs", "Backend Engineer",
                LocalDate.of(2021, 4, 1), null));

        System.out.println("--- Profile ---");
        System.out.println(maya + " — " + maya.profile().headline());
        System.out.println("Skills: " + maya.profile().skills());

        System.out.println("\n--- Build a professional connection ---");
        var invitation = platform.requestConnection(maya.id(), noah.id());
        System.out.println("Noah unread notifications: " + platform.unreadNotificationsFor(noah.id()).size());
        platform.acceptConnection(invitation.id(), noah.id());

        System.out.println("\n--- Share an update ---");
        Post post = platform.publishPost(noah.id(), "We shipped a new observability dashboard today.");
        platform.likePost(post.id(), maya.id());
        platform.commentOnPost(post.id(), maya.id(), "Congratulations to the team!");
        System.out.println("Noah post likes: " + post.likeCount());
        System.out.println("Noah notifications: " + platform.notificationsFor(noah.id()).size());

        platform.publishPost(maya.id(), "A few lessons from designing resilient services.");
        platform.publishPost(ava.id(), "Looking forward to the developer conference.");

        System.out.println("\n--- Maya's network feed ---");
        platform.feed(maya.id()).forEach(item ->
                System.out.println(item.author().name() + ": " + item.text()));

        System.out.println("\n--- Search for Java ---");
        List<Member> results = platform.searchMembers("java");
        results.forEach(member -> System.out.println(member.name()));
    }
}
