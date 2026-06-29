package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.Result;
import com.example.pojo.Reservation;
import com.example.services.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    //管理员分页查询预约信息
    @GetMapping("/list")
    public Result getReservationList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "college", required = false) String college,
            @RequestParam(value = "major", required = false) String major,
            @RequestParam(value = "sId", required = false) String sId) {
        try {
            IPage<Reservation> page = reservationService.getReservationList(pageNum, pageSize, college, major, sId);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取预约列表失败：" + e.getMessage());
        }
    }

    //管理员通过id或日期查询具体预约信息
    @GetMapping("/search")
    public Result searchReservations(
            @RequestParam(value = "visitorId", required = false) String visitorId,
            @RequestParam(value = "date", required = false) String date) {
        return reservationService.searchReservations(visitorId, date);
    }

    //审核通过或驳回
    @PostMapping("/audit")
    public Result auditReservation(@RequestBody Reservation reservation) {
        if (reservation.getStatus() != null && reservation.getStatus() == 2) {
            reservation.setFinalStatus(3);
        }
        
        return reservationService.auditReservation(reservation);
    }
}
