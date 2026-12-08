package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.service.MemberCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/member-card")
@RequiredArgsConstructor
@Tag(name = "管理端-会员卡")
public class MemberCardController {

    private final MemberCardService memberCardService;

    @PostMapping("/issue")
    @Operation(summary = "发放会员卡")
    public Result<Void> issue(@RequestParam Long userId,
                              @RequestParam(defaultValue = "1") Integer type,
                              @RequestParam(defaultValue = "10") Integer count) {
        memberCardService.issue(userId, type, count, null);
        return Result.success();
    }
}
