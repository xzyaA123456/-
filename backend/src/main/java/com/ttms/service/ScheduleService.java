package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Schedule;
import com.ttms.entity.Play;
import com.ttms.entity.Studio;
import com.ttms.mapper.ScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService extends ServiceImpl<ScheduleMapper, Schedule> {

    private final PlayService playService;
    private final StudioService studioService;

    public List<Schedule> list(Long playId, Long studioId) {
        QueryWrapper<Schedule> wrapper = new QueryWrapper<>();
        if (playId != null && playId > 0) {
            wrapper.eq("play_id", playId);
        }
        if (studioId != null && studioId > 0) {
            wrapper.eq("studio_id", studioId);
        }
        wrapper.orderByDesc("show_time");
        List<Schedule> schedules = list(wrapper);

        LocalDateTime now = LocalDateTime.now();
        for (Schedule s : schedules) {
            if (s.getShowTime() != null && s.getShowTime().isBefore(now) && s.getStatus() != null && s.getStatus() < 4) {
                s.setStatus(4);
                updateById(s);
            }
        }

        return schedules.stream().map(schedule -> {
            Schedule result = new Schedule();
            BeanUtils.copyProperties(schedule, result);
            if (schedule.getPlayId() != null) {
                Play play = playService.getById(schedule.getPlayId());
                if (play != null) {
                    result.setPlayName(play.getName());
                    result.setPlayType(play.getType());
                    result.setPoster(play.getPoster());
                }
            }
            if (schedule.getStudioId() != null) {
                Studio studio = studioService.getById(schedule.getStudioId());
                if (studio != null) {
                    result.setStudioName(studio.getName());
                }
            }
            return result;
        }).collect(Collectors.toList());
    }

    public Schedule getById(Long id) {
        return baseMapper.selectById(id);
    }

    public boolean add(Schedule schedule) {
        return save(schedule);
    }

    public boolean update(Schedule schedule) {
        return updateById(schedule);
    }

    public boolean delete(Long id) {
        Schedule schedule = getById(id);
        if (schedule != null) {
            schedule.setStatus(4);
            return updateById(schedule);
        }
        return false;
    }
}
