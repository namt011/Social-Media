package com.example.Web_Social.Service;

import java.util.List;

public class ActionConstants {
    public static final String DELETE = "DELETE";
    public static final String BAN = "BAN";
    public static final String SUSPEND = "SUSPEND";
    public static final String WARN = "WARN";

    public static final List<String> VALID_ACTIONS = List.of(DELETE, BAN, SUSPEND, WARN);
}