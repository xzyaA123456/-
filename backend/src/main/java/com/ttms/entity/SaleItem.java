package com.ttms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sale_item")
public class SaleItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long saleId;
    private Long ticketId;
    private BigDecimal price;
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private Integer seatRow;
    @TableField(exist = false)
    private Integer seatCol;
    @TableField(exist = false)
    private String playName;
    @TableField(exist = false)
    private LocalDateTime showTime;
}
