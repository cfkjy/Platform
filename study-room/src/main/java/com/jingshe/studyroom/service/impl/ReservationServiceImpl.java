package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.constant.MessageConstant;
import com.jingshe.studyroom.common.context.BaseContext;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.common.result.PageResult;
import com.jingshe.studyroom.dto.ReservationCreateDTO;
import com.jingshe.studyroom.entity.Area;
import com.jingshe.studyroom.entity.Payment;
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
import com.jingshe.studyroom.service.MemberCardService;
import com.jingshe.studyroom.service.ReservationService;
import com.jingshe.studyroom.util.RedisLockUtil;
import com.jingshe.studyroom.vo.ReservationSubmitVO;
import com.jingshe.studyroom.vo.ReservationVO;
import com.jingshe.studyroom.websocket.SeatEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper reservationSlotMapper;
    private final SeatMapper seatMapper;
    private final AreaMapper areaMapper;
    private final StoreMapper storeMapper;
    private final PaymentMapper paymentMapper;
    private final VerifyRecordMapper verifyRecordMapper;
    private final MemberCardService memberCardService;
    private final RedisLockUtil redisLockUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final SeatEventPublisher seatEventPublisher;

    /**
     * 创建预约：
     * 1. Redis 锁做前置快速失败，减少无效请求
     * 2. reservation_slot 表的唯一索引做最终正确性兜底，并发下同一座位同一时段只会成功一单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReservationSubmitVO create(ReservationCreateDTO dto) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new BusinessException(MessageConstant.UNAUTHORIZED);
        }

        Seat seat = seatMapper.selectById(dto.getSeatId());
        if (seat == null || seat.getStatus() == null || seat.getStatus() != BizConstant.SEAT_ENABLED) {
            throw new BusinessException("座位不存在或已停用");
        }
        Store store = storeMapper.selectById(seat.getStoreId());
        if (store == null || store.getStatus() == null || store.getStatus() != BizConstant.STORE_OPEN) {
            throw new BusinessException("门店未营业");
        }
        Area area = areaMapper.selectById(seat.getAreaId());
        if (area == null) {
            throw new BusinessException("区域不存在");
        }

        LocalDate bizDate = dto.getBizDate();
        LocalDate today = LocalDate.now();
        if (bizDate.isBefore(today) || bizDate.isAfter(today.plusDays(BizConstant.MAX_RESERVE_DAYS))) {
            throw new BusinessException("仅支持预约未来 " + BizConstant.MAX_RESERVE_DAYS + " 天内的座位");
        }

        int start = dto.getSlotStart();
        int end = dto.getSlotEnd();
        if (start >= end || end - start > BizConstant.MAX_RESERVE_SLOTS) {
            throw new BusinessException("单次预约时长需在 0.5 ~ 4 小时之间");
        }
        int openSlot = store.getOpenTime() == null ? 0 : timeToSlot(store.getOpenTime());
        int closeSlot = store.getCloseTime() == null
                ? BizConstant.SLOTS_PER_DAY : timeToSlot(store.getCloseTime());
        if (start < openSlot || end > closeSlot) {
            throw new BusinessException("预约时段超出营业时间");
        }

        BigDecimal hours = BigDecimal.valueOf(end - start).multiply(new BigDecimal("0.5"));
        BigDecimal amount = area.getPrice().multiply(hours);

        String lockKey = BizConstant.LOCK_RESERVATION + seat.getId() + ":" + bizDate;
        String lockValue = UUID.randomUUID().toString();
        if (!redisLockUtil.tryLock(lockKey, lockValue, 5)) {
            throw new BusinessException("座位正在被预约，请稍后重试");
        }
        try {
            Reservation reservation = Reservation.builder()
                    .reservationNo(generateNo("R"))
                    .userId(userId)
                    .storeId(seat.getStoreId())
                    .seatId(seat.getId())
                    .areaId(seat.getAreaId())
                    .bizDate(bizDate)
                    .startTime(LocalDateTime.of(bizDate, slotToTime(start)))
                    .endTime(LocalDateTime.of(bizDate, slotToTime(end)))
                    .slotStart(start)
                    .slotEnd(end)
                    .amount(amount)
                    .status(BizConstant.RESERVATION_PENDING_PAYMENT)
                    .payStatus(BizConstant.PAY_UNPAID)
                    .verifyCode(generateNo("V"))
                    .build();
            reservationMapper.insert(reservation);

            try {
                for (int i = start; i < end; i++) {
                    reservationSlotMapper.insert(ReservationSlot.builder()
                            .reservationId(reservation.getId())
                            .seatId(seat.getId())
                            .bizDate(bizDate)
                            .slotIndex(i)
                            .build());
                }
            } catch (DuplicateKeyException e) {
                throw new BusinessException("该座位在所选时段已被预约");
            }

            long expireAt = System.currentTimeMillis() + BizConstant.PAY_TIMEOUT_MINUTES * 60_000L;
            stringRedisTemplate.opsForZSet().add(BizConstant.RESERVATION_TIMEOUT_ZSET,
                    String.valueOf(reservation.getId()), expireAt);

            // 事务提交后再推送，客户端收到后重新拉取座位图
            seatEventPublisher.publishSeatChanged(seat.getStoreId(), seat.getId(),
                    bizDate, start, end, true);

            return ReservationSubmitVO.builder()
                    .id(reservation.getId())
                    .reservationNo(reservation.getReservationNo())
                    .amount(amount)
                    .expireTime(LocalDateTime.now().plusMinutes(BizConstant.PAY_TIMEOUT_MINUTES))
                    .verifyCode(reservation.getVerifyCode())
                    .build();
        } finally {
            redisLockUtil.unlock(lockKey, lockValue);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long id, Integer payMethod) {
        Long userId = BaseContext.getCurrentId();
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            throw new BusinessException("预约不存在");
        }
        if (reservation.getStatus() != BizConstant.RESERVATION_PENDING_PAYMENT) {
            throw new BusinessException("当前状态不可支付");
        }

        int method = payMethod == null ? BizConstant.PAY_METHOD_WECHAT : payMethod;
        if (method == BizConstant.PAY_METHOD_CARD) {
            memberCardService.deductCount(userId, id);
        }

        // 条件更新：只有待支付状态才能置为已支付，避免重复支付
        int updated = reservationMapper.markPaid(id, method);
        if (updated == 0) {
            throw new BusinessException("订单已处理，请勿重复支付");
        }

        paymentMapper.insert(Payment.builder()
                .paymentNo(generateNo("P"))
                .reservationId(id)
                .userId(userId)
                .amount(reservation.getAmount())
                .status(BizConstant.PAY_PAID)
                .payTime(LocalDateTime.now())
                .build());

        stringRedisTemplate.opsForZSet().remove(BizConstant.RESERVATION_TIMEOUT_ZSET, String.valueOf(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        Long userId = BaseContext.getCurrentId();
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            throw new BusinessException("预约不存在");
        }

        String cancelReason = StringUtils.hasText(reason) ? reason : "用户取消";
        if (reservation.getStatus() == BizConstant.RESERVATION_PENDING_PAYMENT) {
            int updated = reservationMapper.updateStatusIfMatch(id,
                    BizConstant.RESERVATION_PENDING_PAYMENT,
                    BizConstant.RESERVATION_CANCELLED, cancelReason);
            if (updated == 0) {
                throw new BusinessException("订单状态已变更");
            }
        } else if (reservation.getStatus() == BizConstant.RESERVATION_RESERVED) {
            if (reservation.getStartTime().minusHours(BizConstant.CANCEL_BEFORE_HOURS)
                    .isBefore(LocalDateTime.now())) {
                throw new BusinessException("开始前 " + BizConstant.CANCEL_BEFORE_HOURS + " 小时内不可取消");
            }
            int updated = reservationMapper.updateStatusIfMatch(id,
                    BizConstant.RESERVATION_RESERVED,
                    BizConstant.RESERVATION_CANCELLED, cancelReason);
            if (updated == 0) {
                throw new BusinessException("订单状态已变更");
            }
            if (reservation.getPayMethod() != null
                    && reservation.getPayMethod() == BizConstant.PAY_METHOD_CARD) {
                memberCardService.refundCount(userId, id);
            }
        } else {
            throw new BusinessException("当前状态不可取消");
        }

        reservationSlotMapper.deleteByReservationId(id);
        stringRedisTemplate.opsForZSet().remove(BizConstant.RESERVATION_TIMEOUT_ZSET, String.valueOf(id));
        seatEventPublisher.publishSeatChanged(reservation.getStoreId(), reservation.getSeatId(),
                reservation.getBizDate(), reservation.getSlotStart(), reservation.getSlotEnd(), false);
    }

    @Override
    public PageResult<ReservationVO> pageForUser(int page, int pageSize, Integer status) {
        Long userId = BaseContext.getCurrentId();
        Page<Reservation> p = new Page<>(page, pageSize);
        Page<Reservation> result = reservationMapper.selectPage(p,
                new LambdaQueryWrapper<Reservation>()
                        .eq(Reservation::getUserId, userId)
                        .eq(status != null, Reservation::getStatus, status)
                        .orderByDesc(Reservation::getId));
        return new PageResult<>(result.getTotal(),
                result.getRecords().stream().map(this::toVO).toList());
    }

    @Override
    public PageResult<ReservationVO> pageForAdmin(int page, int pageSize, Long storeId,
                                                  Integer status, LocalDate bizDate) {
        Page<Reservation> p = new Page<>(page, pageSize);
        Page<Reservation> result = reservationMapper.selectPage(p,
                new LambdaQueryWrapper<Reservation>()
                        .eq(storeId != null, Reservation::getStoreId, storeId)
                        .eq(status != null, Reservation::getStatus, status)
                        .eq(bizDate != null, Reservation::getBizDate, bizDate)
                        .orderByDesc(Reservation::getId));
        return new PageResult<>(result.getTotal(),
                result.getRecords().stream().map(this::toVO).toList());
    }

    @Override
    public ReservationVO detailForUser(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        if (!reservation.getUserId().equals(BaseContext.getCurrentId())) {
            throw new BusinessException("无权查看该预约");
        }
        return toVO(reservation);
    }

    @Override
    public ReservationVO detailForAdmin(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        return toVO(reservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verify(String verifyCode) {
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getVerifyCode, verifyCode)
                .last("limit 1"));
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        if (reservation.getStatus() == BizConstant.RESERVATION_IN_USE) {
            throw new BusinessException("该预约已核销");
        }
        if (reservation.getStatus() != BizConstant.RESERVATION_RESERVED) {
            throw new BusinessException("预约状态不允许核销");
        }

        int updated = reservationMapper.markInUse(reservation.getId());
        if (updated == 0) {
            throw new BusinessException("核销失败，请重试");
        }
        verifyRecordMapper.insert(VerifyRecord.builder()
                .reservationId(reservation.getId())
                .employeeId(BaseContext.getCurrentId())
                .verifyTime(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelTimeout(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null || reservation.getStatus() != BizConstant.RESERVATION_PENDING_PAYMENT) {
            return;
        }
        int updated = reservationMapper.updateStatusIfMatch(id,
                BizConstant.RESERVATION_PENDING_PAYMENT,
                BizConstant.RESERVATION_EXPIRED, "超时未支付，自动取消");
        if (updated == 0) {
            return;
        }
        reservationSlotMapper.deleteByReservationId(id);
        seatEventPublisher.publishSeatChanged(reservation.getStoreId(), reservation.getSeatId(),
                reservation.getBizDate(), reservation.getSlotStart(), reservation.getSlotEnd(), false);
        log.info("预约 {} 超时未支付，已自动取消并释放座位", id);
    }

    @Override
    public int completeExpired() {
        return reservationMapper.completeExpired();
    }

    private ReservationVO toVO(Reservation reservation) {
        Seat seat = seatMapper.selectById(reservation.getSeatId());
        Area area = areaMapper.selectById(reservation.getAreaId());
        Store store = storeMapper.selectById(reservation.getStoreId());
        return ReservationVO.builder()
                .id(reservation.getId())
                .reservationNo(reservation.getReservationNo())
                .seatId(reservation.getSeatId())
                .seatNo(seat == null ? null : seat.getSeatNo())
                .areaName(area == null ? null : area.getName())
                .storeName(store == null ? null : store.getName())
                .bizDate(reservation.getBizDate())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .amount(reservation.getAmount())
                .status(reservation.getStatus())
                .payStatus(reservation.getPayStatus())
                .verifyCode(reservation.getVerifyCode())
                .createTime(reservation.getCreateTime())
                .build();
    }

    private int timeToSlot(LocalTime time) {
        return (time.getHour() * 60 + time.getMinute()) / BizConstant.SLOT_MINUTES;
    }

    private LocalTime slotToTime(int slot) {
        return LocalTime.MIDNIGHT.plusMinutes((long) slot * BizConstant.SLOT_MINUTES);
    }

    private String generateNo(String prefix) {
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        return prefix + System.currentTimeMillis() + random;
    }
}
