package com.example.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("admin")
public class Admin {
    @TableId("user_id")
    @JsonProperty("userId")
    private String userId;
    
    private String name;
    private String password;
    private String college;
    private String campus;
    private String phone;
    private Integer status;
    
    @TableField("virtual_grade")
    @JsonProperty("virtualGrade")
    private Integer virtualGrade;
    
    private Integer grade;
    
    private String major;
}

