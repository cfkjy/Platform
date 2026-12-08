package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.entity.CardRecord;
import com.jingshe.studyroom.entity.MemberCard;
import com.jingshe.studyroom.mapper.CardRecordMapper;
import com.jingshe.studyroom.mapper.MemberCardMapper;
import com.jingshe.studyroom.service.MemberCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MemberCardServiceImpl implements MemberCardService {

    private final MemberCardMapper memberCardMapper;
    private final CardRecordMapper cardRecordMapper;

    @Override
    public MemberCard getByUserId(Long userId) {
        return memberCardMapper.selectOne(new LambdaQueryWrapper<MemberCard>()
                .eq(MemberCard::getUserId, userId)
                .last("limit 1"));
    }

    @Override
    public void deductCount(Long userId, Long reservationId) {
        MemberCard card = getByUserId(userId);
        if (card == null) {
            throw new BusinessException("未开通会员次卡");
        }
        if (card.getStatus() == null || card.getStatus() != BizConstant.CARD_STATUS_NORMAL) {
            throw new BusinessException("会员卡不可用");
        }
        if (card.getExpireTime() != null && card.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("会员卡已过期");
        }
        if (card.getRemainCount() == null || card.getRemainCount() <= 0) {
            throw new BusinessException("次卡次数不足");
        }

        // 条件更新防止并发超扣
        int updated = memberCardMapper.deductCount(card.getId());
        if (updated == 0) {
            throw new BusinessException("次卡次数不足");
        }

        cardRecordMapper.insert(CardRecord.builder()
                .cardId(card.getId())
                .userId(userId)
                .type(BizConstant.CARD_RECORD_DEDUCT)
                .changeCount(-1)
                .changeAmount(BigDecimal.ZERO)
                .reservationId(reservationId)
                .remark("预约扣次")
                .build());
    }

    @Override
    public void refundCount(Long userId, Long reservationId) {
        MemberCard card = getByUserId(userId);
        if (card == null) {
            return;
        }
        memberCardMapper.refundCount(card.getId());
        cardRecordMapper.insert(CardRecord.builder()
                .cardId(card.getId())
                .userId(userId)
                .type(BizConstant.CARD_RECORD_REFUND)
                .changeCount(1)
                .changeAmount(BigDecimal.ZERO)
                .reservationId(reservationId)
                .remark("取消预约退还")
                .build());
    }

    @Override
    public void issue(Long userId, Integer type, Integer count, BigDecimal balance) {
        if (getByUserId(userId) != null) {
            throw new BusinessException("该用户已有会员卡");
        }
        MemberCard card = MemberCard.builder()
                .userId(userId)
                .cardNo("C" + System.currentTimeMillis())
                .type(type == null ? BizConstant.CARD_TYPE_COUNT : type)
                .remainCount(count == null ? 0 : count)
                .balance(balance == null ? BigDecimal.ZERO : balance)
                .status(BizConstant.CARD_STATUS_NORMAL)
                .expireTime(LocalDateTime.now().plusYears(1))
                .build();
        memberCardMapper.insert(card);
    }
}
