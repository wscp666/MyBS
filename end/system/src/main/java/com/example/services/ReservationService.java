package com.example.services;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.Reservation;

public interface ReservationService extends IService<Reservation> {
    IPage<Reservation> getReservationList(Integer pageNum, Integer pageSize, String college, String major, String sId);
    
    Result searchReservations(String visitorId, String date);
    
    Result auditReservation(Reservation reservation);
}
