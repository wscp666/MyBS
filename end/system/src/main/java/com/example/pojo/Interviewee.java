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
@TableName("interviewee")
public class Interviewee {

    @TableId("s_id")
    @TableField("s_id")
    @JsonProperty("sId")
    private String sId;
    
    private String name;
    
    private String phone;
    
    private String college;
    
    private String major;
    
    private String campus;
    
    private Integer status;
    
    private String reason;
}
