package com.asuo.my_bi_app.config;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    // === 业务队列配置 ===
    public static final String BI_EXCHANGE_NAME = "bi_exchange";
    public static final String BI_QUEUE_NAME = "bi_queue";
    public static final String BI_ROUTING_KEY = "bi_routing_key";

    // === 死信队列配置 (DLX) ===
    public static final String BI_DLX_EXCHANGE_NAME = "bi_dlx_exchange";
    public static final String BI_DLX_QUEUE_NAME = "bi_dlx_queue";
    public static final String BI_DLX_ROUTING_KEY = "bi_dlx_routing_key";


    /**
     * 1. 声明业务交换机
     */
    @Bean
    public DirectExchange biExchange(){
        return ExchangeBuilder.directExchange(BI_EXCHANGE_NAME).build();
    }

    /**
     * 2. 声明死信交换机
     */
    @Bean
    public DirectExchange biDlxExchange() {
        return ExchangeBuilder.directExchange(BI_DLX_EXCHANGE_NAME).build();
    }

    /**
     * 3. 声明死信队列
     */
    @Bean
    public Queue biDlxQueue() {
        return QueueBuilder.durable(BI_DLX_QUEUE_NAME).build();
    }

    /**
     * 4. 绑定死信队列到死信交换机
     */
    @Bean
    public Binding biDlxBinding(Queue biDlxQueue, DirectExchange biDlxExchange) {
        return BindingBuilder.bind(biDlxQueue).to(biDlxExchange).with(BI_DLX_ROUTING_KEY);
    }



    /**
     * 5. 声明业务队列（重点修改部分！）
     * 这里配置了 args，指定了死信交换机和路由键
     */

    @Bean
    public Queue biQueue(){

        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", BI_DLX_EXCHANGE_NAME);
        args.put("x-dead-letter-routing-key", BI_DLX_ROUTING_KEY);

        return QueueBuilder.durable(BI_QUEUE_NAME).withArguments(args).build();
    }


    /**
     * 6. 绑定业务队列到业务交换机
     */
    @Bean
    public Binding binding(Queue biQueue, DirectExchange biExchange){
        return BindingBuilder.bind(biQueue).to(biExchange).with(BI_ROUTING_KEY);
    }

    @PostConstruct
    public void init(){
        System.out.println("RabbitMQConfig (含死信队列) 加载成功");
    }

}
