package com.asuo.my_bi_app.manager;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiManager {

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.url}")
    private String url;


    public String doChat(String systemPrompt, String userMessage){
        Map<String, Object> body = new HashMap<>();
        body.put("model", "glm-4-flash");
        body.put("temperature", 0);

        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);

        body.put("messages", new Object[]{systemMsg, userMsg});

        String jsonBody = JSONUtil.toJsonStr(body);
        try(HttpResponse response = HttpRequest
                .post(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .timeout(40000)
                .body(jsonBody)
                .execute()){
            if (!response.isOk()) {
                System.out.println("【请求报错】API 返回内容: " + response.body());
                throw new RuntimeException("请求失败，状态码：" + response.getStatus());
            }
            // 4. 解析结果
            // DeepSeek 返回的是一大串 JSON，我们要把 extract 出来
            String resultJson = response.body();
            JSONObject jsonObject = JSONUtil.parseObj(resultJson);
            JSONArray choices = jsonObject.getJSONArray("choices");
            if(choices == null || choices.isEmpty()){
                throw new RuntimeException("AI 响应异常");
            }
            JSONObject choice = (JSONObject) choices.get(0);
            JSONObject message = choice.getJSONObject("message");
            return message.getStr("content");


        }


    }

}
