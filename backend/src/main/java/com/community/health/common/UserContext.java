package com.community.health.common;

/**
 * 当前请求的登录用户上下文（线程隔离）
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static String getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    public static String getRealName() {
        LoginUser user = HOLDER.get();
        return user == null ? "系统" : user.getRealName();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
