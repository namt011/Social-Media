package com.example.Web_Social.Component;

import java.util.Arrays;
import java.util.List;

public enum ReportAction {
    DELETE,
    BAN,
    SUSPEND,
    WARN,
    HIDE;

    private static final List<String> VALID_ACTIONS = Arrays.stream(values())
            .map(Enum::name)
            .toList();

    public static void validate(String action) {
        if (!VALID_ACTIONS.contains(action.toUpperCase())) {
            throw new IllegalArgumentException("Invalid action: " + action);
        }
    }
}
