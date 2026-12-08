package com.jingshe.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingshe.studyroom.entity.MemberCard;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface MemberCardMapper extends BaseMapper<MemberCard> {

    /**
     * 条件扣减：次数大于 0 才扣，返回影响行数用于判断是否扣减成功
     */
    @Update("UPDATE member_card SET remain_count = remain_count - 1 " +
            "WHERE id = #{id} AND remain_count > 0 AND status = 1")
    int deductCount(@Param("id") Long id);

    /**
     * 取消预约时退还次数
     */
    @Update("UPDATE member_card SET remain_count = remain_count + 1 WHERE id = #{id}")
    int refundCount(@Param("id") Long id);
}
