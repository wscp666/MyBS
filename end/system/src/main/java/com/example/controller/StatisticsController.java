package com.example.controller;

import com.example.common.Result;
import com.example.pojo.StatisticsResult;
import com.example.services.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@CrossOrigin
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    //数据查询（按日期、校区查询一样）
    @GetMapping("/overview")
    public Result getStatisticsOverview(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String campus) {

        StatisticsResult result = statisticsService.getStatisticsOverview(startDate, endDate, campus);
        return Result.success(result);
    }

    //d导出报表
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String campus) {

        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDate.now().minusDays(7).toString();
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDate.now().toString();
        }

        try {
            byte[] excelData = statisticsService.exportStatistics(startDate, endDate, campus);

            String fileName = URLEncoder.encode("统计数据_" + startDate + "_" + endDate + ".xlsx", StandardCharsets.UTF_8);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
