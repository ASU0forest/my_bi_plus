package com.asuo.my_bi_app.bizmq;

import com.asuo.my_bi_app.config.RabbitMQConfig;
import com.asuo.my_bi_app.manager.AiManager;
import com.asuo.my_bi_app.model.entity.Chart;
import com.asuo.my_bi_app.service.ChartService;
import com.rabbitmq.client.Channel;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class BiMessageConsumer {


    @Resource
    private ChartService chartService;

    @Resource
    private AiManager aiManager;

    @SneakyThrows
    @RabbitListener(queues = RabbitMQConfig.BI_QUEUE_NAME, ackMode = "MANUAL")
    public void receiveMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag){
        log.info("收到 MQ 消息，开始处理... chartId: {}", message);

        if(StringUtils.isBlank(message)){
            reject(channel, deliveryTag);
            return;
        }

        long chartId;

        try {
            chartId = Long.parseLong(message);
        }catch (NumberFormatException e){
            log.error("消息格式错误，不是数字: {}", message);
            reject(channel, deliveryTag);
            return;
        }

        // 1. 查数据库，获取图表信息
        Chart chart = chartService.getById(chartId);
        if (chart == null) {
            log.error("图表不存在，id: {}", chartId);
            reject(channel, deliveryTag);
            return;
        }

        Chart updateChart = new Chart();
        updateChart.setId(chartId);
        updateChart.setStatus("running");
        boolean b = chartService.updateById(updateChart);

        if(!b){
            log.error("更新图表状态为 running 失败");
            // 这里的失败可能是并发问题，可以选择重新入队 (requeue = true) 或者丢弃
            // 简单起见，这里先丢弃
            reject(channel, deliveryTag);
            return;
        }

        String goal = chart.getGoal();
        String csvData = chart.getChartData();

        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一个数据分析师和前端开发专家，接下来我会按照以下固定格式给你提供内容：\n");
        systemPrompt.append("分析需求：\n{目标}\n");
        systemPrompt.append("原始数据：\n{csv数据}\n");
        systemPrompt.append("请根据这两部分内容，生成一个 ECharts 的 option 配置对象 JSON 代码。\n");
        systemPrompt.append("【重要】请直接返回 JSON 代码，不要包含 ```json markdown 标记，不要包含任何多余的文字。");

        StringBuilder userMessage = new StringBuilder();
        userMessage.append("分析需求：").append(goal).append("\n");
        userMessage.append("原始数据：\n").append(csvData);

        // 4. 调用 AI
        String result = null;
        try{

            // ===== 测试死信：直接抛异常 =====
            //if (true) throw new RuntimeException("测试死信");

            result = aiManager.doChat(systemPrompt.toString(), userMessage.toString());

        } catch (Exception e) {
            log.error("AI 调用失败，即将拒绝消息并投入死信队列", e);

           /* // AI 挂了，把状态改成 failed
            updateChart.setStatus("failed");
            updateChart.setExecMessage("AI 生成失败: " + e.getMessage());
            chartService.updateById(updateChart);*/

            // ⚠️ 重点变更：这里不再手动更新数据库为 failed
            // 而是直接 reject，让消息进入死信队列，由死信消费者去更新 failed
            reject(channel, deliveryTag); // 或者可以选择 requeue=true 重试
            return;
        }

        // 5. 清洗结果
        String cleanJson = cleanJson(result);

        // 6. 保存最终结果到数据库，状态改为 "succeed"
        Chart finalUpdate = new Chart();
        finalUpdate.setId(chart.getId());
        finalUpdate.setGenChart(cleanJson);
        finalUpdate.setGenResult(result); // 如果你想存原始内容
        finalUpdate.setStatus("succeed");
        boolean updateResult = chartService.updateById(finalUpdate);

        if (!updateResult) {
            log.error("保存图表结果失败");

            // 保存失败也进死信
            reject(channel, deliveryTag);
        }else {
            // 7. 【关键】手动确认消息 (Ack)
            // 告诉 RabbitMQ：这活儿我干完了，你可以把消息删了
            try{
                channel.basicAck(deliveryTag, false);
            }catch (IOException e){
                log.error("消息确认失败", e);
            }
        }



    }

    private void reject(Channel channel, long deliveryTag){
        try{
            // basicNack(tag, multiple, requeue)
            // requeue = false 表示不重回队列，直接丢弃（或者进死信队列）
            channel.basicNack(deliveryTag, false, false);
        } catch (IOException e) {
            log.error("拒绝消息失败", e);
        }
    }

    private String cleanJson(String json){
        if(json == null){
            return "";
        }
        int start = json.indexOf("{");
        int end = json.lastIndexOf("}");
        if (start != -1 && end != -1) {
            return json.substring(start, end + 1);
        }
        // 如果找不到 {}，说明 AI 返回的完全不是 JSON，可能是一段道歉的话
        // 这里可以抛异常，或者原样返回让前端去报错
        return json;

    }
}
