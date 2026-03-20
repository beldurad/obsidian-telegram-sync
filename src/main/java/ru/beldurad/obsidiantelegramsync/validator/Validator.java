package ru.beldurad.obsidiantelegramsync.validator;

import lombok.Builder;

import java.util.Collection;

@Builder
public class Validator {

    private Collection<String> notEndsWith;
    private Collection<String> notStartsWith;
    private Collection<String> notContains;
    private Collection<String> notEquals;
    private String regex;
    private boolean nullOrEmptyCheck;

    public void validate(String string) {

        if (nullOrEmptyCheck) {
            if (string == null || string.isBlank()) {
                throw new IllegalArgumentException("String cannot be null or empty");
            }
        }

        if (string == null) {
            return;
        }

        if (notStartsWith != null) {
            for (String prefix : notStartsWith) {
                if (prefix != null && string.startsWith(prefix)) {
                    throw new IllegalArgumentException(
                            "String must not start with: " + prefix
                    );
                }
            }
        }

        if (notEndsWith != null) {
            for (String suffix : notEndsWith) {
                if (suffix != null && string.endsWith(suffix)) {
                    throw new IllegalArgumentException(
                            "String must not end with: " + suffix
                    );
                }
            }
        }

        if (notContains != null) {
            for (String part : notContains) {
                if (part != null && string.contains(part)) {
                    throw new IllegalArgumentException(
                            "String must not contain: " + part
                    );
                }
            }
        }

        if (regex != null) {
            if (!string.matches(regex)) {
                throw new IllegalArgumentException(
                        "String does not match required pattern"
                );
            }
        }
    }
}
