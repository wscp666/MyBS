package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatisticsResult {

    private Object statusStats;
    private Object campusStats;
    private Object auditStats;
    private Object carStats;
    private Object visitorStats;
    private Object collegeRank;
}
