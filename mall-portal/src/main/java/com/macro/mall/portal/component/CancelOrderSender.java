package com.macro.mall.portal.component;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 取消订单消息的发出者
 * Created by macro on 2018/9/14.
 */
@Service
public class CancelOrderSender {
    private static Logger LOGGER = LoggerFactory.getLogger(CancelOrderSender.class);
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    public void sendMessage(Long orderId, final long delayTimes) {
        try {
            LOGGER.info("🚀 准备发送取消订单延迟消息，orderId: {}, delayTimes: {}", orderId, delayTimes);
            //给延迟队列发送消息
            rocketMQTemplate.syncSendDelayTimeSeconds(
                    "order_cancel_topic",
                    String.valueOf(orderId),
                    3  // 延迟级别：3=10 秒
            );
            LOGGER.info("✅ 发送延迟消息成功，orderId: {}, delayLevel: 3", orderId);
        } catch (Exception e) {
            LOGGER.error("❌ 发送延迟消息失败，orderId: {}", orderId, e);
            throw e;
        }
    }
}
