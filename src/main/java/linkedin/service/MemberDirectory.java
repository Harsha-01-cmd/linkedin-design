package linkedin.service;

import linkedin.model.Member;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class MemberDirectory {
    private final Map<String, Member> membersById = new ConcurrentHashMap<>();
    private final Map<String, String> memberIdByEmail = new ConcurrentHashMap<>();

    public synchronized Member register(String name, String email) {
        Member member = new Member(name, email);
        if (memberIdByEmail.putIfAbsent(member.email(), member.id()) != null) {
            throw new IllegalStateException("A member with this email is already registered");
        }
        membersById.put(member.id(), member);
        return member;
    }

    public Member get(String memberId) {
        Member member = membersById.get(Objects.requireNonNull(memberId, "memberId"));
        if (member == null) {
            throw new IllegalArgumentException("Member not found: " + memberId);
        }
        return member;
    }

    public List<Member> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        return membersById.values().stream()
                .filter(member -> member.name().toLowerCase(Locale.ROOT).contains(normalized)
                        || member.profile().headline().toLowerCase(Locale.ROOT).contains(normalized)
                        || member.profile().summary().toLowerCase(Locale.ROOT).contains(normalized)
                        || member.profile().skills().stream()
                        .anyMatch(skill -> skill.name().toLowerCase(Locale.ROOT).contains(normalized)))
                .sorted(Comparator.comparing(Member::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Member> all() {
        return membersById.values().stream()
                .sorted(Comparator.comparing(Member::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
