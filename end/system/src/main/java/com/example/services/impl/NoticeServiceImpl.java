package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.NoticeMapper;
import com.example.pojo.Notice;
import com.example.services.NoticeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public Result getNoticesByPage(Integer current, Integer size) {
        System.out.println("=== 分页查询参数 ===");
        System.out.println("current: " + current);
        System.out.println("size: " + size);
        
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }

        Page<Notice> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Notice::getGrade)
                   .orderByDesc(Notice::getCreateTime);
        
        Page<Notice> resultPage = getBaseMapper().selectPage(page, queryWrapper);
        
        System.out.println("=== 查询结果 ===");
        System.out.println("总记录数: " + resultPage.getTotal());
        System.out.println("当前页码: " + resultPage.getCurrent());
        System.out.println("每页大小: " + resultPage.getSize());
        System.out.println("实际记录数: " + resultPage.getRecords().size());

        return Result.success(resultPage);
    }

    @Override
    public Result addNotice(Notice notice) {
        if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
            return Result.error("内容不能为空");
        }
        if (notice.getPublisherId() == null || notice.getPublisherId().trim().isEmpty()) {
            return Result.error("发布者ID不能为空");
        }

        notice.setCreateTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());
        
        if (notice.getStatus() == null) {
            notice.setStatus(1);
        }

        boolean success = this.save(notice);
        if (success) {
            return Result.success("新增成功");
        } else {
            return Result.error("新增失败");
        }
    }

    @Override
    public Result updateNotice(Notice notice) {
        if (notice.getId() == null) {
            return Result.error("公告ID不能为空");
        }

        Notice existNotice = this.getById(notice.getId());
        if (existNotice == null) {
            return Result.error("公告不存在");
        }

        if (notice.getTitle() != null && !notice.getTitle().trim().isEmpty()) {
            existNotice.setTitle(notice.getTitle());
        }
        if (notice.getContent() != null && !notice.getContent().trim().isEmpty()) {
            existNotice.setContent(notice.getContent());
        }
        if (notice.getStatus() != null) {
            existNotice.setStatus(notice.getStatus());
        }
        
        existNotice.setUpdateTime(LocalDateTime.now());

        boolean success = this.updateById(existNotice);
        if (success) {
            return Result.success("修改成功");
        } else {
            return Result.error("修改失败");
        }
    }

    @Override
    public Result deleteNotice(Integer id) {
        if (id == null) {
            return Result.error("公告ID不能为空");
        }

        Notice existNotice = this.getById(id);
        if (existNotice == null) {
            return Result.error("公告不存在");
        }

        boolean success = this.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
    
    @Override
    public Result searchNotice() {
        try {
            LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Notice::getStatus, 1);
            queryWrapper.orderByAsc(Notice::getGrade)
                       .orderByDesc(Notice::getCreateTime);
            
            List<Notice> noticeList = getBaseMapper().selectList(queryWrapper);
            
            return Result.success(noticeList);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result getNoticeById(Integer id) {
        try {
            if (id == null) {
                return Result.error("公告ID不能为空");
            }
            
            Notice notice = getBaseMapper().selectById(id);
            
            if (notice == null) {
                return Result.error("公告不存在");
            }
            
            if (notice.getStatus() != 1) {
                return Result.error("公告已下架");
            }
            
            return Result.success(notice);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
