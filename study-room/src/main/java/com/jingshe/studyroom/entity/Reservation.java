package com.jingshe.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约单
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("reservation")
public class Reservation extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String reservationNo;

    private Long userId;

    private Long storeId;

    private Long seatId;

    private Long areaId;

    private LocalDate bizDate;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer slotStart;

    private Integer slotEnd;

    private BigDecimal amount;

    private Integer status;

    private Integer payStatus;

    private Integer payMethod;

    private String verifyCode;

    private LocalDateTime verifyTime;

    private String cancelReason;

    private LocalDateTime cancelTime;
}
