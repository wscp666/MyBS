package com.example.services;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.CarInf;

public interface CarInfService extends IService<CarInf> {
    IPage<CarInf> getCarInfPage(Integer pageNum, Integer pageSize);
    
    Result selectByVisitorId(String visitorId);
}
