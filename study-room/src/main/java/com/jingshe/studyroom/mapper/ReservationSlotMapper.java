package com.jingshe.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingshe.studyroom.entity.ReservationSlot;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

public interface ReservationSlotMapper extends BaseMapper<ReservationSlot> {

    /**
     * 查询某门店某天指定时段区间内已被占用的座位时段
     */
    @Select("SELECT rs.* FROM reservation_slot rs JOIN seat s ON rs.seat_id = s.id " +
            "WHERE s.store_id = #{storeId} AND rs.biz_date = #{bizDate} " +
            "AND rs.slot_index >= #{startSlot} AND rs.slot_index < #{endSlot}")
    List<ReservationSlot> listOccupied(@Param("storeId") Long storeId,
                                       @Param("bizDate") LocalDate bizDate,
                                       @Param("startSlot") Integer startSlot,
                                       @Param("endSlot") Integer endSlot);

    /**
     * 释放预约占用的时段
     */
    @Delete("DELETE FROM reservation_slot WHERE reservation_id = #{reservationId}")
    int deleteByReservationId(@Param("reservationId") Long reservationId);
}
