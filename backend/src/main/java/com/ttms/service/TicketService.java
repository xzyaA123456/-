package com.ttms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ttms.entity.Schedule;
import com.ttms.entity.Seat;
import com.ttms.entity.Studio;
import com.ttms.entity.Ticket;
import com.ttms.mapper.SeatMapper;
import com.ttms.mapper.TicketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.scheduling.annotation.Scheduled;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TicketService extends ServiceImpl<TicketMapper, Ticket> {

    private final ScheduleService scheduleService;
    private final StudioService studioService;
    private final SeatMapper seatMapper;

    public List<Ticket> listBySchedule(Long scheduleId) {
        QueryWrapper<Ticket> wrapper = new QueryWrapper<>();
        wrapper.eq("schedule_id", scheduleId);
        List<Ticket> tickets = list(wrapper);
        if (!tickets.isEmpty()) {
            List<Long> seatIds = tickets.stream().map(Ticket::getSeatId).collect(java.util.stream.Collectors.toList());
            List<Seat> seats = seatMapper.selectList(new QueryWrapper<Seat>().in("id", seatIds));
            java.util.Map<Long, Seat> seatMap = seats.stream().collect(java.util.stream.Collectors.toMap(Seat::getId, s -> s));
            for (Ticket ticket : tickets) {
                Seat seat = seatMap.get(ticket.getSeatId());
                if (seat != null) {
                    ticket.setSeatRow(seat.getSeatRow());
                    ticket.setSeatCol(seat.getSeatCol());
                }
            }
        }
        return tickets;
    }

    public int countBySchedule(Long scheduleId) {
        QueryWrapper<Ticket> wrapper = new QueryWrapper<>();
        wrapper.eq("schedule_id", scheduleId);
        return (int) count(wrapper);
    }

    public Ticket getById(Long id) {
        Ticket ticket = baseMapper.selectById(id);
        if (ticket != null && ticket.getSeatId() != null) {
            Seat seat = seatMapper.selectById(ticket.getSeatId());
            if (seat != null) {
                ticket.setSeatRow(seat.getSeatRow());
                ticket.setSeatCol(seat.getSeatCol());
            }
        }
        return ticket;
    }

    private final Map<Long, Long> lastLockOp = new ConcurrentHashMap<>();
    private static final long LOCK_COOLDOWN_MS = 1000;

    public boolean lock(Long ticketId) {
        long now = System.currentTimeMillis();
        Long lastOp = lastLockOp.get(ticketId);
        if (lastOp != null && now - lastOp < LOCK_COOLDOWN_MS) {
            return false;
        }
        Ticket ticket = baseMapper.selectById(ticketId);
        if (ticket == null || ticket.getStatus() != 1) return false;
        Ticket update = new Ticket();
        update.setStatus(2);
        update.setLockTime(LocalDateTime.now());
        int rows = baseMapper.update(update, new UpdateWrapper<Ticket>()
                .eq("id", ticketId)
                .eq("status", 1));
        if (rows > 0) lastLockOp.put(ticketId, now);
        return rows > 0;
    }

    public boolean unlock(Long ticketId) {
        long now = System.currentTimeMillis();
        Long lastOp = lastLockOp.get(ticketId);
        if (lastOp != null && now - lastOp < LOCK_COOLDOWN_MS) {
            return false;
        }
        Ticket update = new Ticket();
        update.setStatus(1);
        update.setLockTime(null);
        int rows = baseMapper.update(update, new UpdateWrapper<Ticket>()
                .eq("id", ticketId)
                .eq("status", 2));
        if (rows > 0) lastLockOp.put(ticketId, now);
        return rows > 0;
    }

    public boolean buy(List<Long> ticketIds) {
        for (Long ticketId : ticketIds) {
            Ticket update = new Ticket();
            update.setStatus(3);
            int rows = baseMapper.update(update, new UpdateWrapper<Ticket>()
                    .eq("id", ticketId)
                    .eq("status", 2));
            if (rows == 0) return false;
        }
        return true;
    }

    public boolean batchUnlock(List<Long> ticketIds) {
        for (Long id : ticketIds) {
            unlock(id);
        }
        return true;
    }

    public boolean verify(Long ticketId) {
        Ticket update = new Ticket();
        update.setStatus(4);
        int rows = baseMapper.update(update, new UpdateWrapper<Ticket>()
                .eq("id", ticketId)
                .eq("status", 3));
        if (rows > 0) return true;
        Ticket ticket = baseMapper.selectById(ticketId);
        return ticket != null && ticket.getStatus() == 4;
    }

    public int generateTickets(Long scheduleId) {
        Schedule schedule = scheduleService.getById(scheduleId);
        if (schedule == null) return -1;

        Long studioId = schedule.getStudioId();
        BigDecimal price = schedule.getPrice();
        if (studioId == null || price == null) return -1;

        Studio studio = studioService.getById(studioId);
        if (studio == null) return -1;

        List<Seat> seats = seatMapper.selectList(
            new QueryWrapper<Seat>().eq("studio_id", studioId)
        );
        if (seats.isEmpty()) {
            Integer rowCount = studio.getRowCount();
            Integer colCount = studio.getColCount();
            if (rowCount == null || colCount == null) return 0;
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
            seats = seatMapper.selectList(new QueryWrapper<Seat>().eq("studio_id", studioId));
        }

        List<Long> existingSeatIds = list(
            new QueryWrapper<Ticket>().eq("schedule_id", scheduleId).select("seat_id")
        ).stream().map(Ticket::getSeatId).collect(java.util.stream.Collectors.toList());

        int count = 0;
        for (Seat seat : seats) {
            if (existingSeatIds.contains(seat.getId())) continue;
            Ticket ticket = new Ticket();
            ticket.setScheduleId(scheduleId);
            ticket.setSeatId(seat.getId());
            ticket.setPrice(price);
            ticket.setStatus(1);
            if (save(ticket)) count++;
        }
        return count;
    }

    @Scheduled(fixedRate = 30000)
    public void autoUnlockExpiredTickets() {
        baseMapper.update(null, new UpdateWrapper<Ticket>()
                .eq("status", 2)
                .lt("lock_time", LocalDateTime.now().minusMinutes(5))
                .set("status", 1)
                .set("lock_time", null));
    }
}
