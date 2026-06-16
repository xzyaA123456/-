package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Play;
import com.ttms.mapper.PlayMapper;
import com.ttms.mapper.TicketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlayService extends ServiceImpl<PlayMapper, Play> {

    private final TicketMapper ticketMapper;

    public List<Map<String, Object>> ranking(String period) {
        LocalDateTime startDate = null;
        LocalDate today = LocalDate.now();
        if ("week".equals(period)) {
            startDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        } else if ("month".equals(period)) {
            startDate = today.withDayOfMonth(1).atStartOfDay();
        }
        return ticketMapper.selectRanking(startDate);
    }

    public List<Play> list(String name, String type) {
        QueryWrapper<Play> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }
        wrapper.eq("status", 1);
        wrapper.orderByDesc("create_time");
        return list(wrapper);
    }

    public Play getById(Long id) {
        return baseMapper.selectById(id);
    }

    public boolean add(Play play) {
        return save(play);
    }

    public boolean update(Play play) {
        return updateById(play);
    }

    public boolean delete(Long id) {
        Play play = getById(id);
        if (play != null) {
            play.setStatus(0);
            return updateById(play);
        }
        return false;
    }
}
