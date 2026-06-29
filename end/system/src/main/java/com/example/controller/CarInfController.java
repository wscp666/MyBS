package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.pojo.CarInf;
import com.example.services.CarInfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/car")
public class CarInfController {

    @Autowired
    private CarInfService carInfService;

    //车辆管理查询
    @GetMapping("/list")
    public Result getCarList(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<CarInf> page = carInfService.getCarInfPage(pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取车辆列表失败：" + e.getMessage());
        }
    }

    //车辆管理通过id查询
    @GetMapping("/selectByVisitorId")
    public Result selectByVisitorId(@RequestParam String visitorId) {
        return carInfService.selectByVisitorId(visitorId);
    }

    //车辆管理修改状态
    @PostMapping("/updateCar")
    public Result updateCar(@RequestBody CarInf carInf) {
        try {
            if (carInf.getId() == null) {
                return Result.error("ID不能为空");
            }
            
            if (carInf.getStatus() == null) {
                return Result.error("状态不能为空");
            }
            
            if (carInf.getStatus() == 0 && (carInf.getReason() == null || carInf.getReason().trim().isEmpty())) {
                return Result.error("状态为异常时，必须填写异常原因");
            }
            
            CarInf existingCar = carInfService.getById(carInf.getId());
            if (existingCar == null) {
                return Result.error("车辆信息不存在");
            }
            
            com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<CarInf> updateWrapper = 
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
            updateWrapper.eq("id", carInf.getId());
            updateWrapper.set("status", carInf.getStatus());
            
            if (carInf.getStatus() == 1) {
                updateWrapper.set("reason", null);
            } else if (carInf.getStatus() == 0) {
                updateWrapper.set("reason", carInf.getReason() != null ? carInf.getReason().trim() : null);
            }
            
            boolean success = carInfService.update(updateWrapper);
            
            if (success) {
                return Result.success("修改成功");
            } else {
                return Result.error("修改失败");
            }
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }

}
