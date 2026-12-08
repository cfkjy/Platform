package com.jingshe.studyroom.service.impl;

import com.jingshe.studyroom.dto.DailyStatDTO;
import com.jingshe.studyroom.mapper.ReservationMapper;
import com.jingshe.studyroom.service.ReportService;
import com.jingshe.studyroom.vo.ReportSummaryVO;
import com.jingshe.studyroom.vo.ReportTrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReservationMapper reservationMapper;

    @Override
    public ReportTrendVO getTrend(Long storeId, int days) {
        LocalDate end = LocalDate.now();
        LocalDate begin = end.minusDays(days - 1L);

        Map<LocalDate, DailyStatDTO> statMap = reservationMapper
                .listDailyStats(storeId, begin, end)
                .stream()
                .collect(Collectors.toMap(DailyStatDTO::getStatDate, Function.identity()));

        List<String> dateList = new ArrayList<>();
        List<BigDecimal> turnoverList = new ArrayList<>();
        List<Long> orderCountList = new ArrayList<>();
        List<Long> validCountList = new ArrayList<>();

        for (LocalDate date = begin; !date.isAfter(end); date = date.plusDays(1)) {
            DailyStatDTO stat = statMap.get(date);
            dateList.add(date.toString());
            turnoverList.add(stat == null || stat.getTurnover() == null
                    ? BigDecimal.ZERO : stat.getTurnover());
            orderCountList.add(stat == null || stat.getOrderCount() == null
                    ? 0L : stat.getOrderCount());
            validCountList.add(stat == null || stat.getValidCount() == null
                    ? 0L : stat.getValidCount());
        }

        return ReportTrendVO.builder()
                .dateList(dateList)
                .turnoverList(turnoverList)
                .orderCountList(orderCountList)
                .validCountList(validCountList)
                .build();
    }

    @Override
    public ReportSummaryVO getSummary(Long storeId, int days) {
        LocalDate end = LocalDate.now();
        LocalDate begin = end.minusDays(days - 1L);

        List<DailyStatDTO> stats = reservationMapper.listDailyStats(storeId, begin, end);

        BigDecimal turnover = BigDecimal.ZERO;
        long orderCount = 0L;
        long validCount = 0L;
        for (DailyStatDTO stat : stats) {
            if (stat.getTurnover() != null) {
                turnover = turnover.add(stat.getTurnover());
            }
            if (stat.getOrderCount() != null) {
                orderCount += stat.getOrderCount();
            }
            if (stat.getValidCount() != null) {
                validCount += stat.getValidCount();
            }
        }

        BigDecimal completionRate = orderCount == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(validCount)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(orderCount), 1, RoundingMode.HALF_UP);

        BigDecimal avgAmount = validCount == 0
                ? BigDecimal.ZERO
                : turnover.divide(BigDecimal.valueOf(validCount), 2, RoundingMode.HALF_UP);

        return ReportSummaryVO.builder()
                .turnover(turnover)
                .orderCount(orderCount)
                .validCount(validCount)
                .completionRate(completionRate)
                .avgAmount(avgAmount)
                .build();
    }
}
