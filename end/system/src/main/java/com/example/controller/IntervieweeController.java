package com.example.controller;

import com.example.common.Result;
import com.example.pojo.Interviewee;
import com.example.services.IntervieweeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/interviewee")
public class IntervieweeController {

    @Autowired
    private IntervieweeService intervieweeService;

    //分页查询
    @GetMapping("/list")
    public Result getIntervieweeList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "college", required = false) String college,
            @RequestParam(value = "major", required = false) String major) {
        return intervieweeService.getIntervieweeList(pageNum, pageSize, college, major);
    }

    //根据sid或手机号查询信息
    @GetMapping("/selectBySIdOrPhone")
    public Result selectBySIdOrPhone(
            @RequestParam(value = "sId", required = false) String sId,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "college", required = false) String college,
            @RequestParam(value = "major", required = false) String major) {
        return intervieweeService.selectBySIdOrPhone(sId, phone, college, major);
    }

    //修改状态
    @PostMapping("/updateInterviewee")
    public Result updateInterviewee(@RequestBody Interviewee interviewee) {
        return intervieweeService.updateInterviewee(interviewee);
    }
}
