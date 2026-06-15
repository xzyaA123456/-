package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Play;
import com.ttms.mapper.PlayMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayService extends ServiceImpl<PlayMapper, Play> {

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
