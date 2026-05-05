package com.conveniencestore.security;

import java.util.*;

import com.conveniencestore.constant.PermissionAction;

/**
 * Lưu quyền của user đang đăng nhập
 * Dùng để phân quyền UI (sidebar, button)
 */
public class UserPermissionContext {

    private final Map<String, Map<PermissionAction, Integer>> permissions = new HashMap<>();


    public void addPermission(String groupCode, PermissionAction action, int isActive) {

        permissions
            .computeIfAbsent(groupCode, k -> new HashMap<>())
            .put(action, isActive);

    }


    public boolean hasPermission(String groupCode, PermissionAction action) {

        return permissions.containsKey(groupCode)
            && permissions.get(groupCode).containsKey(action)
            && permissions.get(groupCode).get(action) == 1;

    }


    public Map<String, Map<PermissionAction, Integer>> getPermissions() {
        return permissions;
    }

    public boolean hasAnyActivePermission(String groupCode) {

        if (!permissions.containsKey(groupCode)) {
            return false;
        }

        return permissions.get(groupCode)
                .values()
                .stream()
                .anyMatch(active -> active == 1);
    }

}