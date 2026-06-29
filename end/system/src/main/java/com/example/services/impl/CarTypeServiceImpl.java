package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.CarTypeMapper;
import com.example.pojo.CarType;
import com.example.services.CarTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarTypeServiceImpl extends ServiceImpl<CarTypeMapper, CarType> implements CarTypeService {
    
    @Override
    public Result searchCarType() {
        try {
            List<CarType> carTypeList = getBaseMapper().selectList(null);
            return Result.success(carTypeList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @Override
    public IPage<CarType> getCarTypeList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<CarType> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CarType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(CarType::getId);

        IPage<CarType> carTypePage = this.page(page, queryWrapper);

        return carTypePage;
    }

    @Override
    public Result addCarType(CarType carType) {
        try {
            if (carType.getName() == null || carType.getName().trim().isEmpty()) {
                return Result.error("车辆类型名称不能为空");
            }

            boolean success = this.save(carType);

            if (success) {
                return Result.success("新增成功");
            } else {
                return Result.error("新增失败");
            }
        } catch (Exception e) {
            return Result.error("新增失败：" + e.getMessage());
        }
    }

    @Override
    public Result deleteCarType(Integer id) {
        try {
            if (id == null) {
                return Result.error("ID不能为空");
            }

            CarType existCarType = this.getById(id);
            if (existCarType == null) {
                return Result.error("车辆类型不存在");
            }

            boolean success = this.removeById(id);

            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
