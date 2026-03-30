
package com.macro.mall.ai.controller;

import com.macro.mall.ai.feginclient.UmsMemberReceiveAddressFeign;
import com.macro.mall.ai.tool.AddressTool;
import com.macro.mall.ai.util.JwtUtil;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsMemberReceiveAddress;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/ai")
public class AIChatController {
    @Autowired
    private UmsMemberReceiveAddressFeign umsMemberReceiveAddressFeign;
    @Resource(name = "defaultChatModel")
    private ChatModel chatModel;

    @Resource(name = "chatClientWithTools")
    private ChatClient chatClientWithTools;

    @Autowired
    private ChatMemory chatMemory;

    @Autowired
    private ToolCallbackProvider addressToolCallbacks;

    @Autowired
    private AddressTool addressTool;

    @GetMapping("/chat")
    public CommonResult<List<UmsMemberReceiveAddress>> chat(String question) {
        return umsMemberReceiveAddressFeign.list();
    }

    @GetMapping("/chat2")
    public CommonResult<String> chat2(String question) {
        if (question == null || question.trim().isEmpty()) {
            return CommonResult.failed("问题内容不能为空");
        }
        Long userId = JwtUtil.getCurrentUserId();
        if (userId == null) {
            return CommonResult.unauthorized("请先登录");
        }
        try {
            // 1. 获取历史对话
            List<Message> history = chatMemory.get(String.valueOf(userId));

            // 2. 构建当前用户消息
            UserMessage userMessage = new UserMessage(question.trim());
            history.add(userMessage);

            // 3. 使用 ChatClient 调用模型（支持 Function Calling）
            String answer = chatClientWithTools.prompt()
                    .messages(history)
                    .call()
                    .content();

            // 5. 再次校验回答内容，防止存空字符串
            if (answer == null || answer.trim().isEmpty()) {
                log.warn("模型返回了空回答，不保存到记忆");
                return CommonResult.success("(模型未返回有效内容)");
            }

            // 6. 【最终确认】只保存成功的对话内容
            chatMemory.add(String.valueOf(userId), userMessage);
            chatMemory.add(String.valueOf(userId), new AssistantMessage(answer));

            return CommonResult.success(answer);

        } catch (Exception e) {
            log.error("调用 AI 模型失败", e);
            return CommonResult.failed("服务异常：" + e.getMessage());
        }
    }

    @GetMapping("/clear")
    public CommonResult<String> clearContext() {
        Long userId = JwtUtil.getCurrentUserId();
        if (userId == null) {
            return CommonResult.unauthorized("请先登录");
        }
            
        chatMemory.clear(String.valueOf(userId));
            
        return CommonResult.success("ok");
    }
}
