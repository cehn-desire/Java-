package com.oa.security;

/**
 * 当前登录用户上下文（ThreadLocal 实现，请求结束后由拦截器清理）
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    /** 获取当前用户ID，未登录返回 null */
    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user != null ? user.userId() : null;
    }

    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 登录用户信息
     */
    public record LoginUser(Long userId, String username, String roleCode) {
    }
}
