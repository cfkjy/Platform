package com.jingshe.studyroom.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约详情
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationVO {

    private Long id;

    private String reservationNo;

    private Long seatId;

    private String seatNo;

    private String areaName;

    private String storeName;

    private LocalDate bizDate;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private BigDecimal amount;

    private Integer status;

    private Integer payStatus;

    private String verifyCode;

    private LocalDateTime createTime;
}
