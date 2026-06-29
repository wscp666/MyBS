package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pojo.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    @Select("SELECT campus, COUNT(*) as count FROM reservation " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "AND campus IS NOT NULL AND campus != '' " +
            "GROUP BY campus")
    List<Map<String, Object>> countByCampus(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    @Select("SELECT DATE(create_time) as date, COUNT(*) as count FROM reservation " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> countByDate(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    @Select("SELECT college, COUNT(*) as count FROM reservation " +
            "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
            "AND college IS NOT NULL AND college != '' " +
            "GROUP BY college ORDER BY count DESC")
    List<Map<String, Object>> countByCollege(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);
}
