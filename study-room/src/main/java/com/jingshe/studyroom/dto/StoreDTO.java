package com.jingshe.studyroom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

/**
 * 门店新增 / 修改参数
 */
@Data
public class StoreDTO {

    private Long id;

    @NotBlank(message = "门店名称不能为空")
    private String name;

    @NotBlank(message = "门店地址不能为空")
    private String address;

    private String phone;

    @NotNull(message = "营业开始时间不能为空")
    private LocalTime openTime;

    @NotNull(message = "营业结束时间不能为空")
    private LocalTime closeTime;

    private Integer status;
}
