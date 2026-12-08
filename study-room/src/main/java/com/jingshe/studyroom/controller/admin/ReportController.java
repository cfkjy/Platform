package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.entity.Employee;
import com.jingshe.studyroom.service.EmployeeService;
import com.jingshe.studyroom.service.ReportService;
import com.jingshe.studyroom.vo.ReportSummaryVO;
import com.jingshe.studyroom.vo.ReportTrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/report")
@RequiredArgsConstructor
@Tag(name = "管理端-营业报表")
public class ReportController {

    private final ReportService reportService;
    private final EmployeeService employeeService;

    @GetMapping("/trend")
    @Operation(summary = "营业趋势")
    public Result<ReportTrendVO> trend(@RequestParam(defaultValue = "7") int days) {
        Long storeId = currentStoreId();
        return Result.success(reportService.getTrend(storeId, normalizeDays(days)));
    }

    @GetMapping("/summary")
    @Operation(summary = "营业汇总")
    public Result<ReportSummaryVO> summary(@RequestParam(defaultValue = "7") int days) {
        Long storeId = currentStoreId();
        return Result.success(reportService.getSummary(storeId, normalizeDays(days)));
    }

    private Long currentStoreId() {
        Employee employee = employeeService.getCurrent();
        return employee.getStoreId();
    }

    private int normalizeDays(int days) {
        return Math.min(Math.max(days, 1), 30);
    }
}
