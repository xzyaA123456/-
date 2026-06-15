package com.ttms.controller;

import com.ttms.entity.Ticket;
import com.ttms.service.TicketService;
import com.ttms.service.SaleService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/TicketServlet")
@RequiredArgsConstructor
@CrossOrigin
public class TicketController {

    private final TicketService ticketService;
    private final SaleService saleService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) Long scheduleId,
                            @RequestParam(required = false) Long ticketId,
                            @RequestParam(required = false) String ticketIds,
                            @RequestParam(required = false) Long customerId,
                            @RequestParam(required = false) Long employeeId,
                            @RequestParam(required = false) Integer type) {
        switch (action) {
            case "listBySchedule":
                if (scheduleId != null) {
                    List<Ticket> tickets = ticketService.listBySchedule(scheduleId);
                    return Result.success(tickets);
                }
                return Result.error("演出ID不能为空");
            case "get":
                if (ticketId != null) {
                    return Result.success(ticketService.getById(ticketId));
                }
                return Result.error("票ID不能为空");
            case "lock":
                if (ticketId != null && ticketService.lock(ticketId)) {
                    return Result.success("锁定成功");
                }
                return Result.error("锁定失败");
            case "unlock":
                if (ticketId != null && ticketService.unlock(ticketId)) {
                    return Result.success("解锁成功");
                }
                return Result.error("解锁失败");
            case "batchUnlock":
                if (ticketIds != null) {
                    List<Long> unlockIds = Arrays.stream(ticketIds.split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList());
                    for (Long id : unlockIds) ticketService.unlock(id);
                    return Result.success("批量解锁成功");
                }
                return Result.error("参数错误");
            case "buy":
                if (ticketIds != null && customerId != null) {
                    List<Long> ids = Arrays.stream(ticketIds.split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList());
                    saleService.createSale(ids, customerId, employeeId, type != null ? type : 1);
                    return Result.success("购票成功");
                }
                return Result.error("参数错误");
            case "verify":
                if (ticketId != null && ticketService.verify(ticketId)) {
                    return Result.success("验票成功");
                }
                return Result.error("验票失败或票已验过");
            case "generate":
                if (scheduleId != null) {
                    int count = ticketService.generateTickets(scheduleId);
                    if (count > 0) return Result.success("成功生成" + count + "张票");
                    if (count == 0) return Result.error("该演出厅暂无座位数据");
                    return Result.error("生成失败，演出或演出厅不存在");
                }
                return Result.error("参数错误");
            case "count":
                if (scheduleId != null) {
                    return Result.success(ticketService.countBySchedule(scheduleId));
                }
                return Result.error("参数错误");
            default:
                return Result.error("未知操作");
        }
    }
}
