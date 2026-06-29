package com.example.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.Interviewee;

public interface IntervieweeService extends IService<Interviewee> {
    Result getIntervieweeList(Integer pageNum, Integer pageSize, String college, String major);
    
    Result selectBySIdOrPhone(String sId, String phone, String college, String major);
    
    Result updateInterviewee(Interviewee interviewee);
}
