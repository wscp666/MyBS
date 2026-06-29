package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//学院排行
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CollegeRank {
    private String college;
    private Long visitCount;
}
