package linkedin.model;

import java.time.LocalDate;
import java.util.Objects;

public record Employment(String organization, String role, LocalDate startedOn, LocalDate endedOn) {
    public Employment {
        organization = requireText(organization, "organization");
        role = requireText(role, "role");
        Objects.requireNonNull(startedOn, "startedOn");
        if (endedOn != null && endedOn.isBefore(startedOn)) {
            throw new IllegalArgumentException("Employment end date cannot precede start date");
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
