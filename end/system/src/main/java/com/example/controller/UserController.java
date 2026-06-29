package com.example.controller;

import com.example.common.Result;
import com.example.pojo.CarInf;
import com.example.pojo.Reservation;
import com.example.pojo.VisitorInf;
import com.example.services.CarTypeService;
import com.example.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private CarTypeService carTypeService;

    //访客登录
    @PostMapping("/login")
    public Result login(@RequestBody VisitorInf loginRequest) {
        return userService.login(loginRequest.getVisitorId(), loginRequest.getPassword());
    }

    //注册
    @PostMapping("/register")
    public Result register(@RequestBody VisitorInf visitorInf) {
        return userService.register(visitorInf);
    }

    //重置密码
    @PostMapping("/findPassword")
    public Result findPassword(@RequestBody VisitorInf visitorInf) {
        return userService.findPassword(visitorInf);
    }

    //查询个人信息
    @GetMapping("/searchMyInf")
    public Result searchMyInf(@RequestParam String visitorId) {
        return userService.searchMyInf(visitorId);
    }

    //修改个人信息
    @PostMapping("/updateMyInf")
    public Result updateMyInf(@RequestBody VisitorInf visitorInf) {
        return userService.updateMyInf(visitorInf);
    }

    //查询个人车辆信息
    @GetMapping("/searchMyCarInf")
    public Result searchMyCarInf(@RequestParam String visitorId) {
        return userService.searchMyCarInf(visitorId);
    }

    //查询车辆类型
    @GetMapping("/searchCarType")
    public Result searchCarType() {
        return carTypeService.searchCarType();
    }

    //修改个人车辆信息
    @PostMapping("/updateMyCarInf")
    public Result updateMyCarInf(@RequestBody CarInf carInf) {
        return userService.updateMyCarInf(carInf);
    }

    //查询校区
    @GetMapping("/searchCampus")
    public Result searchCampus() {
        return userService.searchCampus();
    }

    //查询学院
    @GetMapping("/searchCollege")
    public Result searchCollege() {
        return userService.searchCollege();
    }

    //查询具体被访人信息（根据姓名、学院、校区）：
    @GetMapping("/searchInterviewee")
    public Result searchInterviewee(@RequestParam String name,
                                    @RequestParam String campus,
                                    @RequestParam String college) {
        return userService.searchInterviewee(name, campus, college);
    }

    //提交预约请求
    @PostMapping("/reservation")
    public Result reservation(@RequestBody Reservation reservation) {
        return userService.submitReservation(reservation);
    }

    //查询预约中（0）的信息
    @GetMapping("/searchFinalStatus0")
    public Result searchFinalStatus0(@RequestParam String visitorId) {
        return userService.searchFinalStatus0(visitorId);
    }

    //查询已通过（1）的信息
    @GetMapping("/searchFinalStatus1")
    public Result searchFinalStatus1(@RequestParam String visitorId) {
        return userService.searchFinalStatus1(visitorId);
    }

    //查询已取消（2）的信息
    @GetMapping("/searchFinalStatus2")
    public Result searchFinalStatus2(@RequestParam String visitorId) {
        return userService.searchFinalStatus2(visitorId);
    }

    //查询已驳回（3）的信息
    @GetMapping("/searchFinalStatus3")
    public Result searchFinalStatus3(@RequestParam String visitorId) {
        return userService.searchFinalStatus3(visitorId);
    }

    //取消预约
    @PostMapping("/cancelFinalStatus")
    public Result cancelFinalStatus(@RequestBody Reservation reservation) {
        return userService.cancelFinalStatus(reservation.getId());
    }

    //访客查看公告通知
    @GetMapping("/searchnotice")
    public Result searchNotice() {
        return userService.searchNotice();
    }

    //入校
    @PostMapping("/enterCampus")
    public Result enterCampus(@RequestBody java.util.Map<String, Integer> params) {
        Integer id = params.get("id");
        return userService.enterCampus(id);
    }

    //出校
    @PostMapping("/leaveCampus")
    public Result leaveCampus(@RequestBody java.util.Map<String, Integer> params) {
        Integer id = params.get("id");
        return userService.leaveCampus(id);
    }

    //付款
    @PostMapping("/payParkingFee")
    public Result payParkingFee(@RequestBody java.util.Map<String, Object> params) {
        Integer id = (Integer) params.get("id");
        Float money = ((Number) params.get("money")).floatValue();
        return userService.payParkingFee(id, money);
    }

//    @GetMapping("/getNoticeById")
//    public Result getNoticeById(@RequestParam Integer id) {
//        return userService.getNoticeById(id);
//    }
    
}
