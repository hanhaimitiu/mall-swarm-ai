package com.macro.mall.ai.controller;

import cn.dev33.satoken.jwt.SaJwtUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONObject;
import com.macro.mall.common.api.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Token 测试 Controller - 验证前端传来的 Token
 */
@RestController
@RequestMapping("/token")
@Tag(name = "TokenTestController", description = "Token 测试接口")
@Slf4j
public class TokenTestController {
    
    /**
     * 获取当前登录用户 ID
     * 前端传 Token 后即可获取到用户信息
     */
    @GetMapping("/currentId")
    @Operation(summary = "获取当前登录用户 ID")
    public CommonResult<String> getCurrentLoginId() {
        try {
            String tokenValue = StpUtil.getTokenValue();
            if (tokenValue != null && !tokenValue.isEmpty()) {
                String actualToken = tokenValue;
                if (actualToken.startsWith("Bearer ")) {
                    actualToken = actualToken.substring(7);
                }
                // 从 JWT 中解析 loginId，不依赖 Redis Session
                JSONObject payload = SaJwtUtil.getPayloadsNotCheck(actualToken, "memberLogin", "sa-secret-key123");
                if (payload != null && payload.containsKey("loginId")) {
                    return CommonResult.success(String.valueOf(payload.get("loginId")));
                }
            }
            return CommonResult.unauthorized("未登录，请先传入有效的 Token");
        } catch (Exception e) {
            return CommonResult.unauthorized("Token 无效或已过期：" + e.getMessage());
        }
    }
    
    /**
     * 获取 Token 信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取 Token 信息")
    public CommonResult<String> getTokenInfo() {
        String tokenValue = StpUtil.getTokenValue();
        if (tokenValue == null) {
            return CommonResult.unauthorized("未获取到 Token，请检查请求头是否包含 Authorization");
        }
        return CommonResult.success("Token: " + tokenValue);
    }
    
    /**
     * 检查是否登录（通过解析 JWT）
     */
    @GetMapping("/check")
    @Operation(summary = "检查是否登录")
    public CommonResult<Boolean> checkLogin() {
        try {
            String tokenValue = StpUtil.getTokenValue();
            if (tokenValue == null || tokenValue.isEmpty()) {
                return CommonResult.success(false);
            }
            
            String actualToken = tokenValue;
            if (actualToken.startsWith("Bearer ")) {
                actualToken = actualToken.substring(7);
            }
            
            JSONObject payload = SaJwtUtil.getPayloadsNotCheck(actualToken, "memberLogin", "sa-secret-key123");
            return CommonResult.success(payload != null && payload.containsKey("loginId"));
        } catch (Exception e) {
            return CommonResult.success(false);
        }
    }
}
