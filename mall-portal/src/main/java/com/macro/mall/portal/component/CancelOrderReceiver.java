package com.macro.mall.portal.component;

import com.macro.mall.portal.service.OmsPortalOrderService;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.MessageExt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.List;

@Component
public class CancelOrderReceiver {
    private static final Logger LOGGER = LoggerFactory.getLogger(CancelOrderReceiver.class);
    
    @Value("${rocketmq.name-server:127.0.0.1:9876}")
    private String nameServer;
    
    @Autowired
    private OmsPortalOrderService portalOrderService;
    
    private DefaultMQPushConsumer consumer;
    
    @PostConstruct
    public void init() throws MQClientException {
        consumer = new DefaultMQPushConsumer("order-cancel-consumer");
        consumer.setNamesrvAddr(nameServer);
        consumer.subscribe("order_cancel_topic", "*");
        
        consumer.registerMessageListener(new MessageListenerConcurrently() {
            @Override
            public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> msgs, ConsumeConcurrentlyContext context) {
                for (MessageExt msg : msgs) {
                    try {
                        String body = new String(msg.getBody());
                        LOGGER.info("📩 收到取消订单消息，orderIdStr: {}", body);
                        
                        Long orderId = Long.parseLong(body);
                        LOGGER.info("🔄 开始取消订单，orderId: {}", orderId);
                        portalOrderService.cancelOrder(orderId);
                        LOGGER.info("✅ 取消订单成功，orderId: {}", orderId);
                    } catch (NumberFormatException e) {
                        LOGGER.error("❌ 订单 ID 格式错误，消息将不会被重试", e);
                        // 格式错误，直接返回成功，不再重试
                        return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
                    } catch (Exception e) {
                        LOGGER.error("❌ 取消订单失败，将触发重试", e);
                        // 返回重试，RocketMQ 会在稍后重新投递
                        return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                    }
                }
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            }
        });
        
        consumer.start();
        LOGGER.info("✅ 取消订单消费者启动成功");
    }
    
    @PreDestroy
    public void destroy() {
        if (consumer != null) {
            consumer.shutdown();
        }
    }
}
