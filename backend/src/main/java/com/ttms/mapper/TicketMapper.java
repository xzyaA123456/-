package com.ttms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttms.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface TicketMapper extends BaseMapper<Ticket> {

    @Select("SELECT p.id AS playId, p.name AS playName, p.type AS playType, " +
            "p.duration AS playDuration, p.price AS playPrice, p.poster AS playPoster, " +
            "COUNT(t.id) AS salesCount, COALESCE(SUM(sch.price), 0) AS revenue " +
            "FROM ticket t " +
            "JOIN schedule sch ON t.schedule_id = sch.id " +
            "JOIN play p ON sch.play_id = p.id " +
            "JOIN sale_item si ON t.id = si.ticket_id " +
            "JOIN sale s ON si.sale_id = s.id " +
            "WHERE t.status = 3 AND p.status = 1 " +
            "AND (#{startDate} IS NULL OR s.pay_time >= #{startDate}) " +
            "GROUP BY p.id, p.name, p.type, p.duration, p.price, p.poster " +
            "ORDER BY salesCount DESC")
    List<Map<String, Object>> selectRanking(@Param("startDate") LocalDateTime startDate);
}
