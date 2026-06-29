package com.example.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.CarInf;
import com.example.pojo.Reservation;
import com.example.pojo.VisitorInf;

public interface UserService extends IService<VisitorInf> {
    
    Result login(String visitorId, String password);
    
    Result searchMyInf(String visitorId);
    
    Result searchMyCarInf(String visitorId);
    
    Result searchCampus();
    
    Result searchCollege();

    Result searchInterviewee(String name, String campus, String college);
    
    Result submitReservation(Reservation reservation);
    
    Result searchFinalStatus0(String visitorId);
    
    Result searchFinalStatus1(String visitorId);
    
    Result searchFinalStatus2(String visitorId);
    
    Result searchFinalStatus3(String visitorId);
    
    Result cancelFinalStatus(Integer id);
    
    Result searchNotice();
    
//    Result getNoticeById(Integer id);
    
    Result updateMyCarInf(CarInf carInf);
    
    Result updateMyInf(VisitorInf visitorInf);
    
    Result register(VisitorInf visitorInf);
    
    Result findPassword(VisitorInf visitorInf);
    
    Result enterCampus(Integer id);
    
    Result leaveCampus(Integer id);
    
    Result payParkingFee(Integer id, Float money);
}
