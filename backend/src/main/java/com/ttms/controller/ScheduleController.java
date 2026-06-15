package com.ttms.controller;

import com.ttms.entity.Schedule;
import com.ttms.service.ScheduleService;
import com.ttms.service.TicketService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/ScheduleServlet")
@RequiredArgsConstructor
@CrossOrigin
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final TicketService ticketService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) Long playId,
                            @RequestParam(required = false) Long studioId,
                            @RequestParam(required = false) Long id,
                            @RequestParam(required = false) String showTime,
                            @RequestParam(required = false) String price,
                            @RequestParam(required = false) Integer status) {
        switch (action) {
            case "list":
                List<Schedule> schedules = scheduleService.list(playId, studioId);
                return Result.success(schedules);
            case "get":
                if (id != null) {
                    return Result.success(scheduleService.getById(id));
                }
                return Result.error("ID不能为空");
            case "add":
                Schedule schedule = new Schedule();
                if (playId != null) schedule.setPlayId(playId);
                if (studioId != null) schedule.setStudioId(studioId);
                if (showTime != null) schedule.setShowTime(LocalDateTime.parse(showTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                if (price != null) schedule.setPrice(new java.math.BigDecimal(price));
                if (status != null) schedule.setStatus(status);
                if (scheduleService.add(schedule)) {
                    int ticketCount = ticketService.generateTickets(schedule.getId());
                    if (ticketCount > 0) {
                        return Result.success("添加成功，已生成" + ticketCount + "张座位票");
                    }
                    return Result.success("添加成功（该演出厅暂无可生成座位数据）");
                }
                return Result.error("添加失败");
            case "update":
                Schedule updateSchedule = new Schedule();
                updateSchedule.setId(id);
                if (playId != null) updateSchedule.setPlayId(playId);
                if (studioId != null) updateSchedule.setStudioId(studioId);
                if (showTime != null) updateSchedule.setShowTime(LocalDateTime.parse(showTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                if (price != null) updateSchedule.setPrice(new java.math.BigDecimal(price));
                if (status != null) updateSchedule.setStatus(status);
                if (scheduleService.update(updateSchedule)) {
                    return Result.success("更新成功");
                }
                return Result.error("更新失败");
            case "delete":
                if (scheduleService.delete(id)) {
                    return Result.success("删除成功");
                }
                return Result.error("删除失败");
            default:
                return Result.error("未知操作");
        }
    }
}
