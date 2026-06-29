package com.example.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.Admin;

public interface AdminService extends IService<Admin> {
    Result login(String userId, String password);
    Result selectOneById(String userId);
    Result updateAdminPerson(Admin admin);
    
    Result getAdminList(Integer pageNum, Integer pageSize);
    
    Result updateAdmin(Admin admin);
    
    Result deleteAdmin(String userId);
    
    Result addAdmin(Admin admin);
    
    Result resetPassword(String userId);
    
    Result getThirdLevelAdminList(Integer pageNum, Integer pageSize, String college);
    
    Result selectThirdLevelAdminById(String userId, String college);
    
    Result updateVirtualGrade(String userId, Integer virtualGrade);
    
    Result getColleges();
}
