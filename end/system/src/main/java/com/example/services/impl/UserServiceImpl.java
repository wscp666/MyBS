package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.*;
import com.example.pojo.CarInf;
import com.example.pojo.College;
import com.example.pojo.Interviewee;
import com.example.pojo.Notice;
import com.example.pojo.Reservation;
import com.example.pojo.TimeConfig;
import com.example.pojo.VisitorInf;
import com.example.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, VisitorInf> implements UserService {

    @Autowired
    private CarInfMapper carInfMapper;
    
    @Autowired
    private CarTypeMapper carTypeMapper;
    
    @Autowired
    private IntervieweeMapper intervieweeMapper;
    
    @Autowired
    private CollegeMapper collegeMapper;
    
    @Autowired
    private ReservationMapper reservationMapper;
    
    @Autowired
    private TimeConfigMapper timeConfigMapper;
    
    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public Result login(String visitorId, String password) {
        VisitorInf visitor = this.getById(visitorId);
        
        if (visitor == null) {
            return Result.error("账号或密码错误");
        }
        
        if (!password.equals(visitor.getPassword())) {
            return Result.error("账号或密码错误");
        }
        
        if (visitor.getStatus() != null && visitor.getStatus() == 0) {
            String reason = visitor.getReason() != null ? visitor.getReason() : "未知原因";
            return Result.error("该账号状态异常：" + reason);
        }
        
        return Result.success(visitor);
    }
    
    @Override
    public Result searchMyInf(String visitorId) {
        try {
            VisitorInf visitor = this.getById(visitorId);
            if (visitor == null) {
                return Result.error("用户不存在");
            }
            return Result.success(visitor);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchMyCarInf(String visitorId) {
        try {
            QueryWrapper<CarInf> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            CarInf carInf = carInfMapper.selectOne(queryWrapper);
            
            if (carInf == null) {
                return Result.success(null);
            }
            return Result.success(carInf);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchCampus() {
        try {
            QueryWrapper<College> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("grade", 0);
            List<College> colleges = collegeMapper.selectList(queryWrapper);
            
            List<String> campusList = colleges.stream()
                    .map(College::getName)
                    .collect(Collectors.toList());
            
            return Result.success(campusList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchCollege() {
        try {
            QueryWrapper<College> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("grade", 1);
            List<College> colleges = collegeMapper.selectList(queryWrapper);
            
            List<String> collegeList = colleges.stream()
                    .map(College::getName)
                    .collect(Collectors.toList());
            
            return Result.success(collegeList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @Override
    public Result searchInterviewee(String name, String campus, String college) {
        try {
            QueryWrapper<Interviewee> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("name", name);       // 改为精准查询
            queryWrapper.eq("campus", campus);   // 校区精准查询
            queryWrapper.eq("college", college); // 学院精准查询
            List<Interviewee> interviewees = intervieweeMapper.selectList(queryWrapper);

            if (interviewees == null || interviewees.isEmpty()) {
                return Result.success(List.of());
            }
            return Result.success(interviewees);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result submitReservation(Reservation reservation) {
        try {
            String visitorId = reservation.getVisitorId();
            
            QueryWrapper<CarInf> carQueryWrapper = new QueryWrapper<>();
            carQueryWrapper.eq("visitor_id", visitorId);
            CarInf carInf = carInfMapper.selectOne(carQueryWrapper);
            
            if (carInf != null && carInf.getStatus() == 0) {
                return Result.error("车辆状态异常：" + (carInf.getReason() != null ? carInf.getReason() : "未说明"));
            }
            
            String sId = reservation.getSId();
            if (sId == null || sId.trim().isEmpty()) {
                return Result.error("被访人ID不能为空");
            }
            
            Interviewee interviewee = intervieweeMapper.selectById(sId);
            
            if (interviewee == null) {
                return Result.error("被访人不存在");
            }
            
            if (interviewee.getStatus() == 0) {
                return Result.error("被访人状态异常：" + (interviewee.getReason() != null ? interviewee.getReason() : "未说明"));
            }
            
            String reservationCampus = reservation.getCampus();
            String reservationName = reservation.getName();
            String reservationCollege = reservation.getCollege();
            
            if (reservationCampus == null || !reservationCampus.equals(interviewee.getCampus())) {
                return Result.error("到访校区与被访人信息不匹配");
            }
            
            if (reservationName == null || !reservationName.equals(interviewee.getName())) {
                return Result.error("被访人姓名与信息不匹配");
            }
            
            if (reservationCollege == null || !reservationCollege.equals(interviewee.getCollege())) {
                return Result.error("到访部门与信息不匹配");
            }
            
            Result timeCheckResult = checkTimeConfig(reservation);
            if (!"200".equals(timeCheckResult.getCode())) {
                return timeCheckResult;
            }
            
            reservation.setStatus(0);
            reservation.setFinalStatus(0);
            reservation.setCreateTime(LocalDateTime.now());
            
            reservationMapper.insert(reservation);
            
            return Result.success("预约提交成功");
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchFinalStatus0(String visitorId) {
        try {
            QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            queryWrapper.and(wrapper -> wrapper
                .and(w -> w.eq("status", 0).eq("final_status", 0))
                .or(w -> w.eq("status", 1).eq("final_status", 0))
            );
            queryWrapper.orderByDesc("create_time");
            List<Reservation> records = reservationMapper.selectList(queryWrapper);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchFinalStatus1(String visitorId) {
        try {
            QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            queryWrapper.eq("final_status", 1);
            queryWrapper.orderByDesc("create_time");
            List<Reservation> records = reservationMapper.selectList(queryWrapper);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchFinalStatus2(String visitorId) {
        try {
            QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            queryWrapper.eq("final_status", 2);
            queryWrapper.orderByDesc("create_time");
            List<Reservation> records = reservationMapper.selectList(queryWrapper);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchFinalStatus3(String visitorId) {
        try {
            QueryWrapper<Reservation> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            queryWrapper.and(wrapper -> wrapper
                .eq("status", 2)
                .or()
                .eq("final_status", 3)
            );
            queryWrapper.orderByDesc("create_time");
            List<Reservation> records = reservationMapper.selectList(queryWrapper);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result cancelFinalStatus(Integer id) {
        try {
            if (id == null) {
                return Result.error("预约ID不能为空");
            }
            
            Reservation reservation = reservationMapper.selectById(id);
            if (reservation == null) {
                return Result.error("预约记录不存在");
            }
            
            if (reservation.getFinalStatus() != 0) {
                return Result.error("只有预约中的记录才能取消");
            }
            
            UpdateWrapper<Reservation> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", id);
            updateWrapper.set("final_status", 2);
            
            int rows = reservationMapper.update(null, updateWrapper);
            
            if (rows > 0) {
                return Result.success("取消预约成功");
            } else {
                return Result.error("取消预约失败");
            }
        } catch (Exception e) {
            return Result.error("取消失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result searchNotice() {
        try {
            QueryWrapper<Notice> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("status", 1);
            queryWrapper.orderByAsc("grade")
                       .orderByDesc("create_time");
            
            List<Notice> noticeList = noticeMapper.selectList(queryWrapper);
            
            return Result.success(noticeList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
//    @Override
//    public Result getNoticeById(Integer id) {
//        try {
//            if (id == null) {
//                return Result.error("公告ID不能为空");
//            }
//
//            Notice notice = noticeMapper.selectById(id);
//
//            if (notice == null) {
//                return Result.error("公告不存在");
//            }
//
//            if (notice.getStatus() != 1) {
//                return Result.error("公告已下架");
//            }
//
//            return Result.success(notice);
//        } catch (Exception e) {
//            return Result.error("查询失败：" + e.getMessage());
//        }
//    }
    
    private Result checkTimeConfig(Reservation reservation) {
        LocalDate date = reservation.getDate();
        LocalTime startTime = reservation.getStartTime();
        LocalTime endTime = reservation.getEndTime();
        String campus = reservation.getCampus();
        
        if (campus == null || campus.trim().isEmpty()) {
            return Result.error("校区信息不能为空");
        }
        
        QueryWrapper<TimeConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("campus", campus.trim());
        queryWrapper.orderByAsc("type");
        
        List<TimeConfig> timeConfigs = timeConfigMapper.selectList(queryWrapper);
        
        System.out.println("=== 时段配置校验 ===");
        System.out.println("预约校区: " + campus);
        System.out.println("预约日期: " + date);
        System.out.println("预约时间: " + startTime + " - " + endTime);
        System.out.println("查询到的配置数量: " + (timeConfigs != null ? timeConfigs.size() : 0));
        if (timeConfigs != null) {
            for (TimeConfig config : timeConfigs) {
                System.out.println("配置ID: " + config.getId() + 
                                 ", type: " + config.getType() + 
                                 ", campus: " + config.getCampus() +
                                 ", 生效日期: " + config.getBeginDate() + " ~ " + config.getEndDate() +
                                 ", 时段: " + config.getStartTime() + " ~ " + config.getEndTime());
            }
        }
        
        for (TimeConfig config : timeConfigs) {
            Integer type = config.getType();
            
            if (type == 3) {
                if (config.getBeginDate() != null && config.getEndDate() != null) {
                    if (!date.isBefore(config.getBeginDate()) && !date.isAfter(config.getEndDate())) {
                        if (hasTimeOverlap(startTime, endTime, config.getStartTime(), config.getEndTime())) {
                            System.out.println("校验结果: 禁止预约(type3禁行)");
                            return Result.error("该时段不可预约，请在公告中查看可通行时段");
                        }
                    }
                }
            }
        }
        
        boolean isCovered = isTimeRangeFullyCovered(startTime, endTime, date, timeConfigs);
        
        if (isCovered) {
            System.out.println("校验结果: 允许预约(时段完全覆盖)");
            return Result.success("时段校验通过");
        }
        
        System.out.println("校验结果: 禁止预约(无匹配配置)");
        return Result.error("该时段不可预约，请在公告中查看可通行时段");
    }
    
    private boolean isTimeRangeFullyCovered(LocalTime startTime, LocalTime endTime, 
                                            LocalDate date, List<TimeConfig> allConfigs) {
        List<TimeRange> allowedRanges = new ArrayList<>();
        
        for (TimeConfig config : allConfigs) {
            Integer type = config.getType();
            
            if (type == 3) {
                continue;
            }
            
            boolean dateMatch = true;
            if (type == 2) {
                if (config.getBeginDate() == null || config.getEndDate() == null) {
                    dateMatch = false;
                } else {
                    dateMatch = !date.isBefore(config.getBeginDate()) && !date.isAfter(config.getEndDate());
                }
            }
            
            if (dateMatch) {
                allowedRanges.add(new TimeRange(config.getStartTime(), config.getEndTime()));
            }
        }
        
        if (allowedRanges.isEmpty()) {
            return false;
        }
        
        allowedRanges.sort((a, b) -> a.start.compareTo(b.start));
        
        LocalTime currentPoint = startTime;
        
        while (currentPoint.isBefore(endTime)) {
            LocalTime nextPoint = null;
            
            for (TimeRange range : allowedRanges) {
                if ((range.start.isBefore(currentPoint) || range.start.equals(currentPoint)) &&
                    range.end.isAfter(currentPoint)) {
                    if (nextPoint == null || range.end.isAfter(nextPoint)) {
                        nextPoint = range.end;
                    }
                }
            }
            
            if (nextPoint == null) {
                return false;
            }
            
            currentPoint = nextPoint;
        }
        
        return true;
    }
    
    private static class TimeRange {
        LocalTime start;
        LocalTime end;
        
        TimeRange(LocalTime start, LocalTime end) {
            this.start = start;
            this.end = end;
        }
    }
    
    private boolean isTimeInRange(LocalTime reservationStart, LocalTime reservationEnd, 
                                  LocalTime configStart, LocalTime configEnd) {
        boolean startInRange = (reservationStart.isAfter(configStart) || reservationStart.equals(configStart)) 
                            && (reservationStart.isBefore(configEnd) || reservationStart.equals(configEnd));
        boolean endInRange = (reservationEnd.isAfter(configStart) || reservationEnd.equals(configStart)) 
                          && (reservationEnd.isBefore(configEnd) || reservationEnd.equals(configEnd));
        return startInRange && endInRange;
    }
    
    private boolean hasTimeOverlap(LocalTime reservationStart, LocalTime reservationEnd, 
                                   LocalTime configStart, LocalTime configEnd) {
        return reservationStart.isBefore(configEnd) && reservationEnd.isAfter(configStart);
    }
    
    @Override
    public Result updateMyInf(VisitorInf visitorInf) {
        try {
            if (visitorInf.getVisitorId() == null || visitorInf.getVisitorId().trim().isEmpty()) {
                return Result.error("访客ID不能为空");
            }
            
            QueryWrapper<VisitorInf> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorInf.getVisitorId());
            VisitorInf existVisitor = getBaseMapper().selectOne(queryWrapper);
            
            if (existVisitor == null) {
                return Result.error("用户不存在");
            }
            
            UpdateWrapper<VisitorInf> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("visitor_id", visitorInf.getVisitorId());
            
            if (visitorInf.getName() != null && !visitorInf.getName().trim().isEmpty()) {
                updateWrapper.set("name", visitorInf.getName().trim());
            }
            
            if (visitorInf.getIdType() != null && !visitorInf.getIdType().trim().isEmpty()) {
                String idType = visitorInf.getIdType().trim();
                if (!idType.equals("身份证") && !idType.equals("护照")) {
                    return Result.error("证件类型只能是身份证或护照");
                }
                updateWrapper.set("id_type", idType);
            }
            
            if (visitorInf.getIdNumber() != null && !visitorInf.getIdNumber().trim().isEmpty()) {
                String idNumber = visitorInf.getIdNumber().trim();
                String idType = visitorInf.getIdType() != null ? visitorInf.getIdType().trim() : existVisitor.getIdType();
                
                if (!validateIdNumber(idNumber, idType)) {
                    return Result.error("证件号码格式不正确");
                }
                updateWrapper.set("id_number", idNumber);
            }
            
            if (visitorInf.getDepartment() != null && !visitorInf.getDepartment().trim().isEmpty()) {
                updateWrapper.set("department", visitorInf.getDepartment().trim());
            }
            
            if (visitorInf.getPassword() != null && !visitorInf.getPassword().trim().isEmpty()) {
                String password = visitorInf.getPassword().trim();
                
                if (!validatePassword(password)) {
                    return Result.error("密码长度8-18位，需包含字母和数字");
                }
                updateWrapper.set("password", password);
            }
            
            int rows = getBaseMapper().update(null, updateWrapper);
            
            if (rows > 0) {
                return Result.success("保存成功");
            } else {
                return Result.error("保存失败");
            }
        } catch (Exception e) {
            return Result.error("保存失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result findPassword(VisitorInf visitorInf) {
        try {
            if (visitorInf.getVisitorId() == null || visitorInf.getVisitorId().trim().isEmpty()) {
                return Result.error("手机号不能为空");
            }
            
            if (visitorInf.getIdType() == null || visitorInf.getIdType().trim().isEmpty()) {
                return Result.error("证件类型不能为空");
            }
            
            if (visitorInf.getIdNumber() == null || visitorInf.getIdNumber().trim().isEmpty()) {
                return Result.error("证件号码不能为空");
            }
            
            if (visitorInf.getPassword() == null || visitorInf.getPassword().trim().isEmpty()) {
                return Result.error("新密码不能为空");
            }
            
            String visitorId = visitorInf.getVisitorId().trim();
            String idType = visitorInf.getIdType().trim();
            String idNumber = visitorInf.getIdNumber().trim();
            String newPassword = visitorInf.getPassword().trim();
            
            if (!idType.equals("身份证") && !idType.equals("护照")) {
                return Result.error("证件类型只能是身份证或护照");
            }
            
            if (!validateIdNumber(idNumber, idType)) {
                return Result.error("证件号码格式不正确");
            }
            
            if (!validatePassword(newPassword)) {
                return Result.error("密码长度 8-18 位，需包含字母和数字");
            }
            
            QueryWrapper<VisitorInf> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            queryWrapper.eq("id_type", idType);
            queryWrapper.eq("id_number", idNumber);
            VisitorInf existVisitor = getBaseMapper().selectOne(queryWrapper);
            
            if (existVisitor == null) {
                return Result.error("手机号、证件类型或证件号码不匹配，请核对后重试");
            }
            
            UpdateWrapper<VisitorInf> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("visitor_id", visitorId);
            updateWrapper.set("password", newPassword);
            
            int rows = getBaseMapper().update(null, updateWrapper);
            
            if (rows > 0) {
                return Result.success("密码重置成功");
            } else {
                return Result.error("密码重置失败");
            }
        } catch (Exception e) {
            return Result.error("密码重置失败：" + e.getMessage());
        }
    }
    
    private boolean validateIdNumber(String idNumber, String idType) {
        if (idNumber == null || idNumber.trim().isEmpty()) {
            return false;
        }
        
        if ("身份证".equals(idType)) {
            String idCardRegex = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
            return idNumber.matches(idCardRegex);
        } else if ("护照".equals(idType)) {
            String passportRegex = "^[A-Za-z0-9]{8,20}$";
            return idNumber.matches(passportRegex);
        }
        
        return false;
    }
    
    private boolean validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 18) {
            return false;
        }
        
        String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,18}$";
        return password.matches(passwordRegex);
    }
    
    @Override
    public Result register(VisitorInf visitorInf) {
        try {
            if (visitorInf.getVisitorId() == null || visitorInf.getVisitorId().trim().isEmpty()) {
                return Result.error("手机号不能为空");
            }
            
            if (visitorInf.getPassword() == null || visitorInf.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }
            
            String visitorId = visitorInf.getVisitorId().trim();
            
            QueryWrapper<VisitorInf> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", visitorId);
            VisitorInf existVisitor = getBaseMapper().selectOne(queryWrapper);
            
            if (existVisitor != null) {
                return Result.error("该手机号已注册");
            }
            
            VisitorInf newVisitor = new VisitorInf();
            newVisitor.setVisitorId(visitorId);
            newVisitor.setPassword(visitorInf.getPassword().trim());
            newVisitor.setName("访客");
            newVisitor.setStatus(1);
            newVisitor.setCreateTime(LocalDateTime.now());
            
            boolean success = getBaseMapper().insert(newVisitor) > 0;
            
            if (success) {
                CarInf carInf = new CarInf();
                carInf.setVisitorId(visitorId);
                carInf.setStatus(1);
                
                carInfMapper.insert(carInf);
                
                return Result.success("注册成功");
            } else {
                return Result.error("注册失败");
            }
        } catch (Exception e) {
            return Result.error("注册失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result updateMyCarInf(CarInf carInf) {
        try {
            if (carInf.getVisitorId() == null || carInf.getVisitorId().trim().isEmpty()) {
                return Result.error("访客ID不能为空");
            }
            
            QueryWrapper<CarInf> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("visitor_id", carInf.getVisitorId());
            CarInf existCarInf = carInfMapper.selectOne(queryWrapper);
            
            if (existCarInf == null) {
                return Result.error("车辆信息不存在，请先添加车辆信息");
            }
            
            UpdateWrapper<CarInf> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("visitor_id", carInf.getVisitorId());
            
            if (carInf.getCarType() != null && !carInf.getCarType().trim().isEmpty()) {
                updateWrapper.set("car_type", carInf.getCarType());
            }
            
            if (carInf.getPlateNumber() != null && !carInf.getPlateNumber().trim().isEmpty()) {
                String plateNumber = carInf.getPlateNumber().trim();
                
                if (!validatePlateNumber(plateNumber)) {
                    return Result.error("车牌号格式不正确");
                }
                
                updateWrapper.set("plate_number", plateNumber);
            }
            
            int rows = carInfMapper.update(null, updateWrapper);
            
            if (rows > 0) {
                return Result.success("保存成功");
            } else {
                return Result.error("保存失败");
            }
        } catch (Exception e) {
            return Result.error("保存失败：" + e.getMessage());
        }
    }
    
    private boolean validatePlateNumber(String plateNumber) {
        if (plateNumber == null || plateNumber.length() < 7 || plateNumber.length() > 8) {
            return false;
        }
        
        String regex = "^[京津沪渝冀豫云鄂湘赣辽鲁晋蒙吉黑苏浙皖闽鲁豫鄂湘粤桂琼川贵云藏陕甘青宁新][A-Z][A-Z0-9]{5,6}$";
        return plateNumber.matches(regex);
    }
    
    private List<TimeConfig> findAllTimeConfigs(Reservation reservation) {
        LocalDate date = reservation.getDate();
        LocalTime startTime = reservation.getStartTime();
        LocalTime endTime = reservation.getEndTime();
        String campus = reservation.getCampus();
        
        QueryWrapper<TimeConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("campus", campus);
        
        List<TimeConfig> allConfigs = timeConfigMapper.selectList(queryWrapper);
        
        List<TimeConfig> matchedConfigs = new ArrayList<>();
        
        for (TimeConfig config : allConfigs) {
            Integer type = config.getType();
            
            if (type == 3) {
                continue;
            }
            
            boolean dateMatch = true;
            if (type == 2) {
                if (config.getBeginDate() == null || config.getEndDate() == null) {
                    dateMatch = false;
                } else {
                    dateMatch = !date.isBefore(config.getBeginDate()) && !date.isAfter(config.getEndDate());
                }
            }
            
            if (dateMatch && hasTimeOverlap(startTime, endTime, config.getStartTime(), config.getEndTime())) {
                matchedConfigs.add(config);
            }
        }
        
        return matchedConfigs;
    }
    
    @Override
    public Result enterCampus(Integer id) {
        try {
            if (id == null) {
                return Result.error("预约ID不能为空");
            }
            
            Reservation reservation = reservationMapper.selectById(id);
            if (reservation == null) {
                return Result.error("预约记录不存在");
            }
            
            if (reservation.getFinalStatus() != 1) {
                return Result.error("预约未通过审核，无法入校");
            }
            
            if (reservation.getPassTime() != null) {
                return Result.error("该预约已入校，无需重复操作");
            }
            
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDate currentDate = now.toLocalDate();
            java.time.LocalTime currentTime = now.toLocalTime();
            
            if (!currentDate.equals(reservation.getDate())) {
                return Result.error("当前无通行权限，请先预约");
            }
            
            if (currentTime.isBefore(reservation.getStartTime()) || 
                currentTime.isAfter(reservation.getEndTime())) {
                return Result.error("当前无通行权限，请先预约");
            }
            
            List<TimeConfig> timeConfigs = findAllTimeConfigs(reservation);
            
            if (timeConfigs.isEmpty()) {
                return Result.error("当前时段未配置，无法入校");
            }
            
            for (TimeConfig timeConfig : timeConfigs) {
                Integer maxDaily = timeConfig.getMaxDaily();
                Integer actualCapacity = timeConfig.getActualCapacity() != null ? timeConfig.getActualCapacity() : 0;
                
                if (maxDaily != null && maxDaily > 0 && actualCapacity >= maxDaily) {
                    return Result.error("当前校园车容量达上限，请稍后进入");
                }
            }
            
            for (TimeConfig timeConfig : timeConfigs) {
                Integer actualCapacity = timeConfig.getActualCapacity() != null ? timeConfig.getActualCapacity() : 0;
                actualCapacity++;
                
                UpdateWrapper<TimeConfig> updateTimeConfigWrapper = new UpdateWrapper<>();
                updateTimeConfigWrapper.eq("id", timeConfig.getId());
                updateTimeConfigWrapper.set("actual_capacity", actualCapacity);
                timeConfigMapper.update(null, updateTimeConfigWrapper);
            }
            
            UpdateWrapper<Reservation> updateReservationWrapper = new UpdateWrapper<>();
            updateReservationWrapper.eq("id", id);
            updateReservationWrapper.set("pass_time", now);
            reservationMapper.update(null, updateReservationWrapper);
            
            return Result.success("成功入校");
        } catch (Exception e) {
            return Result.error("入校失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result leaveCampus(Integer id) {
        try {
            if (id == null) {
                return Result.error("预约ID不能为空");
            }
            
            Reservation reservation = reservationMapper.selectById(id);
            if (reservation == null) {
                return Result.error("预约记录不存在");
            }
            
            if (reservation.getPassTime() == null) {
                return Result.error("该预约尚未入校");
            }
            
            if (reservation.getLeftTime() != null) {
                return Result.error("该预约已出校");
            }
            
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDate currentDate = now.toLocalDate();
            java.time.LocalTime currentTime = now.toLocalTime();
            
            if (!currentDate.equals(reservation.getDate())) {
                return Result.error("你在校园停留时间超出预约时间，请到门卫处登记出校");
            }
            
            if (currentTime.isBefore(reservation.getStartTime()) || 
                currentTime.isAfter(reservation.getEndTime())) {
                return Result.error("你在校园停留时间超出预约时间，请到门卫处登记出校");
            }
            
            List<TimeConfig> timeConfigs = findAllTimeConfigs(reservation);
            
            if (timeConfigs.isEmpty()) {
                return Result.error("时段配置异常，请联系管理员");
            }
            
            for (TimeConfig timeConfig : timeConfigs) {
                Integer actualCapacity = timeConfig.getActualCapacity() != null ? timeConfig.getActualCapacity() : 0;
                if (actualCapacity > 0) {
                    actualCapacity--;
                    
                    UpdateWrapper<TimeConfig> updateTimeConfigWrapper = new UpdateWrapper<>();
                    updateTimeConfigWrapper.eq("id", timeConfig.getId());
                    updateTimeConfigWrapper.set("actual_capacity", actualCapacity);
                    timeConfigMapper.update(null, updateTimeConfigWrapper);
                }
            }
            
            UpdateWrapper<Reservation> updateReservationWrapper = new UpdateWrapper<>();
            updateReservationWrapper.eq("id", id);
            updateReservationWrapper.set("left_time", now);
            reservationMapper.update(null, updateReservationWrapper);
            
            java.time.Duration duration = java.time.Duration.between(reservation.getPassTime(), now);
            long minutes = duration.toMinutes();
            
            String durationText = formatDuration(minutes);
            
            Float money = calculateParkingFee(minutes);
            
            java.util.Map<String, Object> resultData = new java.util.HashMap<>();
            resultData.put("duration", durationText);
            resultData.put("money", money);
            
            return Result.success(resultData);
        } catch (Exception e) {
            return Result.error("出校失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result payParkingFee(Integer id, Float money) {
        try {
            if (id == null) {
                return Result.error("预约ID不能为空");
            }
            
            if (money == null || money < 0) {
                return Result.error("金额不正确");
            }
            
            Reservation reservation = reservationMapper.selectById(id);
            if (reservation == null) {
                return Result.error("预约记录不存在");
            }
            
            if (reservation.getLeftTime() == null) {
                return Result.error("该预约尚未出校");
            }
            
            UpdateWrapper<Reservation> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", id);
            updateWrapper.set("money", money);
            reservationMapper.update(null, updateWrapper);
            
            return Result.success("付款成功，出校成功");
        } catch (Exception e) {
            return Result.error("付款失败：" + e.getMessage());
        }
    }
    
    private String formatDuration(long minutes) {
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        
        if (hours > 0 && remainingMinutes > 0) {
            return hours + "小时" + remainingMinutes + "分钟";
        } else if (hours > 0) {
            return hours + "小时";
        } else {
            return remainingMinutes + "分钟";
        }
    }
    
    private Float calculateParkingFee(long minutes) {
        if (minutes <= 30) {
            return 0f;
        }
        
        long extraMinutes = minutes - 30;
        long hours = extraMinutes / 60;
        if (extraMinutes % 60 > 0) {
            hours++;
        }
        
        return hours * 3f;
    }
}
