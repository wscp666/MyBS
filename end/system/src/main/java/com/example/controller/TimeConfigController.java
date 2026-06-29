package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.pojo.TimeConfig;
import com.example.services.TimeConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/timeConfig")
public class TimeConfigController {
    @Autowired
    private TimeConfigService timeConfigService;

    //分页查询时段配置信息
    @GetMapping("/timeConfigList")
    public Result getTimeConfigList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            IPage<TimeConfig> page = timeConfigService.getTimeConfigList(pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取时段配置列表失败：" + e.getMessage());
        }
    }

    //新增一条时段信息
    @PostMapping("/addTimeConfig")
    public Result addTimeConfig(@RequestBody TimeConfig timeConfig) {
        return timeConfigService.addTimeConfig(timeConfig);
    }

    //修改一条时段信息
    @PostMapping("/updateTimeConfig")
    public Result updateTimeConfig(@RequestBody TimeConfig timeConfig) {
        return timeConfigService.updateTimeConfig(timeConfig);
    }

    //删除一条时段信息
    @PostMapping("/deleteTimeConfig")
    public Result deleteTimeConfig(@RequestBody TimeConfig timeConfig) {
        return timeConfigService.deleteTimeConfig(timeConfig.getId());
    }
}
