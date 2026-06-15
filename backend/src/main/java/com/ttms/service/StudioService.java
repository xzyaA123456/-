package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Seat;
import com.ttms.entity.Studio;
import com.ttms.mapper.SeatMapper;
import com.ttms.mapper.StudioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudioService extends ServiceImpl<StudioMapper, Studio> {

    private final SeatMapper seatMapper;

    public List<Studio> list(String name) {
        QueryWrapper<Studio> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        wrapper.eq("status", 1);
        return list(wrapper);
    }

    public Studio getById(Long id) {
        return baseMapper.selectById(id);
    }

    public boolean existsByName(String name, Long excludeId) {
        QueryWrapper<Studio> wrapper = new QueryWrapper<>();
        wrapper.eq("name", name);
        wrapper.eq("status", 1);
        if (excludeId != null) {
            wrapper.ne("id", excludeId);
        }
        return baseMapper.selectCount(wrapper) > 0;
    }

    public boolean add(Studio studio) {
        if (existsByName(studio.getName(), null)) {
            return false;
        }
        List<Studio> allStudios = list(new QueryWrapper<Studio>().select("id"));
        long maxId = allStudios.stream().mapToLong(s -> s.getId() != null ? s.getId() : 0L).max().orElse(0L);
        studio.setId(maxId + 1);
        if (!save(studio)) return false;
        Long studioId = studio.getId();
        Integer rowCount = studio.getRowCount();
        Integer colCount = studio.getColCount();
        if (studioId != null && rowCount != null && colCount != null) {
            for (int r = 1; r <= rowCount; r++) {
                for (int c = 1; c <= colCount; c++) {
                    Seat seat = new Seat();
                    seat.setStudioId(studioId);
                    seat.setSeatRow(r);
                    seat.setSeatCol(c);
                    seat.setStatus(1);
                    seatMapper.insert(seat);
                }
            }
        }
        return true;
    }

    public boolean update(Studio studio) {
        return updateById(studio);
    }

    public boolean delete(Long id) {
        Studio studio = getById(id);
        if (studio != null) {
            studio.setStatus(0);
            return updateById(studio);
        }
        return false;
    }
}
