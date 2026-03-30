package com.macro.mall.ai.component;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class MongoChatMemory implements ChatMemory {

    private static final Logger log = LoggerFactory.getLogger(MongoChatMemory.class);

    // 你引入的mongodb依赖，自动注入！无需配置
    private final MongoTemplate mongoTemplate;

    // 保存对话到 MongoDB
    @Override
    public void add(String conversationId, Message message) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("conversationId", conversationId);
        doc.put("type", message.getMessageType().name());
        doc.put("content", message.getText());
        // ====================== 【修复 1：加时间戳】 ======================
        doc.put("timestamp", System.currentTimeMillis());
        // ===============================================================
        mongoTemplate.save(doc, "mall-ai-chat");
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        for (Message message : messages) {
            add(conversationId, message);
        }
    }

    // 从 MongoDB 读取历史
    @Override
    public List<Message> get(String conversationId) {
        Query query = Query.query(Criteria.where("conversationId").is(conversationId));
        // ====================== 【修复 2：按时间正序排序】 ======================
        query.with(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.ASC, "timestamp"
        )).limit(6);
        // ====================================================================

        List<Map> records = mongoTemplate.find(query, Map.class, "mall-ai-chat");
        return records.stream()
                .map(record -> {
                    String type = (String) record.get("type");
                    String content = (String) record.get("content");
                    log.info("type: {}, content: {}", type, content);
                    if ("USER".equals(type)) return new UserMessage(content);
                    if ("ASSISTANT".equals(type)) return new AssistantMessage(content);
                    return null;
                })
                .filter(message -> message != null)
                .collect(java.util.stream.Collectors.toList());
    }

    // 清空记忆
    @Override
    public void clear(String conversationId) {
        Query query = Query.query(Criteria.where("conversationId").is(conversationId));
        mongoTemplate.remove(query, "mall-ai-chat");
    }
}