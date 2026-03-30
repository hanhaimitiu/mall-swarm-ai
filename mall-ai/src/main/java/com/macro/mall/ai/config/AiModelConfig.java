package com.macro.mall.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI Ollama 模型配置类
 */
@Configuration
public class AiModelConfig {

    @Value("${spring.ai.ollama.base-url:#{'http://localhost:11434'}}")
    private String baseUrl;

    @Value("${spring.ai.ollama.chat.model:qwen3.5:4b}")
    private String chatModel;

    @Value("${spring.ai.ollama.chat.options.temperature:0.7}")
    private Float temperature;

    @Value("${spring.ai.ollama.chat.options.top-p:0.8}")
    private Double topP;

    @Value("${spring.ai.ollama.chat.options.num-predict:2048}")
    private Integer numPredict;

    /**
     * 创建 OllamaApi Bean
     */
    @Bean
    public OllamaApi ollamaApi() {
        return OllamaApi.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * 创建默认的 ChatModel Bean
     */
    @Bean(name = "defaultChatModel")
    public ChatModel defaultChatModel(OllamaApi ollamaApi) {
        OllamaOptions options = OllamaOptions.builder()
                .model(chatModel)
                .temperature(Double.valueOf(temperature))
                .topP(topP)
                .numPredict(numPredict)
                .build();

        return OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .defaultOptions(options)
                .build();
    }

    /**
     * 创建带 Tool 支持的 ChatClient Bean
     */
    @Bean(name = "chatClientWithTools")
    public ChatClient chatClientWithTools(ChatModel defaultChatModel, ToolCallbackProvider toolCallbackProvider) {
        return ChatClient.builder(defaultChatModel)
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }
}
