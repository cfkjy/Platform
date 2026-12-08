package com.jingshe.studyroom.service;

import com.jingshe.studyroom.dto.SeatBatchCreateDTO;
import com.jingshe.studyroom.entity.Seat;
import com.jingshe.studyroom.vo.SeatMapVO;

import java.time.LocalDate;
import java.util.List;

public interface SeatService {

    List<Seat> list(Long storeId, Long areaId);

    int batchCreate(SeatBatchCreateDTO dto);

    void updateStatus(Long id, Integer status);

    void delete(Long id);

    List<SeatMapVO> seatMap(Long storeId, LocalDate bizDate, Integer startSlot, Integer endSlot);
}
