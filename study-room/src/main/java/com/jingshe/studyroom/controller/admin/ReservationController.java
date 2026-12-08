package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.PageResult;
import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.VerifyDTO;
import com.jingshe.studyroom.entity.Employee;
import com.jingshe.studyroom.service.EmployeeService;
import com.jingshe.studyroom.service.ReservationService;
import com.jingshe.studyroom.vo.ReservationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/reservation")
@RequiredArgsConstructor
@Tag(name = "管理端-预约")
public class ReservationController {

    private final ReservationService reservationService;
    private final EmployeeService employeeService;

    @GetMapping("/page")
    @Operation(summary = "预约分页查询")
    public Result<PageResult<ReservationVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bizDate) {
        Employee employee = employeeService.getCurrent();
        return Result.success(reservationService.pageForAdmin(
                page, pageSize, employee.getStoreId(), status, bizDate));
    }

    @PostMapping("/verify")
    @Operation(summary = "扫码核销")
    public Result<Void> verify(@RequestBody @Valid VerifyDTO dto) {
        reservationService.verify(dto.getVerifyCode());
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "预约详情")
    public Result<ReservationVO> detail(@PathVariable Long id) {
        return Result.success(reservationService.detailForAdmin(id));
    }
}
