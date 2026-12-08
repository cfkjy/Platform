package com.jingshe.studyroom.controller.user;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.service.SeatService;
import com.jingshe.studyroom.vo.SeatMapVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/user/seat")
@RequiredArgsConstructor
@Tag(name = "用户端-座位")
public class UserSeatController {

    private final SeatService seatService;

    @GetMapping("/map")
    @Operation(summary = "座位图（含占用状态）")
    public Result<List<SeatMapVO>> map(
            @RequestParam Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Integer startSlot,
            @RequestParam Integer endSlot) {
        return Result.success(seatService.seatMap(storeId, date, startSlot, endSlot));
    }
}
