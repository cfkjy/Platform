package com.jingshe.studyroom.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 创建预约参数
 */
@Data
public class ReservationCreateDTO {

    @NotNull(message = "座位不能为空")
    private Long seatId;

    @NotNull(message = "预约日期不能为空")
    private LocalDate bizDate;

    /** 起始时段，0~47，每段 30 分钟 */
    @NotNull(message = "开始时段不能为空")
    @Min(value = 0, message = "开始时段不合法")
    @Max(value = 47, message = "开始时段不合法")
    private Integer slotStart;

    /** 结束时段，1~48，左闭右开 */
    @NotNull(message = "结束时段不能为空")
    @Min(value = 1, message = "结束时段不合法")
    @Max(value = 48, message = "结束时段不合法")
    private Integer slotEnd;
}
