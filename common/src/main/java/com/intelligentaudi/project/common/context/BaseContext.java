package com.intelligentaudi.project.common.context;

/**
 * 当前请求用户上下文。
 *
 * <p>该类基于线程本地变量保存一次请求处理过程中需要频繁使用的用户临时信息，
 * 例如用户ID和角色。过滤器在请求进入时写入，请求结束时统一清理。</p>
 */
public final class BaseContext {

    private static final ThreadLocal<UserContext> THREAD_LOCAL = new ThreadLocal<>();

    private BaseContext() {
    }

    public static void setThreadLocal(Long userId) {
        setCurrentUser(userId, null);
    }

    public static void setCurrentUser(Long userId, String role) {
        THREAD_LOCAL.set(new UserContext(userId, role));
    }

    public static Long getCurrentId() {
        UserContext context = THREAD_LOCAL.get();
        return context == null ? null : context.getUserId();
    }

    public static String getCurrentRole() {
        UserContext context = THREAD_LOCAL.get();
        return context == null ? null : context.getRole();
    }

    public static UserContext getCurrentUser() {
        return THREAD_LOCAL.get();
    }

    public static void removeCurrentUser() {
        THREAD_LOCAL.remove();
    }

    public static final class UserContext {
        private final Long userId;
        private final String role;

        public UserContext(Long userId, String role) {
            this.userId = userId;
            this.role = role;
        }

        public Long getUserId() {
            return userId;
        }

        public String getRole() {
            return role;
        }
    }
}
