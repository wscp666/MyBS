package com.example.services;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.TimeConfig;

public interface TimeConfigService extends IService<TimeConfig> {
    IPage<TimeConfig> getTimeConfigList(Integer pageNum, Integer pageSize);
    
    Result addTimeConfig(TimeConfig timeConfig);
    
    Result updateTimeConfig(TimeConfig timeConfig);
    
    Result deleteTimeConfig(Integer id);
}
