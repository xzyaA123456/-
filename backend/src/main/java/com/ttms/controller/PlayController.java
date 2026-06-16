package com.ttms.controller;

import com.ttms.entity.Play;
import com.ttms.service.PlayService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/PlayServlet")
@RequiredArgsConstructor
@CrossOrigin
public class PlayController {

    private final PlayService playService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) String type,
                            @RequestParam(required = false) String period,
                            @RequestParam(required = false) Long id,
                            @RequestParam(required = false) String language,
                            @RequestParam(required = false) Integer duration,
                            @RequestParam(required = false) String price,
                            @RequestParam(required = false) String introduction,
                            @RequestParam(required = false) String poster,
                            @RequestParam(required = false) Integer status) {
        switch (action) {
            case "list":
                List<Play> plays = playService.list(name, type);
                return Result.success(plays);
            case "ranking":
                List<Map<String, Object>> ranking = playService.ranking(period);
                return Result.success(ranking);
            case "get":
                if (id != null) {
                    return Result.success(playService.getById(id));
                }
                return Result.error("ID不能为空");
            case "add":
                Play play = new Play();
                play.setName(name);
                play.setType(type);
                play.setLanguage(language);
                if (duration != null) play.setDuration(duration);
                if (price != null) play.setPrice(new java.math.BigDecimal(price));
                play.setIntroduction(introduction);
                play.setPoster(poster);
                play.setStatus(status != null ? status : 1);
                if (playService.add(play)) {
                    return Result.success("添加成功");
                }
                return Result.error("添加失败");
            case "update":
                Play updatePlay = new Play();
                updatePlay.setId(id);
                updatePlay.setName(name);
                updatePlay.setType(type);
                updatePlay.setLanguage(language);
                if (duration != null) updatePlay.setDuration(duration);
                if (price != null) updatePlay.setPrice(new java.math.BigDecimal(price));
                updatePlay.setIntroduction(introduction);
                updatePlay.setPoster(poster);
                if (status != null) updatePlay.setStatus(status);
                if (playService.update(updatePlay)) {
                    return Result.success("更新成功");
                }
                return Result.error("更新失败");
            case "delete":
                if (playService.delete(id)) {
                    return Result.success("删除成功");
                }
                return Result.error("删除失败");
            default:
                return Result.error("未知操作");
        }
    }
}
