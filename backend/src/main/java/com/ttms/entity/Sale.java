package com.ttms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sale")
public class Sale {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long employeeId;
    private Long customerId;
    private BigDecimal totalMoney;
    private Integer ticketCount;
    private Integer type;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String employeeName;
    @TableField(exist = false)
    private Boolean overdue;
}
