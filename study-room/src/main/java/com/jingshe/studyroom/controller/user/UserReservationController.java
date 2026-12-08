package com.jingshe.studyroom.controller.user;

import com.jingshe.studyroom.common.result.PageResult;
import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.ReservationCreateDTO;
import com.jingshe.studyroom.service.ReservationService;
import com.jingshe.studyroom.vo.ReservationSubmitVO;
import com.jingshe.studyroom.vo.ReservationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/reservation")
@RequiredArgsConstructor
@Tag(name = "用户端-预约")
public class UserReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "创建预约")
    public Result<ReservationSubmitVO> create(@RequestBody @Valid ReservationCreateDTO dto) {
        return Result.success(reservationService.create(dto));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "支付预约（1微信 2次卡）")
    public Result<Void> pay(@PathVariable Long id,
                            @RequestParam(defaultValue = "1") Integer payMethod) {
        reservationService.pay(id, payMethod);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消预约")
    public Result<Void> cancel(@PathVariable Long id,
                               @RequestParam(required = false) String reason) {
        reservationService.cancel(id, reason);
        return Result.success();
    }

    @GetMapping("/page")
    @Operation(summary = "我的预约")
    public Result<PageResult<ReservationVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(reservationService.pageForUser(page, pageSize, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "预约详情")
    public Result<ReservationVO> detail(@PathVariable Long id) {
        return Result.success(reservationService.detailForUser(id));
    }
}
