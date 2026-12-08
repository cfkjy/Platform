package com.jingshe.studyroom.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录参数（微信 code）
 */
@Data
public class UserLoginDTO {

    @NotBlank(message = "登录凭证不能为空")
    private String code;
}
