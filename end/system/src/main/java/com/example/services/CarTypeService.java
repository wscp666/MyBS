package com.example.services;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.CarType;

public interface CarTypeService extends IService<CarType> {
    Result searchCarType();

    IPage<CarType> getCarTypeList(Integer pageNum, Integer pageSize);

    Result addCarType(CarType carType);

    Result deleteCarType(Integer id);
}
