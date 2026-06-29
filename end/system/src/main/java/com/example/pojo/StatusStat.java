package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//状态统计
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusStat {
    private String status;
    private Long count;
    private String percentage;
}
