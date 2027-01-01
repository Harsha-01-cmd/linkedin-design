package linkedin.model;

import java.time.Year;

public record Education(String institution, String qualification, int startYear, int endYear) {
    public Education {
        institution = requireText(institution, "institution");
        qualification = requireText(qualification, "qualification");
        int currentYear = Year.now().getValue() + 1;
        if (startYear < 1900 || endYear < startYear || endYear > currentYear) {
            throw new IllegalArgumentException("Education years are invalid");
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
