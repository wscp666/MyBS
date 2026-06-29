package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.pojo.College;
import com.example.services.CollegeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/college")
public class CollegeController {

    @Autowired
    private CollegeService collegeService;

    //查询
    @GetMapping("/list")
    public Result getCollegeList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            IPage<College> page = collegeService.getCollegeList(pageNum, pageSize);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取部门列表失败：" + e.getMessage());
        }
    }

    //新增
    @PostMapping("/add")
    public Result addCollege(@RequestBody College college) {
        return collegeService.addCollege(college);
    }
    //删除
    @DeleteMapping("/delete/{id}")
    public Result deleteCollege(@PathVariable Integer id) {
        return collegeService.deleteCollege(id);
    }
}
