package com.sky.dto;

import lombok.Data;

import java.time.LocalDate;

// 用于接收数据库查询出来的每一天的数据
@Data
public class UserCountDTO {
    private LocalDate reportDate; // 对应 SQL 里的日期
    private Integer userCount;    // 对应 SQL 里的 count(*)
}
