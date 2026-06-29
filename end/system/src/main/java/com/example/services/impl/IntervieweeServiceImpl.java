package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.IntervieweeMapper;
import com.example.pojo.Interviewee;
import com.example.services.IntervieweeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntervieweeServiceImpl extends ServiceImpl<IntervieweeMapper, Interviewee> implements IntervieweeService {

    @Override
    public Result getIntervieweeList(Integer pageNum, Integer pageSize, String college, String major) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<Interviewee> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Interviewee> queryWrapper = new LambdaQueryWrapper<>();
        
        if (college != null && !college.trim().isEmpty()) {
            queryWrapper.eq(Interviewee::getCollege, college.trim());
        }
        
        if (major != null && !major.trim().isEmpty()) {
            queryWrapper.eq(Interviewee::getMajor, major.trim());
        }
        
        queryWrapper.orderByDesc(Interviewee::getStatus);

        IPage<Interviewee> intervieweePage = this.page(page, queryWrapper);

        return Result.success(intervieweePage);
    }

    @Override
    public Result selectBySIdOrPhone(String sId, String phone, String college, String major) {
        LambdaQueryWrapper<Interviewee> queryWrapper = new LambdaQueryWrapper<>();

        boolean hasSId = sId != null && !sId.trim().isEmpty();
        boolean hasPhone = phone != null && !phone.trim().isEmpty();

        if (!hasSId && !hasPhone) {
            return Result.error("请至少输入一个查询条件");
        }

        if (hasSId && hasPhone) {
            queryWrapper.and(wrapper -> wrapper
                .eq(Interviewee::getSId, sId)
                .or()
                .eq(Interviewee::getPhone, phone)
            );
        } else if (hasSId) {
            queryWrapper.eq(Interviewee::getSId, sId);
        } else {
            queryWrapper.eq(Interviewee::getPhone, phone);
        }
        
        if (college != null && !college.trim().isEmpty()) {
            queryWrapper.eq(Interviewee::getCollege, college.trim());
        }
        
        if (major != null && !major.trim().isEmpty()) {
            queryWrapper.eq(Interviewee::getMajor, major.trim());
        }

        List<Interviewee> list = this.list(queryWrapper);

        if (list != null && !list.isEmpty()) {
            return Result.success(list);
        } else {
            return Result.error("未找到匹配的被访人信息");
        }
    }

    @Override
    public Result updateInterviewee(Interviewee interviewee) {
        if (interviewee.getSId() == null || interviewee.getSId().trim().isEmpty()) {
            return Result.error("工号/学号不能为空");
        }
        
        if (interviewee.getStatus() == null) {
            return Result.error("状态不能为空");
        }
        
        if (interviewee.getStatus() == 0 && (interviewee.getReason() == null || interviewee.getReason().trim().isEmpty())) {
            return Result.error("状态为异常时，必须填写异常原因");
        }

        Interviewee existInterviewee = this.getById(interviewee.getSId());
        if (existInterviewee == null) {
            return Result.error("被访人不存在");
        }

        UpdateWrapper<Interviewee> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("s_id", interviewee.getSId());
        updateWrapper.set("status", interviewee.getStatus());
        
        if (interviewee.getStatus() == 1) {
            updateWrapper.set("reason", null);
        } else if (interviewee.getStatus() == 0) {
            updateWrapper.set("reason", interviewee.getReason() != null ? interviewee.getReason().trim() : null);
        }

        boolean success = this.update(updateWrapper);

        if (success) {
            return Result.success("修改成功");
        } else {
            return Result.error("修改失败");
        }
    }
}
