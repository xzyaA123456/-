package com.ttms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("play")
public class Play {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type;
    private String language;
    private Integer duration;
    private BigDecimal price;
    private String introduction;
    private String poster;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
