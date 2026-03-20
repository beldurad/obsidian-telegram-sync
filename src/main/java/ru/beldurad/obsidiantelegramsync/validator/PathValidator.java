package ru.beldurad.obsidiantelegramsync.validator;

import java.util.List;

public class PathValidator {

    public static void validateFilename(String filename) {
        Validator.builder()
                .nullOrEmptyCheck(true)
                .regex("^[^\\\\/:*?\"<>|\\x00]+$")
                .build()
                .validate(filename);
    }

    public static void validatePath(String path) {

        Validator.builder()
                .nullOrEmptyCheck(true)
                .notStartsWith(List.of("/"))
                .notEndsWith(List.of("/"))
                .notContains(List.of("//", ".."))
                .regex("^[^<>:\"|?*\\x00]*$")
                .build()
                .validate(path);

        String[] segments = path.split("/");

        for (String segment : segments) {
            if (segment.isEmpty()) {
                throw new IllegalArgumentException("PathEntity contains empty segments");
            }

            if (segment.equals(".") || segment.equals("..")) {
                throw new IllegalArgumentException("PathEntity cannot contain '.' or '..'");
            }
        }
    }

    public static void validatePathId(String pathId) {
        Validator.builder()
                .nullOrEmptyCheck(true)
                .regex("^[A-Za-z0-9 _-]{2,63}[A-Za-z0-9]$")
                .build()
                .validate(pathId);
    }
}
