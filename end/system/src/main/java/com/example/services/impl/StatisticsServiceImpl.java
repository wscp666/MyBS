package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.pojo.*;
import com.example.mapper.ReservationMapper;
import com.example.mapper.VisitorInfMapper;
import com.example.mapper.CarInfMapper;
import com.example.services.StatisticsService;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private VisitorInfMapper visitorInfMapper;

    @Autowired
    private CarInfMapper carInfMapper;

    @Override
    public StatisticsResult getStatisticsOverview(String startDate, String endDate, String campus) {
        StatisticsResult result = new StatisticsResult();
        
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDate.now().minusDays(7).toString();
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDate.now().toString();
        }
        
        LocalDateTime startDateTime = LocalDate.parse(startDate).atStartOfDay();
        LocalDateTime endDateTime = LocalDate.parse(endDate).atTime(23, 59, 59);
        
        List<Reservation> reservations = reservationMapper.selectList(
            new QueryWrapper<Reservation>()
                .ge("create_time", startDateTime)
                .le("create_time", endDateTime)
                .eq(campus != null && !campus.isEmpty(), "campus", campus)
        );
        
        long total = reservations.size();
        
        result.setStatusStats(calculateStatusStats(reservations, total));
        result.setCampusStats(calculateCampusStats(reservations, total));
        result.setAuditStats(calculateAuditStats(reservations));
        result.setCarStats(calculateCarStats());
        result.setVisitorStats(calculateVisitorStats());
        result.setCollegeRank(calculateCollegeRank(reservations));
        
        return result;
    }

    private List<StatusStat> calculateStatusStats(List<Reservation> reservations, long total) {
        List<StatusStat> stats = new ArrayList<>();
        
        // 1. 已通过：final_status 为 1
        long passed = reservations.stream()
            .filter(r -> r.getFinalStatus() != null && r.getFinalStatus() == 1)
            .count();
            
        // 2. 已取消：final_status 为 2
        long cancelled = reservations.stream()
            .filter(r -> r.getFinalStatus() != null && r.getFinalStatus() == 2)
            .count();
            
        // 3. 已驳回：final_status 为 3 或 status 为 2
        long rejected = reservations.stream()
            .filter(r -> (r.getFinalStatus() != null && r.getFinalStatus() == 3) || 
                         (r.getStatus() != null && r.getStatus() == 2))
            .count();
            
        // 4. 待审核：(final_status 为 0 或 status 为 0) 或 (final_status 为 0 或 status 为 1)
        // 注意：这需要排除掉已经被归类为通过、取消、驳回的记录
        long pending = reservations.stream()
            .filter(r -> {
                if (r.getFinalStatus() != null && r.getFinalStatus() == 1) return false;
                if (r.getFinalStatus() != null && r.getFinalStatus() == 2) return false;
                if ((r.getFinalStatus() != null && r.getFinalStatus() == 3) || (r.getStatus() != null && r.getStatus() == 2)) return false;
                
                boolean isFinal0 = r.getFinalStatus() != null && r.getFinalStatus() == 0;
                boolean isStatus0 = r.getStatus() != null && r.getStatus() == 0;
                boolean isStatus1 = r.getStatus() != null && r.getStatus() == 1;
                
                return (isFinal0 || isStatus0) || (isFinal0 || isStatus1);
            })
            .count();
        
        if (total > 0) {
            stats.add(new StatusStat("待审核", pending, String.format("%.1f%%", pending * 100.0 / total)));
            stats.add(new StatusStat("已通过", passed, String.format("%.1f%%", passed * 100.0 / total)));
            stats.add(new StatusStat("已取消", cancelled, String.format("%.1f%%", cancelled * 100.0 / total)));
            stats.add(new StatusStat("已驳回", rejected, String.format("%.1f%%", rejected * 100.0 / total)));
        }
        
        return stats;
    }

    private List<CampusStat> calculateCampusStats(List<Reservation> reservations, long total) {
        List<CampusStat> stats = new ArrayList<>();
        
        Map<String, Long> campusCount = reservations.stream()
            .filter(r -> r.getCampus() != null && !r.getCampus().isEmpty())
            .collect(Collectors.groupingBy(Reservation::getCampus, Collectors.counting()));
        
        for (Map.Entry<String, Long> entry : campusCount.entrySet()) {
            long count = entry.getValue();
            String percentage = total > 0 ? String.format("%.1f%%", count * 100.0 / total) : "0.0%";
            stats.add(new CampusStat(entry.getKey(), count, percentage));
        }
        
        return stats;
    }

    private List<AuditStat> calculateAuditStats(List<Reservation> reservations) {
        List<AuditStat> stats = new ArrayList<>();
        
        // 三级审核统计（基于 status 字段）
        long level3Passed = reservations.stream().filter(r -> r.getStatus() != null && r.getStatus() == 1).count();
        long level3Rejected = reservations.stream().filter(r -> r.getStatus() != null && r.getStatus() == 2).count();
        long level3Total = level3Passed + level3Rejected;
        
        // 二级审核统计（基于 final_status 字段）
        // 已通过：final_status == 1
        long level2Passed = reservations.stream().filter(r -> r.getFinalStatus() != null && r.getFinalStatus() == 1).count();
        // 已驳回：final_status == 3 （根据您提供的规则）
        long level2Rejected = reservations.stream().filter(r -> r.getFinalStatus() != null && r.getFinalStatus() == 3).count();
        long level2Total = level2Passed + level2Rejected;
        
        stats.add(new AuditStat("三级审核", level3Passed, level3Rejected, level3Total));
        stats.add(new AuditStat("二级审核", level2Passed, level2Rejected, level2Total));
        
        return stats;
    }

    private List<CarStat> calculateCarStats() {
        List<CarStat> stats = new ArrayList<>();
        
        List<CarInf> allCars = carInfMapper.selectList(null);
        long total = allCars.size();
        
        if (total == 0) {
            return stats;
        }
        
        long normal = allCars.stream().filter(c -> c.getStatus() == 1 || c.getStatus() == null).count();
        long blacklisted = allCars.stream().filter(c -> c.getStatus() == 0).count();
        
        stats.add(new CarStat("正常车辆", normal, String.format("%.1f%%", normal * 100.0 / total)));
        stats.add(new CarStat("违规拉黑", blacklisted, String.format("%.1f%%", blacklisted * 100.0 / total)));
        
        return stats;
    }

    private List<VisitorStat> calculateVisitorStats() {
        List<VisitorStat> stats = new ArrayList<>();
        
        List<VisitorInf> allVisitors = visitorInfMapper.selectList(null);
        long total = allVisitors.size();
        
        if (total == 0) {
            return stats;
        }
        
        long normal = allVisitors.stream().filter(v -> v.getStatus() == 1 || v.getStatus() == null).count();
        long abnormal = allVisitors.stream().filter(v -> v.getStatus() == 0).count();
        
        stats.add(new VisitorStat("正常账号", normal, String.format("%.1f%%", normal * 100.0 / total)));
        stats.add(new VisitorStat("异常账号", abnormal, String.format("%.1f%%", abnormal * 100.0 / total)));
        
        return stats;
    }

    private List<CollegeRank> calculateCollegeRank(List<Reservation> reservations) {
        List<CollegeRank> ranks = new ArrayList<>();
        
        Map<String, Long> collegeCount = reservations.stream()
            .filter(r -> r.getCollege() != null && !r.getCollege().isEmpty())
            .collect(Collectors.groupingBy(Reservation::getCollege, Collectors.counting()));
        
        collegeCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .forEach(entry -> {
                ranks.add(new CollegeRank(entry.getKey(), entry.getValue()));
            });
        
        return ranks;
    }

    @Override
    public byte[] exportStatistics(String startDate, String endDate, String campus) throws Exception {
        StatisticsResult result = getStatisticsOverview(startDate, endDate, campus);

        // 确保文件名与您磁盘上的完全一致（注意不要有多余空格）
        String fileName = "车辆预约入校管理系统_数据统计报表模板.xlsx";
        InputStream templateStream = getClass().getClassLoader().getResourceAsStream("templates/" + fileName);

        if (templateStream == null) {
            throw new RuntimeException("模板文件不存在，请检查 resources/templates/ 目录下的文件名");
        }

        Workbook workbook = WorkbookFactory.create(templateStream);
        Sheet sheet = workbook.getSheetAt(0);

        // 【关键】千万不要调用 clearSheetData！直接调用 fillStatisticsData 填空即可。
        // 只要模板里的空行保留了边框，POI 就会自动保留样式。
        fillStatisticsData(sheet, result, startDate, endDate, campus);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        templateStream.close();

        return outputStream.toByteArray();
    }

    private void fillStatisticsData(Sheet sheet, StatisticsResult result, String startDate, String endDate, String campus) {
        // Java POI 行号索引从 0 开始，Excel 第 N 行对应索引 N-1

        // 1. 顶部统计时间和校区 (Excel 第 2 行 -> 索引 1)
        setCellValue(sheet, 1, 1, startDate + " 至 " + endDate);
        setCellValue(sheet, 1, 2, "校区：" + (campus != null && !campus.isEmpty() ? campus : "全部校区"));

        // 2. 预约状态统计 (Excel 第 5 行开始 -> 索引 4)
        int row = 4;
        List<StatusStat> statusStats = (List<StatusStat>) result.getStatusStats();
        if (statusStats != null) {
            for (StatusStat stat : statusStats) {
                setCellValue(sheet, row, 0, stat.getStatus());
                setCellValue(sheet, row, 1, stat.getCount());
                setCellValue(sheet, row++, 2, stat.getPercentage());
            }
        }

        // 3. 校区预约统计 (Excel 第 12 行开始 -> 索引 11)
        row = 11;
        List<CampusStat> campusStats = (List<CampusStat>) result.getCampusStats();
        if (campusStats != null) {
            for (CampusStat stat : campusStats) {
                setCellValue(sheet, row, 0, stat.getCampus());
                setCellValue(sheet, row, 1, stat.getCount());
                setCellValue(sheet, row++, 2, stat.getPercentage());
            }
        }

        // 4. 审核数据统计 (Excel 第 19 行开始 -> 索引 18)
        row = 18;
        List<AuditStat> auditStats = (List<AuditStat>) result.getAuditStats();
        if (auditStats != null) {
            for (AuditStat stat : auditStats) {
                setCellValue(sheet, row, 0, stat.getType());
                setCellValue(sheet, row, 1, stat.getPassed());
                setCellValue(sheet, row, 2, stat.getRejected());
                setCellValue(sheet, row++, 3, stat.getTotal());
            }
        }

        // 5. 车辆信息统计 (Excel 第 24 行开始 -> 索引 23)
        row = 23;
        List<CarStat> carStats = (List<CarStat>) result.getCarStats();
        if (carStats != null) {
            for (CarStat stat : carStats) {
                setCellValue(sheet, row, 0, stat.getType());
                setCellValue(sheet, row, 1, stat.getCount());
                setCellValue(sheet, row++, 2, stat.getPercentage());
            }
        }

        // 6. 访客信息统计 (Excel 第 29 行开始 -> 索引 28)
        row = 28;
        List<VisitorStat> visitorStats = (List<VisitorStat>) result.getVisitorStats();
        if (visitorStats != null) {
            for (VisitorStat stat : visitorStats) {
                setCellValue(sheet, row, 0, stat.getType());
                setCellValue(sheet, row, 1, stat.getCount());
                setCellValue(sheet, row++, 2, stat.getPercentage());
            }
        }

        // 7. 学院访问排行 (Excel 第 34 行开始 -> 索引 33)
        row = 33;
        List<CollegeRank> collegeRank = (List<CollegeRank>) result.getCollegeRank();
        if (collegeRank != null) {
            for (int i = 0; i < collegeRank.size(); i++) {
                CollegeRank rank = collegeRank.get(i);
                setCellValue(sheet, row, 0, i + 1);
                setCellValue(sheet, row, 1, rank.getCollege());
                setCellValue(sheet, row++, 2, rank.getVisitCount());
            }
        }
    }

    // 辅助方法：安全赋值，不破坏原有单元格样式
    private void setCellValue(Sheet sheet, int rowIndex, int colIndex, Object value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }

        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value != null ? value.toString() : "");
        }
    }

}
