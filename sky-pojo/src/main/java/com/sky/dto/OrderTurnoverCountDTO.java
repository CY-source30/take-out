package com.sky.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class OrderTurnoverCountDTO {
    private LocalDate reportDate; // 对应 SQL 里的日期
    private Integer TurnoverCount;    // 对应 SQL 里的 count(*)
}
