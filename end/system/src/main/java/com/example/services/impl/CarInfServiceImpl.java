package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.CarInfMapper;
import com.example.pojo.CarInf;
import com.example.services.CarInfService;
import org.springframework.stereotype.Service;

@Service
public class CarInfServiceImpl extends ServiceImpl<CarInfMapper, CarInf> implements CarInfService {
    
    @Override
    public IPage<CarInf> getCarInfPage(Integer pageNum, Integer pageSize) {
        Page<CarInf> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CarInf> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(CarInf::getStatus);
        return this.page(page, queryWrapper);
    }
    
    @Override
    public Result selectByVisitorId(String visitorId) {
        try {
            if (visitorId == null || visitorId.trim().isEmpty()) {
                return Result.error("访客账号不能为空");
            }
            
            LambdaQueryWrapper<CarInf> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CarInf::getVisitorId, visitorId.trim());
            CarInf carInf = getBaseMapper().selectOne(queryWrapper);
            
            return Result.success(carInf);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

}
