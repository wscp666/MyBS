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
@TableName("college")
public class College {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    
    @TableField("name")
    @JsonProperty("name")
    private String name;
    
    @TableField("grade")
    @JsonProperty("grade")
    private Integer grade;
}
