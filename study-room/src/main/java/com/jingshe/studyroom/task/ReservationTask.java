package com.jingshe.studyroom.task;

import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 预约相关定时任务
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationTask {

    private final StringRedisTemplate stringRedisTemplate;
    private final ReservationService reservationService;

    /**
     * 每分钟扫描 Redis ZSet，取消超时未支付的预约并释放座位
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutReservation() {
        long now = System.currentTimeMillis();
        Set<String> ids;
        try {
            ids = stringRedisTemplate.opsForZSet()
                    .rangeByScore(BizConstant.RESERVATION_TIMEOUT_ZSET, 0, now, 0, 100);
        } catch (Exception e) {
            log.error("读取预约超时队列失败", e);
            return;
        }
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (String id : ids) {
            try {
                reservationService.autoCancelTimeout(Long.valueOf(id));
            } catch (Exception e) {
                log.error("处理超时预约 {} 失败", id, e);
            } finally {
                stringRedisTemplate.opsForZSet().remove(BizConstant.RESERVATION_TIMEOUT_ZSET, id);
            }
        }
    }

    /**
     * 每 5 分钟把已结束的预约置为已完成
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void processCompletedReservation() {
        try {
            int count = reservationService.completeExpired();
            if (count > 0) {
                log.info("自动完成 {} 条已结束的预约", count);
            }
        } catch (Exception e) {
            log.error("自动完成预约任务失败", e);
        }
    }
}
