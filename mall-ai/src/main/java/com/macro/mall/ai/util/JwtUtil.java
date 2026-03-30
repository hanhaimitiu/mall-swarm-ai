package com.macro.mall.ai.util;

import cn.dev33.satoken.jwt.SaJwtUtil;
import cn.hutool.json.JSONObject;

/**
 * JWT Token 工具类
 */
public class JwtUtil {

    private static final String LOGIN_TYPE = "memberLogin";
    private static final String SECRET_KEY = "sa-secret-key123";

    /**
     * 从 JWT Token 中解析用户 ID
     * 
     * @param tokenValue JWT Token（可带 Bearer 前缀）
     * @return 用户 ID，如果 Token 无效则返回 null
     */
    public static Long getUserIdFromToken(String tokenValue) {
        try {
            if (tokenValue == null || tokenValue.isEmpty()) {
                return null;
            }

            // 去除 Bearer 前缀
            String actualToken = tokenValue;
            if (actualToken.startsWith("Bearer ")) {
                actualToken = actualToken.substring(7);
            }

            // 解析 JWT Payload
            JSONObject payload = SaJwtUtil.getPayloadsNotCheck(actualToken, LOGIN_TYPE, SECRET_KEY);
            if (payload != null && payload.containsKey("loginId")) {
                Object loginIdObj = payload.get("loginId");
                return Long.valueOf(loginIdObj.toString());
            }
        } catch (Exception e) {
            // Token 无效或已过期
        }
        return null;
    }

    /**
     * 从 JWT Token 中解析用户 ID（自动获取当前请求的 Token）
     * 
     * @return 用户 ID，如果未登录则返回 null
     */
    public static Long getCurrentUserId() {
        String tokenValue = cn.dev33.satoken.stp.StpUtil.getTokenValue();
        return getUserIdFromToken(tokenValue);
    }
}
