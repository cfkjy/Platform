package com.jingshe.studyroom.controller.user;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.entity.Store;
import com.jingshe.studyroom.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/store")
@RequiredArgsConstructor
@Tag(name = "用户端-门店")
public class UserStoreController {

    private final StoreService storeService;

    @GetMapping("/list")
    @Operation(summary = "营业中的门店列表")
    public Result<List<Store>> list() {
        return Result.success(storeService.list(1));
    }

    @GetMapping("/{id}")
    @Operation(summary = "门店详情")
    public Result<Store> detail(@PathVariable Long id) {
        return Result.success(storeService.getById(id));
    }
}
