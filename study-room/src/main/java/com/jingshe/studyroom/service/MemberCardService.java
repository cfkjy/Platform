package com.jingshe.studyroom.service;

import com.jingshe.studyroom.entity.MemberCard;

import java.math.BigDecimal;

public interface MemberCardService {

    MemberCard getByUserId(Long userId);

    void deductCount(Long userId, Long reservationId);

    void refundCount(Long userId, Long reservationId);

    void issue(Long userId, Integer type, Integer count, BigDecimal balance);
}
