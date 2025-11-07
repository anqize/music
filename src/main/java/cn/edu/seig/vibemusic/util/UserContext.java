package cn.edu.seig.vibemusic.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Set;

public class UserContext {
    private static final ThreadLocal<UserInfo> tl = new ThreadLocal<>();

    /**
     * 用户信息类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Accessors(chain = true)//链式编程
    public static class UserInfo {
        private Long userId;
        private String username;
        private String role;
    }

    /**
     * 保存当前登录用户信息到ThreadLocal
     */
    public static void setUser(UserInfo userInfo) {
        tl.set(userInfo);
    }

    /**
     * 获取当前登录用户完整信息
     */
    public static UserInfo getCurrentUser() {
        return tl.get();
    }

    /**
     * 获取用户ID（兼容原有代码）
     */
    public static Long getUserId() {
        UserInfo userInfo = tl.get();
        return userInfo != null ? userInfo.getUserId() : null;
    }

    /**
     * 获取用户名
     */
    public static String getUsername() {
        UserInfo userInfo = tl.get();
        return userInfo != null ? userInfo.getUsername() : null;
    }

    /**
     * 获取用户角色
     */
    public static String getRole() {
        UserInfo userInfo = tl.get();
        return userInfo != null ? userInfo.getRole() : null;
    }

    /**
     * 移除当前登录用户信息
     */
    public static void removeUser() {
        tl.remove();
    }
}