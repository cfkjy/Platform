package com.jingshe.studyroom.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 区域新增 / 修改参数
 */
@Data
public class AreaDTO {

    private Long id;

    @NotNull(message = "门店不能为空")
    private Long storeId;

    @NotBlank(message = "区域名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0", message = "单价不能为负数")
    private BigDecimal price;

    private Integer sort;

    private Integer status;
}
