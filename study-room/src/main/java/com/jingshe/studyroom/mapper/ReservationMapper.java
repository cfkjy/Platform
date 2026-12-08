package com.jingshe.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingshe.studyroom.dto.DailyStatDTO;
import com.jingshe.studyroom.entity.Reservation;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

public interface ReservationMapper extends BaseMapper<Reservation> {

    /**
     * 按天聚合营业数据
     */
    @Select("SELECT biz_date AS stat_date, COUNT(*) AS order_count, " +
            "COALESCE(SUM(CASE WHEN pay_status = 1 THEN amount ELSE 0 END), 0) AS turnover, " +
            "SUM(CASE WHEN pay_status = 1 THEN 1 ELSE 0 END) AS valid_count " +
            "FROM reservation WHERE store_id = #{storeId} AND biz_date BETWEEN #{begin} AND #{end} " +
            "GROUP BY biz_date ORDER BY biz_date")
    List<DailyStatDTO> listDailyStats(@Param("storeId") Long storeId,
                                      @Param("begin") LocalDate begin,
                                      @Param("end") LocalDate end);


    /**
     * 条件更新状态：只有当前状态等于 expectStatus 时才更新，保证并发下的幂等
     */
    @Update("UPDATE reservation SET status = #{status}, cancel_reason = #{reason}, cancel_time = NOW() " +
            "WHERE id = #{id} AND status = #{expectStatus}")
    int updateStatusIfMatch(@Param("id") Long id,
                            @Param("expectStatus") Integer expectStatus,
                            @Param("status") Integer status,
                            @Param("reason") String reason);

    /**
     * 支付成功：仅当待支付状态时更新
     */
    @Update("UPDATE reservation SET status = 1, pay_status = 1, pay_method = #{payMethod} " +
            "WHERE id = #{id} AND status = 0")
    int markPaid(@Param("id") Long id, @Param("payMethod") Integer payMethod);

    /**
     * 核销：仅当已预约状态时更新
     */
    @Update("UPDATE reservation SET status = 2, verify_time = NOW() WHERE id = #{id} AND status = 1")
    int markInUse(@Param("id") Long id);

    /**
     * 批量完成已结束的预约
     */
    @Update("UPDATE reservation SET status = 3 WHERE status IN (1, 2) AND end_time < NOW()")
    int completeExpired();
}
