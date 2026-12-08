package com.jingshe.studyroom.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 营业汇总
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportSummaryVO {

    private BigDecimal turnover;

    private Long orderCount;

    private Long validCount;

    /** 完成率，百分比数值，如 85.7 */
    private BigDecimal completionRate;

    /** 客单价 */
    private BigDecimal avgAmount;
}
