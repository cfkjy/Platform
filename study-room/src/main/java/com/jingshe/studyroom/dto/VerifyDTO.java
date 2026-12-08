package com.jingshe.studyroom.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 核销参数
 */
@Data
public class VerifyDTO {

    @NotBlank(message = "核销码不能为空")
    private String verifyCode;
}
