package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.SeatBatchCreateDTO;
import com.jingshe.studyroom.entity.Seat;
import com.jingshe.studyroom.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/seat")
@RequiredArgsConstructor
@Tag(name = "管理端-座位")
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/list")
    @Operation(summary = "座位列表")
    public Result<List<Seat>> list(@RequestParam Long storeId,
                                   @RequestParam(required = false) Long areaId) {
        return Result.success(seatService.list(storeId, areaId));
    }

    @PostMapping("/batch")
    @Operation(summary = "批量生成座位")
    public Result<Integer> batch(@RequestBody @Valid SeatBatchCreateDTO dto) {
        return Result.success(seatService.batchCreate(dto));
    }

    @PutMapping("/status/{status}")
    @Operation(summary = "启用/停用座位")
    public Result<Void> updateStatus(@PathVariable Integer status, @RequestParam Long id) {
        seatService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除座位")
    public Result<Void> delete(@PathVariable Long id) {
        seatService.delete(id);
        return Result.success();
    }
}
