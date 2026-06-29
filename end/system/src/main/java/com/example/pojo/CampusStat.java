package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//校区统计
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CampusStat {
    private String campus;
    private Long count;
    private String percentage;
}
