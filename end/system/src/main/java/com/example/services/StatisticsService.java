package com.example.services;

import com.example.pojo.StatisticsResult;

public interface StatisticsService {

    StatisticsResult getStatisticsOverview(String startDate, String endDate, String campus);

    byte[] exportStatistics(String startDate, String endDate, String campus) throws Exception;
}
