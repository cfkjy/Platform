package com.jingshe.studyroom.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建预约结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationSubmitVO {

    private Long id;

    private String reservationNo;

    private BigDecimal amount;

    /** 支付截止时间 */
    private LocalDateTime expireTime;

    private String verifyCode;
}
