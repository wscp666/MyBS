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
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("reservation")
public class Reservation {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    
    @TableField("visitor_id")
    @JsonProperty("visitorId")
    private String visitorId;
    
    @TableField("visitor_name")
    @JsonProperty("visitorName")
    private String visitorName;
    
    @TableField("car_type")
    @JsonProperty("carType")
    private String carType;
    
    @TableField("plate_number")
    @JsonProperty("plateNumber")
    private String plateNumber;
    
    @TableField("id_type")
    @JsonProperty("idType")
    private String idType;
    
    @TableField("id_number")
    @JsonProperty("idNumber")
    private String idNumber;
    
    @TableField("department")
    @JsonProperty("department")
    private String department;
    
    @TableField("date")
    @JsonProperty("date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate date;
    
    @TableField("start_time")
    @JsonProperty("startTime")
    @JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
    private LocalTime startTime;
    
    @TableField("end_time")
    @JsonProperty("endTime")
    @JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
    private LocalTime endTime;
    
    @TableField("campus")
    @JsonProperty("campus")
    private String campus;
    
    @TableField("s_id")
    @JsonProperty("sId")
    private String sId;
    
    @TableField("name")
    @JsonProperty("name")
    private String name;
    
    @TableField("college")
    @JsonProperty("college")
    private String college;
    
    @TableField("major")
    @JsonProperty("major")
    private String major;
    
    @TableField("relative")
    @JsonProperty("relative")
    private String relative;
    
    @TableField("reason")
    @JsonProperty("reason")
    private String reason;
    
    @TableField("user_id3")
    @JsonProperty("userId3")
    private String userId3;
    
    @TableField("user_id2")
    @JsonProperty("userId2")
    private String userId2;
    
    @TableField("audit_time3")
    @JsonProperty("auditTime3")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime auditTime3;
    
    @TableField("audit_time2")
    @JsonProperty("auditTime2")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime auditTime2;
    
    @TableField("status")
    @JsonProperty("status")
    private Integer status;//0:预约中 1:三级审核通过 2:已驳回(三级审核状态)
    
    @TableField("final_status")
    @JsonProperty("finalStatus")
    private Integer finalStatus;//0:预约中 1:已通过 2:已驳回(二级审核状态)
    
    @TableField("feedback")
    @JsonProperty("feedback")
    private String feedback;
    
    @TableField("pass_time")
    @JsonProperty("passTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime passTime;
    
    @TableField("left_time")
    @JsonProperty("leftTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime leftTime;
    
    @TableField("money")
    @JsonProperty("money")
    private Float money;
    
    @TableField("create_time")
    @JsonProperty("createTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
