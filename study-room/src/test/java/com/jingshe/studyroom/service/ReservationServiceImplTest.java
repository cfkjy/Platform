package com.jingshe.studyroom.service;

import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.context.BaseContext;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.ReservationCreateDTO;
import com.jingshe.studyroom.entity.Area;
import com.jingshe.studyroom.entity.Reservation;
import com.jingshe.studyroom.entity.ReservationSlot;
import com.jingshe.studyroom.entity.Seat;
import com.jingshe.studyroom.entity.Store;
import com.jingshe.studyroom.entity.VerifyRecord;
import com.jingshe.studyroom.mapper.AreaMapper;
import com.jingshe.studyroom.mapper.PaymentMapper;
import com.jingshe.studyroom.mapper.ReservationMapper;
import com.jingshe.studyroom.mapper.ReservationSlotMapper;
import com.jingshe.studyroom.mapper.SeatMapper;
import com.jingshe.studyroom.mapper.StoreMapper;
import com.jingshe.studyroom.mapper.VerifyRecordMapper;
import com.jingshe.studyroom.service.impl.ReservationServiceImpl;
import com.jingshe.studyroom.util.RedisLockUtil;
import com.jingshe.studyroom.vo.ReservationSubmitVO;
import com.jingshe.studyroom.websocket.SeatEventPublisher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private ReservationSlotMapper reservationSlotMapper;
    @Mock
    private SeatMapper seatMapper;
    @Mock
    private AreaMapper areaMapper;
    @Mock
    private StoreMapper storeMapper;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private VerifyRecordMapper verifyRecordMapper;
    @Mock
    private MemberCardService memberCardService;
    @Mock
    private RedisLockUtil redisLockUtil;
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ZSetOperations<String, String> zSetOperations;
    @Mock
    private SeatEventPublisher seatEventPublisher;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    @BeforeEach
    void setUp() {
        BaseContext.setCurrentId(1L);
        lenient().when(stringRedisTemplate.opsForZSet()).thenReturn(zSetOperations);
        lenient().when(redisLockUtil.tryLock(anyString(), anyString(), anyLong())).thenReturn(true);
    }

    @AfterEach
    void tearDown() {
        BaseContext.clear();
    }

    @Test
    void createReservationLocksSlotsAndPublishesEvent() {
        ReservationCreateDTO dto = createDTO();
        mockSeatStoreArea();
        doAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setId(100L);
            return 1;
        }).when(reservationMapper).insert(any(Reservation.class));

        ReservationSubmitVO vo = reservationService.create(dto);

        assertThat(vo.getId()).isEqualTo(100L);
        assertThat(vo.getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(vo.getVerifyCode()).isNotBlank();
        verify(reservationSlotMapper, times(4)).insert(any(ReservationSlot.class));
        verify(seatEventPublisher).publishSeatChanged(
                eq(1L), eq(1L), eq(dto.getBizDate()), eq(20), eq(24), eq(true));
        verify(zSetOperations).add(eq(BizConstant.RESERVATION_TIMEOUT_ZSET), eq("100"), anyDouble());
        verify(redisLockUtil).unlock(anyString(), anyString());
    }

    @Test
    void createReservationRejectsOccupiedSlot() {
        ReservationCreateDTO dto = createDTO();
        mockSeatStoreArea();
        doAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setId(100L);
            return 1;
        }).when(reservationMapper).insert(any(Reservation.class));
        when(reservationSlotMapper.insert(any(ReservationSlot.class)))
                .thenThrow(new DuplicateKeyException("uk_seat_date_slot"));

        assertThatThrownBy(() -> reservationService.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已被预约");
        verify(redisLockUtil).unlock(anyString(), anyString());
    }

    @Test
    void cancelPendingReservationReleasesSlots() {
        Reservation reservation = reservation(10L, 0, LocalDateTime.now().plusDays(1));
        when(reservationMapper.selectById(10L)).thenReturn(reservation);
        when(reservationMapper.updateStatusIfMatch(10L, 0, 4, "用户取消")).thenReturn(1);

        reservationService.cancel(10L, null);

        verify(reservationSlotMapper).deleteByReservationId(10L);
        verify(seatEventPublisher).publishSeatChanged(
                1L, 1L, reservation.getBizDate(), 20, 24, false);
        verify(zSetOperations).remove(BizConstant.RESERVATION_TIMEOUT_ZSET, "10");
    }

    @Test
    void cancelPaidReservationRejectedWithinTwoHours() {
        Reservation reservation = reservation(11L, 1, LocalDateTime.now().plusHours(1));
        when(reservationMapper.selectById(11L)).thenReturn(reservation);

        assertThatThrownBy(() -> reservationService.cancel(11L, "临时有事"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("小时内不可取消");
        verify(reservationMapper, never())
                .updateStatusIfMatch(anyLong(), anyInt(), anyInt(), anyString());
    }

    @Test
    void verifyRejectsAlreadyVerifiedReservation() {
        Reservation reservation = reservation(12L, 2, LocalDateTime.now().plusDays(1));
        when(reservationMapper.selectOne(any())).thenReturn(reservation);

        assertThatThrownBy(() -> reservationService.verify("V12"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已核销");
        verify(verifyRecordMapper, never()).insert(any(VerifyRecord.class));
    }

    @Test
    void autoCancelDoesNothingWhenReservationAlreadyPaid() {
        Reservation reservation = reservation(13L, 1, LocalDateTime.now().plusDays(1));
        when(reservationMapper.selectById(13L)).thenReturn(reservation);

        reservationService.autoCancelTimeout(13L);

        verify(reservationMapper, never())
                .updateStatusIfMatch(anyLong(), anyInt(), anyInt(), anyString());
        verify(reservationSlotMapper, never()).deleteByReservationId(anyLong());
    }

    private ReservationCreateDTO createDTO() {
        ReservationCreateDTO dto = new ReservationCreateDTO();
        dto.setSeatId(1L);
        dto.setBizDate(LocalDate.now().plusDays(1));
        dto.setSlotStart(20);
        dto.setSlotEnd(24);
        return dto;
    }

    private void mockSeatStoreArea() {
        Seat seat = new Seat();
        seat.setId(1L);
        seat.setStoreId(1L);
        seat.setAreaId(1L);
        seat.setSeatNo("A01");
        seat.setStatus(BizConstant.SEAT_ENABLED);
        when(seatMapper.selectById(1L)).thenReturn(seat);

        Store store = new Store();
        store.setId(1L);
        store.setStatus(BizConstant.STORE_OPEN);
        store.setOpenTime(LocalTime.of(8, 0));
        store.setCloseTime(LocalTime.of(22, 0));
        when(storeMapper.selectById(1L)).thenReturn(store);

        Area area = new Area();
        area.setId(1L);
        area.setPrice(new BigDecimal("5.00"));
        when(areaMapper.selectById(1L)).thenReturn(area);
    }

    private Reservation reservation(Long id, int status, LocalDateTime start) {
        return Reservation.builder()
                .id(id)
                .userId(1L)
                .storeId(1L)
                .seatId(1L)
                .areaId(1L)
                .bizDate(start.toLocalDate())
                .startTime(start)
                .endTime(start.plusHours(2))
                .slotStart(20)
                .slotEnd(24)
                .amount(new BigDecimal("10.00"))
                .status(status)
                .verifyCode("V" + id)
                .build();
    }
}
