package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//车辆统计
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarStat {
    private String type;
    private Long count;
    private String percentage;
}
