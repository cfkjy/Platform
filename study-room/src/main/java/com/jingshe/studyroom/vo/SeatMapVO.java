package com.jingshe.studyroom.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 座位图条目
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatMapVO {

    private Long id;

    private String seatNo;

    private Long areaId;

    private String areaName;

    private Integer rowNo;

    private Integer colNo;

    private BigDecimal price;

    /** 0停用 1可预约 2已占用 */
    private Integer status;
}
