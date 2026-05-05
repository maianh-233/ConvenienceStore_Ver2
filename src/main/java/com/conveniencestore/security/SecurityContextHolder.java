package com.conveniencestore.security;

public class SecurityContextHolder {

    private static UserPermissionContext context;

    public static void set(UserPermissionContext ctx) {
        context = ctx;
    }

    public static UserPermissionContext get() {
        return context;
    }

    public static void clear() {
        context = null;
    }
}