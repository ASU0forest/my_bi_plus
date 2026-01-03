package com.asuo.my_bi_app.bizmq;

import com.asuo.my_bi_app.config.RabbitMQConfig;
import com.asuo.my_bi_app.model.entity.Chart;
import com.asuo.my_bi_app.service.ChartService;
import com.rabbitmq.client.Channel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class BiDeadLetterConsumer {

    @Resource
    private ChartService chartService;

    @RabbitListener(queues = RabbitMQConfig.BI_DLX_QUEUE_NAME, ackMode = "MANUAL")
    public void receiveMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag){
        log.warn("【死信队列】收到异常消息: {}", message);

        if(StringUtils.isBlank(message)){
            ack(channel, deliveryTag);
            return;
        }

        try{
            Long chartId = Long.parseLong(message);
            Chart chart = chartService.getById(chartId);

            if(chart != null){
                log.info("【死信处理】将图表 ID: {} 状态置为 failed", chartId);
                Chart updateChart = new Chart();
                updateChart.setId(chartId);
                updateChart.setStatus("failed");
                updateChart.setExecMessage("系统繁忙，AI 生成失败，请稍后重试（已降级处理）");
                boolean b = chartService.updateById(updateChart);
                if (!b) {
                    log.error("【死信处理】更新数据库失败");
                }
            }else {
                log.info("【死信处理】图表 ID: {} 已不存在，直接丢弃消息", chartId);
            }
            // 最终确认消息，防止死信队列积压
            ack(channel, deliveryTag);
        } catch (Exception e) {
            log.error("【死信队列】处理消息异常", e);
            // 兜底 Ack，避免死信队列也被堵死
            ack(channel, deliveryTag);
        }
    }

    private void ack(Channel channel, long deliveryTag) {
        try {
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("死信消息确认失败", e);
        }
    }
}
