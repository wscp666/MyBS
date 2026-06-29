package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.VisitorInfMapper;
import com.example.pojo.VisitorInf;
import com.example.services.VisitorInfService;
import org.springframework.stereotype.Service;

@Service
public class VisitorInfServiceImpl extends ServiceImpl<VisitorInfMapper, VisitorInf> implements VisitorInfService {

    @Override
    public IPage<VisitorInf> getVisitorList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<VisitorInf> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VisitorInf> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(VisitorInf::getStatus);

        IPage<VisitorInf> visitorPage = this.page(page, queryWrapper);

        return visitorPage;
    }

    @Override
    public Result selectByVisitorId(String visitorId) {
        try {
            if (visitorId == null || visitorId.trim().isEmpty()) {
                return Result.error("访客账号不能为空");
            }

            LambdaQueryWrapper<VisitorInf> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(VisitorInf::getVisitorId, visitorId.trim());
            VisitorInf visitorInf = getBaseMapper().selectOne(queryWrapper);

            return Result.success(visitorInf);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @Override
    public Result updateVisitor(VisitorInf visitorInf) {
        try {
            if (visitorInf.getVisitorId() == null || visitorInf.getVisitorId().trim().isEmpty()) {
                return Result.error("访客账号不能为空");
            }

            if (visitorInf.getStatus() == null) {
                return Result.error("状态不能为空");
            }

            if (visitorInf.getStatus() == 0 && (visitorInf.getReason() == null || visitorInf.getReason().trim().isEmpty())) {
                return Result.error("状态为异常时，必须填写异常原因");
            }

            VisitorInf existVisitor = getBaseMapper().selectById(visitorInf.getVisitorId());
            if (existVisitor == null) {
                return Result.error("访客不存在");
            }

            UpdateWrapper<VisitorInf> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("visitor_id", visitorInf.getVisitorId());
            updateWrapper.set("status", visitorInf.getStatus());

            if (visitorInf.getStatus() == 1) {
                updateWrapper.set("reason", null);
            } else if (visitorInf.getStatus() == 0) {
                updateWrapper.set("reason", visitorInf.getReason() != null ? visitorInf.getReason().trim() : null);
            }

            boolean success = this.update(updateWrapper);

            if (success) {
                return Result.success("修改成功");
            } else {
                return Result.error("修改失败");
            }
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    @Override
    public Result resetPassword(VisitorInf visitorInf) {
        try {
            if (visitorInf.getVisitorId() == null || visitorInf.getVisitorId().trim().isEmpty()) {
                return Result.error("访客账号不能为空");
            }

            VisitorInf existVisitor = getBaseMapper().selectById(visitorInf.getVisitorId());
            if (existVisitor == null) {
                return Result.error("访客不存在");
            }

            UpdateWrapper<VisitorInf> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("visitor_id", visitorInf.getVisitorId());
            updateWrapper.set("password", "cqut6666");

            boolean success = this.update(updateWrapper);

            if (success) {
                return Result.success("密码重置成功");
            } else {
                return Result.error("密码重置失败");
            }
        } catch (Exception e) {
            return Result.error("密码重置失败：" + e.getMessage());
        }
    }
}
