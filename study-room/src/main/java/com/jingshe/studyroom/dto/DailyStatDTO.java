package com.jingshe.studyroom.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 按天聚合的营业数据
 */
@Data
public class DailyStatDTO {

    private LocalDate statDate;

    private Long orderCount;

    private BigDecimal turnover;

    private Long validCount;
}
