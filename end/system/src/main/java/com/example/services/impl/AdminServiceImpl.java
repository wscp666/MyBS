package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.AdminMapper;
import com.example.mapper.CollegeMapper;
import com.example.pojo.Admin;
import com.example.pojo.College;
import com.example.services.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {
    
    @Autowired
    private CollegeMapper collegeMapper;
    
    @Override
    public Result login(String userId, String password) {
        Admin admin = getBaseMapper().login(userId, password);

        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error("用户名或密码错误");
        }
    }


    @Override
    public Result selectOneById(String userId) {
        Admin admin = getBaseMapper().selectOneById(userId);

        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error("用户不存在");
        }
    }

    @Override
    public Result updateAdminPerson(Admin admin) {
        if (admin.getUserId() == null || admin.getUserId().isEmpty()) {
            return Result.error("用户ID不能为空");
        }

        Admin existAdmin = getBaseMapper().selectOneById(admin.getUserId());

        if (existAdmin == null) {
            return Result.error("用户不存在");
        }
        if (admin.getPassword() != null && !admin.getPassword().isEmpty()) {
            existAdmin.setPassword(admin.getPassword());
        }
        if (admin.getPhone() != null && !admin.getPhone().isEmpty()) {
            existAdmin.setPhone(admin.getPhone());
        }

        boolean success = this.updateById(existAdmin);

        if (success) {
            return Result.success("信息修改成功");
        } else {
            return Result.error("信息修改失败");
        }
    }

    @Override
    public Result getAdminList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<Admin> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Admin::getGrade).orderByDesc(Admin::getStatus);

        IPage<Admin> adminPage = this.page(page, queryWrapper);

        return Result.success(adminPage);
    }

    @Override
    public Result updateAdmin(Admin admin) {
        if (admin.getUserId() == null || admin.getUserId().trim().isEmpty()) {
            return Result.error("账号不能为空");
        }

        Admin existAdmin = this.getById(admin.getUserId());
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }

        if (admin.getName() != null && !admin.getName().trim().isEmpty()) {
            existAdmin.setName(admin.getName());
        }
        if (admin.getPassword() != null && !admin.getPassword().trim().isEmpty()) {
            existAdmin.setPassword(admin.getPassword());
        }
        if (admin.getCollege() != null && !admin.getCollege().trim().isEmpty()) {
            existAdmin.setCollege(admin.getCollege());
        }
        if (admin.getCampus() != null && !admin.getCampus().trim().isEmpty()) {
            existAdmin.setCampus(admin.getCampus());
        }
        if (admin.getPhone() != null && !admin.getPhone().trim().isEmpty()) {
            existAdmin.setPhone(admin.getPhone());
        }
        if (admin.getVirtualGrade() != null) {
            existAdmin.setVirtualGrade(admin.getVirtualGrade());
        }
        if (admin.getGrade() != null) {
            existAdmin.setGrade(admin.getGrade());
        }
        if (admin.getStatus() != null) {
            existAdmin.setStatus(admin.getStatus());
        }
        if (admin.getMajor() != null && !admin.getMajor().trim().isEmpty()) {
            existAdmin.setMajor(admin.getMajor());
        }

        boolean success = this.updateById(existAdmin);

        if (success) {
            return Result.success("修改成功");
        } else {
            return Result.error("修改失败");
        }
    }

    @Override
    public Result deleteAdmin(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Result.error("账号不能为空");
        }

        Admin existAdmin = this.getById(userId);
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }

        boolean success = this.removeById(userId);

        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @Override
    public Result addAdmin(Admin admin) {
        if (admin.getUserId() == null || admin.getUserId().trim().isEmpty()) {
            return Result.error("账号不能为空");
        }

        Admin existAdmin = this.getById(admin.getUserId());
        if (existAdmin != null) {
            return Result.error("账号已存在");
        }

        boolean success = this.save(admin);

        if (success) {
            return Result.success("新增成功");
        } else {
            return Result.error("新增失败");
        }
    }

    @Override
    public Result resetPassword(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Result.error("账号不能为空");
        }

        Admin existAdmin = this.getById(userId);
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }

        existAdmin.setPassword("cqut6666");
        boolean success = this.updateById(existAdmin);

        if (success) {
            return Result.success("密码重置成功");
        } else {
            return Result.error("密码重置失败");
        }
    }

    @Override
    public Result getThirdLevelAdminList(Integer pageNum, Integer pageSize, String college) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (college == null || college.trim().isEmpty()) {
            return Result.error("学院不能为空");
        }

        Page<Admin> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getGrade, 3)
                    .eq(Admin::getCollege, college)
                    .orderByAsc(Admin::getGrade)
                    .orderByDesc(Admin::getStatus);

        IPage<Admin> adminPage = this.page(page, queryWrapper);

        return Result.success(adminPage);
    }

    @Override
    public Result selectThirdLevelAdminById(String userId, String college) {
        if (userId == null || userId.trim().isEmpty()) {
            return Result.error("账号不能为空");
        }
        if (college == null || college.trim().isEmpty()) {
            return Result.error("学院不能为空");
        }

        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUserId, userId)
                    .eq(Admin::getGrade, 3)
                    .eq(Admin::getCollege, college);

        Admin admin = this.getOne(queryWrapper);

        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error("未找到符合条件的管理员");
        }
    }

    @Override
    public Result updateVirtualGrade(String userId, Integer virtualGrade) {
        if (userId == null || userId.trim().isEmpty()) {
            return Result.error("账号不能为空");
        }
        if (virtualGrade == null) {
            return Result.error("授予权限不能为空");
        }

        Admin existAdmin = this.getById(userId);
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }

        existAdmin.setVirtualGrade(virtualGrade);
        boolean success = this.updateById(existAdmin);

        if (success) {
            return Result.success("修改成功");
        } else {
            return Result.error("修改失败");
        }
    }

    @Override
    public Result getColleges() {
        try {
            LambdaQueryWrapper<College> queryWrapper = new LambdaQueryWrapper<>();
            List<College> colleges = collegeMapper.selectList(queryWrapper);
            
            return Result.success(colleges);
        } catch (Exception e) {
            return Result.error("查询学院列表失败：" + e.getMessage());
        }
    }
}
