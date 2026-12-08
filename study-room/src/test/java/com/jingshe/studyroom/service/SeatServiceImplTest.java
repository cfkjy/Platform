package com.jingshe.studyroom.service;

import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.SeatBatchCreateDTO;
import com.jingshe.studyroom.entity.Area;
import com.jingshe.studyroom.entity.ReservationSlot;
import com.jingshe.studyroom.entity.Seat;
import com.jingshe.studyroom.mapper.AreaMapper;
import com.jingshe.studyroom.mapper.ReservationSlotMapper;
import com.jingshe.studyroom.mapper.SeatMapper;
import com.jingshe.studyroom.service.impl.SeatServiceImpl;
import com.jingshe.studyroom.vo.SeatMapVO;
import com.jingshe.studyroom.websocket.SeatEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatServiceImplTest {

    @Mock
    private SeatMapper seatMapper;

    @Mock
    private AreaMapper areaMapper;

    @Mock
    private ReservationSlotMapper reservationSlotMapper;

    @Mock
    private SeatEventPublisher seatEventPublisher;

    @InjectMocks
    private SeatServiceImpl seatService;

    @Test
    void seatMapMarksFreeOccupiedAndDisabledSeats() {
        Seat free = seat(1L, "A01", 1);
        Seat occupied = seat(2L, "A02", 1);
        Seat disabled = seat(3L, "A03", 0);
        when(seatMapper.selectList(any())).thenReturn(Arrays.asList(free, occupied, disabled));

        Area area = new Area();
        area.setId(1L);
        area.setName("静音区");
        area.setPrice(new BigDecimal("5.00"));
        when(areaMapper.selectBatchIds(any())).thenReturn(Collections.singletonList(area));

        ReservationSlot slot = new ReservationSlot();
        slot.setSeatId(2L);
        LocalDate date = LocalDate.now().plusDays(1);
        when(reservationSlotMapper.listOccupied(1L, date, 20, 24))
                .thenReturn(Collections.singletonList(slot));

        List<SeatMapVO> result = seatService.seatMap(1L, date, 20, 24);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getStatus()).isEqualTo(BizConstant.SEAT_ENABLED);
        assertThat(result.get(1).getStatus()).isEqualTo(BizConstant.SEAT_OCCUPIED);
        assertThat(result.get(2).getStatus()).isEqualTo(BizConstant.SEAT_DISABLED);
        assertThat(result.get(0).getAreaName()).isEqualTo("静音区");
    }

    @Test
    void batchCreateRejectsAreaFromAnotherStore() {
        Area area = new Area();
        area.setId(2L);
        area.setStoreId(2L);
        when(areaMapper.selectById(2L)).thenReturn(area);

        SeatBatchCreateDTO dto = new SeatBatchCreateDTO();
        dto.setStoreId(1L);
        dto.setAreaId(2L);
        dto.setRows(2);
        dto.setCols(2);
        dto.setPrefix("C");

        assertThatThrownBy(() -> seatService.batchCreate(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("区域不存在");
    }

    private Seat seat(Long id, String seatNo, int status) {
        Seat seat = new Seat();
        seat.setId(id);
        seat.setStoreId(1L);
        seat.setAreaId(1L);
        seat.setSeatNo(seatNo);
        seat.setRowNo(1);
        seat.setColNo(id.intValue());
        seat.setStatus(status);
        return seat;
    }
}
