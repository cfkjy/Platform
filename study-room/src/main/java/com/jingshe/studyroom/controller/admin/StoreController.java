package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.StoreDTO;
import com.jingshe.studyroom.entity.Store;
import com.jingshe.studyroom.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/admin/store")
@RequiredArgsConstructor
@Tag(name = "管理端-门店")
public class StoreController {

    private final StoreService storeService;

    @GetMapping("/list")
    @Operation(summary = "门店列表")
    public Result<List<Store>> list(@RequestParam(required = false) Integer status) {
        return Result.success(storeService.list(status));
    }

    @PostMapping
    @Operation(summary = "新增门店")
    public Result<Void> save(@RequestBody @Valid StoreDTO dto) {
        storeService.save(dto);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改门店")
    public Result<Void> update(@RequestBody @Valid StoreDTO dto) {
        storeService.update(dto);
        return Result.success();
    }

    @PutMapping("/status/{status}")
    @Operation(summary = "修改营业状态")
    public Result<Void> updateStatus(@PathVariable Integer status, @RequestParam Long id) {
        storeService.updateStatus(id, status);
        return Result.success();
    }
}
