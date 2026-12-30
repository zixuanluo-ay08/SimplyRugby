package org.sqa.simplyrugby.util;

import lombok.Data;

@Data
public class UserContext {
    private String memberId;
    private String avatar;
    private String name;
    private String roleName;
    private String roleId;

    private static final ThreadLocal<UserContext> userHolder = new ThreadLocal<>();

    public static void setUser(UserContext user) {
        userHolder.set(user);
    }

    public static UserContext getUser() {
        return userHolder.get();
    }

    public static void clear() {
        userHolder.remove();
    }
} 