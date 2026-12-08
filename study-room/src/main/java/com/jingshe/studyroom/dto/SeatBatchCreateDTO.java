package com.jingshe.studyroom.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 批量生成座位参数
 */
@Data
public class SeatBatchCreateDTO {

    @NotNull(message = "门店不能为空")
    private Long storeId;

    @NotNull(message = "区域不能为空")
    private Long areaId;

    @NotNull(message = "行数不能为空")
    @Min(value = 1, message = "行数至少为 1")
    @Max(value = 20, message = "行数最多为 20")
    private Integer rows;

    @NotNull(message = "列数不能为空")
    @Min(value = 1, message = "列数至少为 1")
    @Max(value = 20, message = "列数最多为 20")
    private Integer cols;

    @NotBlank(message = "座位前缀不能为空")
    @Size(max = 8, message = "座位前缀最多 8 个字符")
    private String prefix;
}
