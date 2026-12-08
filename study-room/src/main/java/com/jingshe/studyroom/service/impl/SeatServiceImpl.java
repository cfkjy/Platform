package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.SeatBatchCreateDTO;
import com.jingshe.studyroom.entity.Area;
import com.jingshe.studyroom.entity.ReservationSlot;
import com.jingshe.studyroom.entity.Seat;
import com.jingshe.studyroom.mapper.AreaMapper;
import com.jingshe.studyroom.mapper.ReservationSlotMapper;
import com.jingshe.studyroom.mapper.SeatMapper;
import com.jingshe.studyroom.service.SeatService;
import com.jingshe.studyroom.vo.SeatMapVO;
import com.jingshe.studyroom.websocket.SeatEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatMapper seatMapper;
    private final AreaMapper areaMapper;
    private final ReservationSlotMapper reservationSlotMapper;
    private final SeatEventPublisher seatEventPublisher;

    @Override
    public List<Seat> list(Long storeId, Long areaId) {
        return seatMapper.selectList(new LambdaQueryWrapper<Seat>()
                .eq(Seat::getStoreId, storeId)
                .eq(areaId != null, Seat::getAreaId, areaId)
                .orderByAsc(Seat::getAreaId)
                .orderByAsc(Seat::getRowNo)
                .orderByAsc(Seat::getColNo));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchCreate(SeatBatchCreateDTO dto) {
        Area area = areaMapper.selectById(dto.getAreaId());
        if (area == null || !area.getStoreId().equals(dto.getStoreId())) {
            throw new BusinessException("区域不存在或不属于该门店");
        }
        int count = 0;
        for (int r = 1; r <= dto.getRows(); r++) {
            for (int c = 1; c <= dto.getCols(); c++) {
                int index = (r - 1) * dto.getCols() + c;
                Seat seat = Seat.builder()
                        .storeId(dto.getStoreId())
                        .areaId(dto.getAreaId())
                        .seatNo(dto.getPrefix() + String.format("%02d", index))
                        .rowNo(r)
                        .colNo(c)
                        .status(BizConstant.SEAT_ENABLED)
                        .build();
                try {
                    seatMapper.insert(seat);
                    count++;
                } catch (DuplicateKeyException e) {
                    throw new BusinessException("座位 " + seat.getSeatNo() + " 已存在");
                }
            }
        }
        seatEventPublisher.publishSeatChanged(dto.getStoreId(), null);
        return count;
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Seat seat = seatMapper.selectById(id);
        if (seat == null) {
            throw new BusinessException("座位不存在");
        }
        seat.setStatus(status);
        seatMapper.updateById(seat);
        seatEventPublisher.publishSeatChanged(seat.getStoreId(), seat.getId());
    }

    @Override
    public void delete(Long id) {
        Seat seat = seatMapper.selectById(id);
        seatMapper.deleteById(id);
        if (seat != null) {
            seatEventPublisher.publishSeatChanged(seat.getStoreId(), seat.getId());
        }
    }

    @Override
    public List<SeatMapVO> seatMap(Long storeId, LocalDate bizDate, Integer startSlot, Integer endSlot) {
        if (startSlot == null || endSlot == null
                || startSlot < 0 || endSlot > BizConstant.SLOTS_PER_DAY || startSlot >= endSlot) {
            throw new BusinessException("时段参数不合法");
        }
        List<Seat> seats = list(storeId, null);
        if (seats.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> areaIds = seats.stream().map(Seat::getAreaId).distinct().toList();
        Map<Long, Area> areaMap = areaMapper.selectBatchIds(areaIds).stream()
                .collect(Collectors.toMap(Area::getId, area -> area));

        Set<Long> occupiedSeatIds = reservationSlotMapper
                .listOccupied(storeId, bizDate, startSlot, endSlot).stream()
                .map(ReservationSlot::getSeatId)
                .collect(Collectors.toSet());

        return seats.stream().map(seat -> {
            Area area = areaMap.get(seat.getAreaId());
            int status;
            if (seat.getStatus() == null || seat.getStatus() == BizConstant.SEAT_DISABLED) {
                status = BizConstant.SEAT_DISABLED;
            } else if (occupiedSeatIds.contains(seat.getId())) {
                status = BizConstant.SEAT_OCCUPIED;
            } else {
                status = BizConstant.SEAT_ENABLED;
            }
            return SeatMapVO.builder()
                    .id(seat.getId())
                    .seatNo(seat.getSeatNo())
                    .areaId(seat.getAreaId())
                    .areaName(area == null ? null : area.getName())
                    .rowNo(seat.getRowNo())
                    .colNo(seat.getColNo())
                    .price(area == null ? null : area.getPrice())
                    .status(status)
                    .build();
        }).collect(Collectors.toList());
    }
}
