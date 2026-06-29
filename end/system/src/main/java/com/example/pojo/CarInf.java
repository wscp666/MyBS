package com.example.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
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
@TableName("carinf")
public class CarInf {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    
    @TableField("visitor_id")
    @JsonProperty("visitorId")
    private String visitorId;
    
    @TableField("plate_number")
    @JsonProperty("plateNumber")
    private String plateNumber;
    
    @TableField("car_type")
    @JsonProperty("carType")
    private String carType;
    
    private Integer status;
    
    private String reason;
}
