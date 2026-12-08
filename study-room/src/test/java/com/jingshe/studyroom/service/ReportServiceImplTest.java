package com.jingshe.studyroom.service;

import com.jingshe.studyroom.dto.DailyStatDTO;
import com.jingshe.studyroom.mapper.ReservationMapper;
import com.jingshe.studyroom.service.impl.ReportServiceImpl;
import com.jingshe.studyroom.vo.ReportSummaryVO;
import com.jingshe.studyroom.vo.ReportTrendVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    void trendFillsMissingDaysWithZero() {
        LocalDate today = LocalDate.now();
        when(reservationMapper.listDailyStats(any(), any(), any()))
                .thenReturn(Arrays.asList(
                        stat(today.minusDays(2), 3, "30.00", 3),
                        stat(today, 2, "20.00", 1)));

        ReportTrendVO trend = reportService.getTrend(1L, 3);

        assertThat(trend.getDateList()).hasSize(3);
        assertThat(trend.getOrderCountList()).containsExactly(3L, 0L, 2L);
        assertThat(trend.getTurnoverList()).containsExactly(
                new BigDecimal("30.00"), BigDecimal.ZERO, new BigDecimal("20.00"));
        assertThat(trend.getValidCountList()).containsExactly(3L, 0L, 1L);
    }

    @Test
    void summaryCalculatesCompletionRateAndAverage() {
        LocalDate today = LocalDate.now();
        when(reservationMapper.listDailyStats(any(), any(), any()))
                .thenReturn(Arrays.asList(
                        stat(today.minusDays(1), 4, "100.00", 3),
                        stat(today, 2, "40.00", 2)));

        ReportSummaryVO summary = reportService.getSummary(1L, 7);

        assertThat(summary.getOrderCount()).isEqualTo(6L);
        assertThat(summary.getValidCount()).isEqualTo(5L);
        assertThat(summary.getTurnover()).isEqualByComparingTo(new BigDecimal("140.00"));
        assertThat(summary.getCompletionRate()).isEqualByComparingTo(new BigDecimal("83.3"));
        assertThat(summary.getAvgAmount()).isEqualByComparingTo(new BigDecimal("28.00"));
    }

    private DailyStatDTO stat(LocalDate date, long orders, String turnover, long valid) {
        DailyStatDTO dto = new DailyStatDTO();
        dto.setStatDate(date);
        dto.setOrderCount(orders);
        dto.setTurnover(new BigDecimal(turnover));
        dto.setValidCount(valid);
        return dto;
    }
}
