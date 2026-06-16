package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.*;
import com.ttms.mapper.SaleMapper;
import com.ttms.mapper.SaleItemMapper;
import com.ttms.mapper.SeatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaleService extends ServiceImpl<SaleMapper, Sale> {

    private final SaleItemMapper saleItemMapper;
    private final TicketService ticketService;
    private final CustomerService customerService;
    private final EmployeeService employeeService;
    private final ScheduleService scheduleService;
    private final PlayService playService;
    private final SeatMapper seatMapper;

    public List<Sale> list(String startDate, String endDate) {
        QueryWrapper<Sale> wrapper = new QueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge("create_time", startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le("create_time", endDate + " 23:59:59");
        }
        wrapper.orderByDesc("create_time");
        List<Sale> sales = list(wrapper);
        
        return sales.stream().map(sale -> {
            Sale result = new Sale();
            BeanUtils.copyProperties(sale, result);
            if (sale.getCustomerId() != null) {
                Customer customer = customerService.getById(sale.getCustomerId());
                if (customer != null) {
                    result.setCustomerName(customer.getName());
                }
            }
            if (sale.getEmployeeId() != null) {
                Employee employee = employeeService.getById(sale.getEmployeeId());
                if (employee != null) {
                    result.setEmployeeName(employee.getName());
                }
            }
            return result;
        }).collect(Collectors.toList());
    }

    public List<Sale> listByCustomer(Long customerId) {
        QueryWrapper<Sale> wrapper = new QueryWrapper<>();
        wrapper.eq("customer_id", customerId);
        wrapper.orderByDesc("create_time");
        List<Sale> sales = list(wrapper);
        LocalDateTime now = LocalDateTime.now();
        for (Sale sale : sales) {
            QueryWrapper<SaleItem> itemWrapper = new QueryWrapper<>();
            itemWrapper.eq("sale_id", sale.getId());
            List<SaleItem> items = saleItemMapper.selectList(itemWrapper);
            LocalDateTime maxShowTime = null;
            for (SaleItem item : items) {
                Ticket ticket = ticketService.getById(item.getTicketId());
                if (ticket != null && ticket.getScheduleId() != null) {
                    Schedule schedule = scheduleService.getById(ticket.getScheduleId());
                    if (schedule != null && schedule.getShowTime() != null) {
                        if (maxShowTime == null || schedule.getShowTime().isAfter(maxShowTime)) {
                            maxShowTime = schedule.getShowTime();
                        }
                    }
                }
            }
            sale.setOverdue(maxShowTime != null && maxShowTime.isBefore(now));
        }
        return sales;
    }

    public Sale getById(Long id) {
        Sale sale = baseMapper.selectById(id);
        if (sale == null) return null;
        Sale result = new Sale();
        BeanUtils.copyProperties(sale, result);
        if (sale.getCustomerId() != null) {
            Customer customer = customerService.getById(sale.getCustomerId());
            if (customer != null) result.setCustomerName(customer.getName());
        }
        if (sale.getEmployeeId() != null) {
            Employee employee = employeeService.getById(sale.getEmployeeId());
            if (employee != null) result.setEmployeeName(employee.getName());
        }
        return result;
    }

    public List<SaleItem> listItemsBySale(Long saleId) {
        QueryWrapper<SaleItem> wrapper = new QueryWrapper<>();
        wrapper.eq("sale_id", saleId);
        List<SaleItem> items = saleItemMapper.selectList(wrapper);
        for (SaleItem item : items) {
            Ticket ticket = ticketService.getById(item.getTicketId());
            if (ticket == null) continue;
            if (item.getPrice() == null) item.setPrice(ticket.getPrice());
            Seat seat = seatMapper.selectById(ticket.getSeatId());
            if (seat != null) {
                item.setSeatRow(seat.getSeatRow());
                item.setSeatCol(seat.getSeatCol());
            }
            Schedule schedule = scheduleService.getById(ticket.getScheduleId());
            if (schedule != null) {
                item.setShowTime(schedule.getShowTime());
                Play play = playService.getById(schedule.getPlayId());
                if (play != null) {
                    item.setPlayName(play.getName());
                }
            }
        }
        return items;
    }

    @Transactional
    public Sale createSale(List<Long> ticketIds, Long customerId, Long employeeId, Integer type) {
        List<Ticket> tickets = ticketIds.stream()
                .map(ticketService::getById)
                .collect(Collectors.toList());
        
        BigDecimal totalMoney = tickets.stream()
                .map(Ticket::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Sale sale = new Sale();
        sale.setOrderNo(generateOrderNo());
        sale.setCustomerId(customerId);
        sale.setEmployeeId(employeeId);
        sale.setTotalMoney(totalMoney);
        sale.setTicketCount(ticketIds.size());
        sale.setType(type);
        sale.setStatus(3);
        
        save(sale);
        
        for (int i = 0; i < ticketIds.size(); i++) {
            SaleItem item = new SaleItem();
            item.setSaleId(sale.getId());
            item.setTicketId(ticketIds.get(i));
            item.setPrice(tickets.get(i).getPrice());
            saleItemMapper.insert(item);
        }
        
        return sale;
    }

    @Transactional
    public boolean pay(Long saleId) {
        Sale sale = getById(saleId);
        if (sale == null || sale.getStatus() != 3) return false;
        
        QueryWrapper<SaleItem> wrapper = new QueryWrapper<>();
        wrapper.eq("sale_id", saleId);
        List<SaleItem> items = saleItemMapper.selectList(wrapper);
        List<Long> ticketIds = items.stream().map(SaleItem::getTicketId).collect(Collectors.toList());
        
        if (!ticketService.buy(ticketIds)) {
            throw new RuntimeException("支付失败，部分座位已被他人购买");
        }
        
        sale.setStatus(1);
        sale.setPayTime(LocalDateTime.now());
        updateById(sale);
        return true;
    }

    @Transactional
    public boolean cancelOrder(Long saleId) {
        Sale sale = getById(saleId);
        if (sale == null || sale.getStatus() != 3) return false;
        
        QueryWrapper<SaleItem> wrapper = new QueryWrapper<>();
        wrapper.eq("sale_id", saleId);
        List<SaleItem> items = saleItemMapper.selectList(wrapper);
        List<Long> ticketIds = items.stream().map(SaleItem::getTicketId).collect(Collectors.toList());
        
        ticketService.batchUnlock(ticketIds);
        
        sale.setStatus(2);
        updateById(sale);
        return true;
    }

    @Transactional
    public boolean refund(Long saleId) {
        Sale sale = getById(saleId);
        if (sale == null || sale.getStatus() != 1) {
            return false;
        }
        if (isSaleOverdue(saleId)) {
            return false;
        }
        
        QueryWrapper<SaleItem> wrapper = new QueryWrapper<>();
        wrapper.eq("sale_id", saleId);
        List<SaleItem> items = saleItemMapper.selectList(wrapper);
        
        for (SaleItem item : items) {
            Ticket ticket = ticketService.getById(item.getTicketId());
            if (ticket != null) {
                ticket.setStatus(1);
                ticket.setLockTime(null);
                ticketService.updateById(ticket);
            }
        }
        
        sale.setStatus(0);
        return updateById(sale);
    }

    @Transactional
    public boolean refundTicket(Long saleId, Long ticketId) {
        Sale sale = getById(saleId);
        if (sale == null || sale.getStatus() != 1) return false;
        if (isSaleOverdue(saleId)) return false;

        QueryWrapper<SaleItem> itemQuery = new QueryWrapper<>();
        itemQuery.eq("sale_id", saleId).eq("ticket_id", ticketId);
        SaleItem item = saleItemMapper.selectOne(itemQuery);
        if (item == null) return false;

        Ticket ticket = ticketService.getById(ticketId);
        if (ticket == null || ticket.getStatus() != 3) return false;
        if (isTicketOverdue(ticket)) return false;

        ticket.setStatus(1);
        ticketService.updateById(ticket);

        saleItemMapper.deleteById(item.getId());

        int newCount = sale.getTicketCount() - 1;
        BigDecimal newTotal = sale.getTotalMoney().subtract(item.getPrice() != null ? item.getPrice() : ticket.getPrice());
        sale.setTicketCount(newCount);
        sale.setTotalMoney(newTotal);
        if (newCount <= 0) {
            sale.setStatus(0);
        }
        return updateById(sale);
    }

    private boolean isSaleOverdue(Long saleId) {
        QueryWrapper<SaleItem> wrapper = new QueryWrapper<>();
        wrapper.eq("sale_id", saleId);
        List<SaleItem> items = saleItemMapper.selectList(wrapper);
        LocalDateTime now = LocalDateTime.now();
        for (SaleItem item : items) {
            Ticket t = ticketService.getById(item.getTicketId());
            if (t != null && isTicketOverdue(t)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTicketOverdue(Ticket ticket) {
        if (ticket.getScheduleId() == null) return false;
        Schedule schedule = scheduleService.getById(ticket.getScheduleId());
        return schedule != null && schedule.getShowTime() != null && schedule.getShowTime().isBefore(LocalDateTime.now());
    }

    public BigDecimal dailySales(String date) {
        QueryWrapper<Sale> wrapper = new QueryWrapper<>();
        wrapper.ge("pay_time", date + " 00:00:00");
        wrapper.le("pay_time", date + " 23:59:59");
        wrapper.eq("status", 1);
        List<Sale> sales = list(wrapper);
        
        return sales.stream()
                .map(Sale::getTotalMoney)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateOrderNo() {
        return "TTMS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}
