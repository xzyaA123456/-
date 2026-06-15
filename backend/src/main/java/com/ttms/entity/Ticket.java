package com.ttms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ticket")
public class Ticket {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scheduleId;
    private Long seatId;
    private BigDecimal price;
    private Integer status;
    private LocalDateTime lockTime;
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private Integer seatRow;
    @TableField(exist = false)
    private Integer seatCol;
    @TableField(exist = false)
    private String scheduleName;
}
