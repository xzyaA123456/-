package com.ttms.controller;

import com.ttms.entity.Sale;
import com.ttms.service.SaleService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/SaleServlet")
@RequiredArgsConstructor
@CrossOrigin
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate,
                            @RequestParam(required = false) Long customerId,
                            @RequestParam(required = false) Long saleId,
                            @RequestParam(required = false) String date,
                            @RequestParam(required = false) Long employeeId,
                            @RequestParam(required = false) Integer type,
                            @RequestParam(required = false) String ticketIds) {
        switch (action) {
            case "list":
                List<Sale> sales = saleService.list(startDate, endDate);
                return Result.success(sales);
            case "listByCustomer":
                if (customerId != null) {
                    List<Sale> customerSales = saleService.listByCustomer(customerId);
                    return Result.success(customerSales);
                }
                return Result.error("客户ID不能为空");
            case "listItemsBySale":
                if (saleId != null) {
                    return Result.success(saleService.listItemsBySale(saleId));
                }
                return Result.error("订单ID不能为空");
            case "get":
                if (saleId != null) {
                    return Result.success(saleService.getById(saleId));
                }
                return Result.error("订单ID不能为空");
            case "create":
                if (ticketIds != null && customerId != null) {
                    List<Long> ids = Arrays.stream(ticketIds.split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList());
                    Sale sale = saleService.createSale(ids, customerId, employeeId, type != null ? type : 1);
                    return Result.success(sale);
                }
                return Result.error("参数错误");
            case "pay":
                if (saleId != null && saleService.pay(saleId)) {
                    return Result.success("支付成功");
                }
                return Result.error("支付失败");
            case "cancelOrder":
                if (saleId != null && saleService.cancelOrder(saleId)) {
                    return Result.success("订单已取消");
                }
                return Result.error("取消失败");
            case "refund":
                if (saleService.refund(saleId)) {
                    return Result.success("退款成功");
                }
                return Result.error("退款失败");
            case "refundTicket":
                if (saleId != null && ticketIds != null) {
                    Long tid = Long.parseLong(ticketIds);
                    if (saleService.refundTicket(saleId, tid)) {
                        return Result.success("退票成功");
                    }
                    return Result.error("退票失败");
                }
                return Result.error("参数错误");
            case "dailySales":
                if (date != null) {
                    BigDecimal dailyTotal = saleService.dailySales(date);
                    return Result.success(dailyTotal);
                }
                return Result.error("日期不能为空");
            default:
                return Result.error("未知操作");
        }
    }
}
