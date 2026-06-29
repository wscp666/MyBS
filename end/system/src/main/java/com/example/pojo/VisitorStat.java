package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//访客统计
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VisitorStat {
    private String type;
    private Long count;
    private String percentage;
}
