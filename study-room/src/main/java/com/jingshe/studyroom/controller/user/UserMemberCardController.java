package com.jingshe.studyroom.controller.user;

import com.jingshe.studyroom.common.context.BaseContext;
import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.entity.MemberCard;
import com.jingshe.studyroom.service.MemberCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/member-card")
@RequiredArgsConstructor
@Tag(name = "用户端-会员卡")
public class UserMemberCardController {

    private final MemberCardService memberCardService;

    @GetMapping
    @Operation(summary = "我的会员卡")
    public Result<MemberCard> get() {
        return Result.success(memberCardService.getByUserId(BaseContext.getCurrentId()));
    }
}
