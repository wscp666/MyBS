package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.CollegeMapper;
import com.example.pojo.College;
import com.example.services.CollegeService;
import org.springframework.stereotype.Service;

@Service
public class CollegeServiceImpl extends ServiceImpl<CollegeMapper, College> implements CollegeService {

    @Override
    public IPage<College> getCollegeList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<College> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<College> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(College::getGrade);

        IPage<College> collegePage = this.page(page, queryWrapper);

        return collegePage;
    }
// ... existing code ...


    @Override
    public Result addCollege(College college) {
        try {
            if (college.getName() == null || college.getName().trim().isEmpty()) {
                return Result.error("部门名称不能为空");
            }
            
            if (college.getGrade() == null) {
                return Result.error("级别不能为空");
            }
            
            if (college.getGrade() != 0 && college.getGrade() != 1 && college.getGrade() != 2) {
                return Result.error("级别只能是0（校区）、1（学院）或2（专业）");
            }
            
            boolean success = this.save(college);
            
            if (success) {
                return Result.success("新增成功");
            } else {
                return Result.error("新增失败");
            }
        } catch (Exception e) {
            return Result.error("新增失败：" + e.getMessage());
        }
    }

    @Override
    public Result deleteCollege(Integer id) {
        try {
            if (id == null) {
                return Result.error("ID不能为空");
            }
            
            College existCollege = this.getById(id);
            if (existCollege == null) {
                return Result.error("部门不存在");
            }
            
            boolean success = this.removeById(id);
            
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
