package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.pojo.VisitorInf;
import com.example.services.VisitorInfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/visitor")
public class VisitorInfController {

    @Autowired
    private VisitorInfService visitorInfService;

    //分页查询访客信息
    @GetMapping("/list")
    public Result getVisitorList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            IPage<VisitorInf> page = visitorInfService.getVisitorList(pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取访客列表失败：" + e.getMessage());
        }
    }

    //通过id查询访客信息
    @GetMapping("/selectByVisitorId")
    public Result selectByVisitorId(@RequestParam String visitorId) {
        return visitorInfService.selectByVisitorId(visitorId);
    }

    //修改状态
    @PostMapping("/updateVisitor")
    public Result updateVisitor(@RequestBody VisitorInf visitorInf) {
        return visitorInfService.updateVisitor(visitorInf);
    }

    //重置密码
    @PostMapping("/resetPassword")
    public Result resetPassword(@RequestBody VisitorInf visitorInf) {
        return visitorInfService.resetPassword(visitorInf);
    }
}
