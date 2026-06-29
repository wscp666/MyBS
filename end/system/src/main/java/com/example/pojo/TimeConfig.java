package com.example.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("timeconfig")
public class TimeConfig {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    
    @TableField("campus")
    @JsonProperty("campus")
    private String campus;
    
    @TableField("type")
    @JsonProperty("type")
    private Integer type;
    
    @TableField("start_time")
    @JsonProperty("startTime")
    @JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
    private LocalTime startTime;
    
    @TableField("end_time")
    @JsonProperty("endTime")
    @JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
    private LocalTime endTime;
    
    @TableField("max_daily")
    @JsonProperty("maxDaily")
    private Integer maxDaily;
    
    @TableField("actual_capacity")
    @JsonProperty("actualCapacity")
    private Integer actualCapacity;
    
    @TableField("status")
    @JsonProperty("status")
    private Integer status;
    
    @TableField("begin_date")
    @JsonProperty("beginDate")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate beginDate;
    
    @TableField("end_date")
    @JsonProperty("endDate")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate endDate;
    
    @TableField("admin_id")
    @JsonProperty("adminId")
    private String adminId;
}
