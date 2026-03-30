package com.macro.mall.ai.config;

import com.macro.mall.ai.tool.AddressTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI Tool 配置类
 */
@Configuration
public class AiToolConfig {

    /**
     * 注册 AddressTool 为 Function Callback
     */
    @Bean
    public ToolCallbackProvider addressToolCallbacks(AddressTool addressTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(addressTool)
                .build();
    }
}
