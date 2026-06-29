package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.ReservationMapper;
import com.example.pojo.Reservation;
import com.example.services.ReservationService;
import org.springframework.stereotype.Service;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Override
    public IPage<Reservation> getReservationList(Integer pageNum, Integer pageSize, String college, String major, String sId) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        
        if (college != null && !college.trim().isEmpty()) {
            queryWrapper.eq(Reservation::getCollege, college.trim());
        }
        
        if (major != null && !major.trim().isEmpty()) {
            if (sId != null && !sId.trim().isEmpty()) {
                queryWrapper.and(wrapper -> wrapper
                    .eq(Reservation::getMajor, major.trim())
                    .or()
                    .eq(Reservation::getSId, sId.trim())
                );
            } else {
                queryWrapper.eq(Reservation::getMajor, major.trim());
            }
        }
        
        queryWrapper.orderByAsc(Reservation::getFinalStatus)
                   .orderByAsc(Reservation::getStatus)
                   .orderByDesc(Reservation::getId);

        IPage<Reservation> reservationPage = this.page(page, queryWrapper);

        return reservationPage;
    }

    @Override
    public Result searchReservations(String visitorId, String date) {
        try {
            LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
            
            boolean hasVisitorId = visitorId != null && !visitorId.trim().isEmpty();
            boolean hasDate = date != null && !date.trim().isEmpty();
            
            if (!hasVisitorId && !hasDate) {
                return Result.error("请至少输入一个查询条件");
            }
            
            if (hasVisitorId && hasDate) {
                queryWrapper.eq(Reservation::getVisitorId, visitorId.trim())
                           .eq(Reservation::getDate, date);
            } else if (hasVisitorId) {
                queryWrapper.eq(Reservation::getVisitorId, visitorId.trim());
            } else {
                queryWrapper.eq(Reservation::getDate, date);
            }
            
            queryWrapper.orderByAsc(Reservation::getFinalStatus)
                       .orderByDesc(Reservation::getStatus)
                       .orderByDesc(Reservation::getId);
            
            java.util.List<Reservation> reservations = getBaseMapper().selectList(queryWrapper);
            
            return Result.success(reservations);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @Override
    public Result auditReservation(Reservation reservation) {
        try {
            if (reservation.getId() == null) {
                return Result.error("预约ID不能为空");
            }
            
            Reservation existReservation = this.getById(reservation.getId());
            if (existReservation == null) {
                return Result.error("预约记录不存在");
            }
            
            com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Reservation> updateWrapper = 
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
            updateWrapper.eq("id", reservation.getId());

            if (reservation.getUserId2() != null) {
                updateWrapper.set("user_id2", reservation.getUserId2());
            }
            if (reservation.getUserId3() != null) {
                updateWrapper.set("user_id3", reservation.getUserId3());
            }
            if (reservation.getFinalStatus() != null) {
                updateWrapper.set("final_status", reservation.getFinalStatus());
            }
            if (reservation.getStatus() != null) {
                updateWrapper.set("status", reservation.getStatus());
            }
            if (reservation.getRelative() != null && !reservation.getRelative().trim().isEmpty()) {
                updateWrapper.set("relative", reservation.getRelative().trim());
            }
            if (reservation.getFeedback() != null && !reservation.getFeedback().trim().isEmpty()) {
                updateWrapper.set("feedback", reservation.getFeedback().trim());
            }
            if (reservation.getAuditTime2() != null) {
                updateWrapper.set("audit_time2", java.time.LocalDateTime.now());
            }
            if (reservation.getAuditTime3() != null) {
                updateWrapper.set("audit_time3", java.time.LocalDateTime.now());
            }
            
            boolean success = this.update(updateWrapper);
            
            if (success) {
                return Result.success("审核成功");
            } else {
                return Result.error("审核失败");
            }
        } catch (Exception e) {
            return Result.error("审核失败：" + e.getMessage());
        }
    }
}
