package com.asuo.my_bi_app.manager;


import jakarta.annotation.Resource;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

@Service
public class RedisLimiterManager {

    @Resource
    private RedissonClient redissonClient;


    public void doRateLimit(String key){

        // 1. 创建一个限流器，名字叫 key
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);

        // 2. 设置规则：
        // RateType.OVERALL: 全局限流
        // 2, 1, RateIntervalUnit.SECONDS: 每 20 秒钟，允许生成 1 个令牌
        // 也就是说，每秒最多请求 1 次
        rateLimiter.trySetRate(RateType.OVERALL, 1, 1, RateIntervalUnit.MINUTES);


        // 3. 尝试拿 1 个令牌
        boolean canOp = rateLimiter.tryAcquire(1);

        if(!canOp){
            throw new RuntimeException("请求太频繁，请稍后再试");
        }
    }

}
