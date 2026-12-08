package com.jingshe.studyroom.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 营业趋势
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportTrendVO {

    private List<String> dateList;

    private List<BigDecimal> turnoverList;

    private List<Long> orderCountList;

    private List<Long> validCountList;
}
