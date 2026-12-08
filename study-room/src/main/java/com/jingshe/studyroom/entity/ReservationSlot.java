package com.jingshe.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 预约时段明细，唯一索引 (seat_id, biz_date, slot_index) 用于防超卖
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("reservation_slot")
public class ReservationSlot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;

    private Long seatId;

    private LocalDate bizDate;

    private Integer slotIndex;
}
