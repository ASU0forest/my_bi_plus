package com.asuo.my_bi_app.model.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ChartQueryRequest implements Serializable {
    private String name; // 按图表名称搜
    private String goal; // 按分析目标搜
    private String chartType; // 按类型搜
    
    private int current = 1; // 当前页
    private int pageSize = 10; // 每页几条

    @Serial
    private static final long serialVersionUID = 1L;


}