package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.AreaDTO;
import com.jingshe.studyroom.entity.Area;
import com.jingshe.studyroom.service.AreaService;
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
@RequestMapping("/admin/area")
@RequiredArgsConstructor
@Tag(name = "管理端-区域")
public class AreaController {

    private final AreaService areaService;

    @GetMapping("/list")
    @Operation(summary = "区域列表")
    public Result<List<Area>> list(@RequestParam Long storeId) {
        return Result.success(areaService.listByStore(storeId));
    }

    @PostMapping
    @Operation(summary = "新增区域")
    public Result<Void> save(@RequestBody @Valid AreaDTO dto) {
        areaService.save(dto);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改区域")
    public Result<Void> update(@RequestBody @Valid AreaDTO dto) {
        areaService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除区域")
    public Result<Void> delete(@PathVariable Long id) {
        areaService.delete(id);
        return Result.success();
    }
}
