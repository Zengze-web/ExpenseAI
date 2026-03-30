package com.intelligentaudi.project.common.utils;

import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.common.context.BaseContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Long userId = BaseContext.getCurrentId();
        if (userId != null) {
            return userId;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException(MessageConstant.USER_NOT_LOGIN);
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof Long) {
            return (Long) principal;
        }
        if (principal instanceof String) {
            try {
                return Long.parseLong((String) principal);
            } catch (NumberFormatException ignored) {
                throw new RuntimeException(MessageConstant.CURRENT_USER_UNRECOGNIZED);
            }
        }
        throw new RuntimeException(MessageConstant.CURRENT_USER_UNRECOGNIZED);
    }

    public static String getCurrentRole() {
        String roleFromContext = BaseContext.getCurrentRole();
        if (roleFromContext != null && !roleFromContext.trim().isEmpty()) {
            return normalizeRole(roleFromContext);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null) {
            return "";
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String value = authority.getAuthority();
            if (value != null && value.startsWith("ROLE_")) {
                return normalizeRole(value.substring(5));
            }
        }
        return "";
    }

    public static boolean isAdmin() {
        return "admin".equalsIgnoreCase(getCurrentRole());
    }

    public static boolean isFinance() {
        String role = getCurrentRole();
        return "finance".equalsIgnoreCase(role) || "finance_admin".equalsIgnoreCase(role);
    }

    public static String normalizeRole(String rawRole) {
        if (rawRole == null) {
            return "user";
        }
        String role = rawRole.trim().toLowerCase();
        if (role.isEmpty()) {
            return "user";
        }
        if (role.startsWith("role_")) {
            role = role.substring(5);
        }
        if ("finance_admin".equals(role)) {
            return "finance";
        }
        if ("dept_manager".equals(role)) {
            return "user";
        }
        return role;
    }
}
