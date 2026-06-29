package com.example.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("visitorinf")
public class VisitorInf {
    @TableId("visitor_id")
    @JsonProperty("visitorId")
    private String visitorId;
    
    private String password;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("status")
    private Integer status;
    
    @JsonProperty("reason")
    private String reason;

    @TableField("create_time")
    @JsonProperty("createTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @TableField("id_type")
    @JsonProperty("idType")
    private String idType;

    @TableField("id_number")
    @JsonProperty("idNumber")
    private String idNumber;
    
    @JsonProperty("department")
    private String department;
}
