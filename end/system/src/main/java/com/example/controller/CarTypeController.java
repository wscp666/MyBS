package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.pojo.CarType;
import com.example.services.CarTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/carType")
public class CarTypeController {

    @Autowired
    private CarTypeService carTypeService;

    //查询
    @GetMapping("/list")
    public Result getCarTypeList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            IPage<CarType> page = carTypeService.getCarTypeList(pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取车辆类型列表失败：" + e.getMessage());
        }
    }

    //新增
    @PostMapping("/add")
    public Result addCarType(@RequestBody CarType carType) {
        return carTypeService.addCarType(carType);
    }

    //删除
    @DeleteMapping("/delete/{id}")
    public Result deleteCarType(@PathVariable Integer id) {
        return carTypeService.deleteCarType(id);
    }
}
