package com.jingshe.studyroom.service;

import com.jingshe.studyroom.vo.ReportSummaryVO;
import com.jingshe.studyroom.vo.ReportTrendVO;

public interface ReportService {

    ReportTrendVO getTrend(Long storeId, int days);

    ReportSummaryVO getSummary(Long storeId, int days);
}
