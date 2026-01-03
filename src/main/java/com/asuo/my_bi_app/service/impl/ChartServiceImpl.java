package com.asuo.my_bi_app.service.impl;

import com.asuo.my_bi_app.mapper.ChartMapper;
import com.asuo.my_bi_app.model.entity.Chart;
import com.asuo.my_bi_app.service.ChartService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ChartServiceImpl extends ServiceImpl<ChartMapper, Chart> implements ChartService {

}
