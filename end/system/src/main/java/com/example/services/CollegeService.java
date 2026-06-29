package com.example.services;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.College;

public interface CollegeService extends IService<College> {
    IPage<College> getCollegeList(Integer pageNum, Integer pageSize);
    
    Result addCollege(College college);
    
    Result deleteCollege(Integer id);
}
