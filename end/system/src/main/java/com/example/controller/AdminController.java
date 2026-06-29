package com.example.controller;

import com.example.common.Result;
import com.example.pojo.Admin;
import com.example.services.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;
    //登录
    @GetMapping("/login")
    public Result login(@RequestParam("user_id") String userId, String password){
        System.out.println("**********************************************************************");
        System.out.println("userId: " + userId);
        System.out.println("password: " + password);
        return adminService.login(userId, password);
    }


    //管理员管理 查询（一级管理员查所有）
    @GetMapping("/list")
    public Result getAdminList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return adminService.getAdminList(pageNum, pageSize);
    }

    //管理员管理 查询（二级查三级）
    @GetMapping("/thirdLevelList")
    public Result getThirdLevelAdminList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam("college") String college) {
        return adminService.getThirdLevelAdminList(pageNum, pageSize, college);
    }

    //管理员管理 通过账号查询（二级查三级）
    @GetMapping("/selectThirdLevelById")
    public Result selectThirdLevelAdminById(
            @RequestParam("userId") String userId,
            @RequestParam("college") String college) {
        return adminService.selectThirdLevelAdminById(userId, college);
    }

    //管理员管理修改功能
    @PostMapping("/updateAdmin")
    public Result updateAdmin(@RequestBody Admin admin) {
        return adminService.updateAdmin(admin);
    }

    //管理员管理删除管理员
    @PostMapping("/deleteAdmin")
    public Result deleteAdmin(@RequestBody Admin admin) {
        return adminService.deleteAdmin(admin.getUserId());
    }

    //管理员管理新增管理员
    @PostMapping("/addAdmin")
    public Result addAdmin(@RequestBody Admin admin) {
        return adminService.addAdmin(admin);
    }

    //管理员管理重置密码
    @PostMapping("/resetPassword")
    public Result resetPassword(@RequestBody Admin admin) {
        return adminService.resetPassword(admin.getUserId());
    }

    //管理员管理二级授予三级管理员二级权限
    @PostMapping("/updateVirtualGrade")
    public Result updateVirtualGrade(@RequestBody Admin admin) {
        return adminService.updateVirtualGrade(admin.getUserId(), admin.getVirtualGrade());
    }

    //查询校区（时段配置功能中、管理员管理）
    @GetMapping("/getColleges")
    public Result getColleges() {
        return adminService.getColleges();
    }

    //个人中心 查询个人信息
    @GetMapping("/selectOneById")
    public Result selectOneById(@RequestParam("userId") String userId) {
        System.out.println("**********************************************************************");
        System.out.println("userId: " + userId);
        return adminService.selectOneById(userId);
    }

    //个人中心 修改个人信息（手机号或密码）
    @PostMapping("/updateAdminPerson")
    public Result updateAdminPerson(@RequestBody Admin admin){
        System.out.println("**********************************************************************");
        System.out.println("收到请求参数：");
        System.out.println("userId: " + admin.getUserId());
        System.out.println("name: " + admin.getName());
        System.out.println("college: " + admin.getCollege());
        System.out.println("password: " + admin.getPassword());
        System.out.println("campus: " + admin.getCampus());
        System.out.println("phone: " + admin.getPhone());
        System.out.println("grade: " + admin.getGrade());
        return adminService.updateAdminPerson(admin);
    }

}
