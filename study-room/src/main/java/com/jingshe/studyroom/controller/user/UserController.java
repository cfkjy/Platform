package com.jingshe.studyroom.controller.user;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.UserLoginDTO;
import com.jingshe.studyroom.service.UserService;
import com.jingshe.studyroom.vo.UserLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/user")
@RequiredArgsConstructor
@Tag(name = "用户端-登录")
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "微信登录")
    public Result<UserLoginVO> login(@RequestBody @Valid UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }
}
