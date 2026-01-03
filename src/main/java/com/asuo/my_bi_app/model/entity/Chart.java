package com.asuo.my_bi_app.model.entity;



import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@TableName(value = "chart")
@Data
public class Chart implements Serializable {



    @TableId(type = IdType.AUTO)//让id自增
    private Long id;

    private String goal;

    private String name;

    private String chartData;

    private String chartType;

    private String genChart;

    private String genResult;

    private String status;

    private  String execMessage;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableLogic
    private Integer isDelete;

    @Serial
    private static final long serialVersionUID = 1L;

}
