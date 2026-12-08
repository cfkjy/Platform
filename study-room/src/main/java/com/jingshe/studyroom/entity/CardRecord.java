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

/**
 * 会员卡流水
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("card_record")
public class CardRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cardId;

    private Long userId;

    /** 1扣减 2充值 3退款 */
    private Integer type;

    private Integer changeCount;

    private BigDecimal changeAmount;

    private Long reservationId;

    private String remark;
}
