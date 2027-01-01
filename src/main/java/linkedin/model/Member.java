package linkedin.model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class Member {
    private final String id = UUID.randomUUID().toString();
    private final String name;
    private final String email;
    private final Profile profile = new Profile();

    public Member(String name, String email) {
        this.name = requireText(name, "name");
        this.email = requireText(email, "email").toLowerCase(Locale.ROOT);
    }

    public String id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public Profile profile() { return profile; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Member member && id.equals(member.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " <" + email + ">";
    }
}
