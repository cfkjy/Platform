package com.jingshe.studyroom.service;

import com.jingshe.studyroom.common.result.PageResult;
import com.jingshe.studyroom.dto.ReservationCreateDTO;
import com.jingshe.studyroom.vo.ReservationSubmitVO;
import com.jingshe.studyroom.vo.ReservationVO;

import java.time.LocalDate;

public interface ReservationService {

    ReservationSubmitVO create(ReservationCreateDTO dto);

    void pay(Long id, Integer payMethod);

    void cancel(Long id, String reason);

    PageResult<ReservationVO> pageForUser(int page, int pageSize, Integer status);

    PageResult<ReservationVO> pageForAdmin(int page, int pageSize, Long storeId, Integer status, LocalDate bizDate);

    ReservationVO detailForUser(Long id);

    ReservationVO detailForAdmin(Long id);

    void verify(String verifyCode);

    void autoCancelTimeout(Long id);

    int completeExpired();
}
