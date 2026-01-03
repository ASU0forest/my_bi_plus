package com.asuo.my_bi_app;

import com.asuo.my_bi_app.manager.AiManager;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MyBiAppApplicationTests {

    @Resource
    private AiManager aiManager;



    @Test
    void contextLoads() {}
    @Test
    void testAi() {
        // 1. 准备参数
        String systemPrompt = "你是一个只会说夸人话的助手，无论我说什么，你都要夸我。";
        String userMessage = "我写代码写得头好痛";

        // 2. 调用你的 Manager
        String answer = aiManager.doChat(systemPrompt, userMessage);

        // 3. 打印结果
        System.out.println("--------------------------------");
        System.out.println("AI 回复：" + answer);
        System.out.println("--------------------------------");
    }


}
