package com.example.services;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.VisitorInf;

public interface VisitorInfService extends IService<VisitorInf> {
    IPage<VisitorInf> getVisitorList(Integer pageNum, Integer pageSize);

    Result selectByVisitorId(String visitorId);

    Result updateVisitor(VisitorInf visitorInf);

    Result resetPassword(VisitorInf visitorInf);
}
