package com.asuo.my_bi_app.controller;

import cn.hutool.core.io.FileUtil;
import com.alibaba.excel.EasyExcel;
import com.asuo.my_bi_app.common.BaseResponse;
import com.asuo.my_bi_app.common.BusinessException;
import com.asuo.my_bi_app.common.ResultUtils;
import com.asuo.my_bi_app.common.UserConstant;
import com.asuo.my_bi_app.config.RabbitMQConfig;
import com.asuo.my_bi_app.manager.RedisLimiterManager;
import com.asuo.my_bi_app.model.dto.ChartQueryRequest;
import com.asuo.my_bi_app.model.entity.Chart;
import com.asuo.my_bi_app.model.entity.User;
import com.asuo.my_bi_app.service.ChartService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;


@RestController
@RequestMapping("/chart")
public class ChartController {



    @Resource
    private ChartService chartService;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private RedisLimiterManager redisLimiterManager;


    @PostMapping("/gen")
    public BaseResponse<String> genChartByAi(
            @RequestPart("file") MultipartFile file,
            @RequestPart("goal") String goal,
            HttpServletRequest request) throws IOException {

        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (loginUser == null) {
            throw new BusinessException(401, "未登录");
        }

        redisLimiterManager.doRateLimit("genChartByAi_" + loginUser.getId());

        List<Map<Integer, String>> dataList = EasyExcel.read(file.getInputStream())
                .headRowNumber(0)
                .sheet(0)
                .doReadSync();

        StringBuilder csvBuilder = new StringBuilder();
        for (Map<Integer, String> map : dataList) {
            String str = String.join(",", map.values());
            csvBuilder.append(str).append("\n");
        }
        // 3. 构造提示词 (Prompt) - 关键步骤
        // 系统预设：告诉 AI 它的身份和输出格式

        // 用户输入：拼接真实数据
        StringBuilder userMessage = new StringBuilder();
        userMessage.append("分析需求：").append(goal).append("\n");
        userMessage.append("原始数据：\n").append(csvBuilder);




        Chart chart = new Chart();

        chart.setGoal(goal);
        chart.setName(FileUtil.mainName(file.getOriginalFilename()));
        chart.setChartData(csvBuilder.toString());
        chart.setChartType("AI生成");
        chart.setStatus("wait");
        chart.setUserId(loginUser.getId());

        boolean saveResult = chartService.save(chart);
        if (!saveResult) {
            return ResultUtils.error(500, "图表保存失败");
        }

        Long newChartId = chart.getId();
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BI_EXCHANGE_NAME,
                RabbitMQConfig.BI_ROUTING_KEY,
                String.valueOf(newChartId)
        );
        return ResultUtils.success("任务已提交，ID：" + newChartId);
    }

    @PostMapping("/my/list/page")
    public BaseResponse<Page<Chart>> listMyChartByPage(@RequestBody ChartQueryRequest chartQueryRequest,
                                                       HttpServletRequest request) {
        long current = chartQueryRequest.getCurrent();
        long size = chartQueryRequest.getPageSize();

        // 限制爬虫
        if (size > 20) { size = 20; }
        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (loginUser == null) {
            throw new BusinessException(401, "未登录");
        }
        // 构建查询条件
        QueryWrapper<Chart> queryWrapper = new QueryWrapper<>();

        queryWrapper.eq("user_id", loginUser.getId());
        // 2. 倒序排列 (最新的在最前面)
        queryWrapper.orderByDesc("create_time");
        // 3. 支持模糊搜索
        String name = chartQueryRequest.getName();
        if (StringUtils.isNotBlank(name)) {
            queryWrapper.like("name", name);
        }

        // 执行分页查询
        Page<Chart> page = chartService.page(new Page<>(current, size), queryWrapper);

        return ResultUtils.success(page);
    }



}
