package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//审核统计
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditStat {
    private String type;
    private Long passed;
    private Long rejected;
    private Long total;
}
