package linkedin.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Profile {
    private volatile String headline = "";
    private volatile String summary = "";
    private final Set<Skill> skills = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final CopyOnWriteArrayList<Education> education = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<Employment> employment = new CopyOnWriteArrayList<>();

    public void updateHeadline(String value) {
        headline = normalize(value, "headline");
    }

    public void updateSummary(String value) {
        summary = normalize(value, "summary");
    }

    public void addSkill(Skill skill) {
        skills.add(Objects.requireNonNull(skill, "skill"));
    }

    public void removeSkill(Skill skill) {
        skills.remove(Objects.requireNonNull(skill, "skill"));
    }

    public void addEducation(Education entry) {
        education.addIfAbsent(Objects.requireNonNull(entry, "entry"));
    }

    public void addEmployment(Employment entry) {
        employment.addIfAbsent(Objects.requireNonNull(entry, "entry"));
    }

    public String headline() { return headline; }
    public String summary() { return summary; }
    public Set<Skill> skills() { return Set.copyOf(skills); }
    public List<Education> education() { return List.copyOf(education); }
    public List<Employment> employment() { return List.copyOf(employment); }

    private static String normalize(String value, String field) {
        Objects.requireNonNull(value, field);
        return value.trim();
    }
}
