package com.jingshe.studyroom.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 座位变更事件发布器：事务提交后再广播，避免客户端刷新时读不到最新数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatEventPublisher {

    private final ObjectMapper objectMapper;

    public void publishSeatChanged(Long storeId, Long seatId) {
        publish(storeId, seatId, null, null, null, null);
    }

    public void publishSeatChanged(Long storeId, Long seatId, LocalDate bizDate,
                                   Integer slotStart, Integer slotEnd, Boolean occupied) {
        publish(storeId, seatId, bizDate, slotStart, slotEnd, occupied);
    }

    private void publish(Long storeId, Long seatId, LocalDate bizDate,
                         Integer slotStart, Integer slotEnd, Boolean occupied) {
        if (storeId == null) {
            return;
        }
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("type", "SEAT_CHANGED");
        message.put("storeId", storeId);
        if (seatId != null) {
            message.put("seatId", seatId);
        }
        if (bizDate != null) {
            message.put("bizDate", bizDate.toString());
        }
        if (slotStart != null) {
            message.put("slotStart", slotStart);
        }
        if (slotEnd != null) {
            message.put("slotEnd", slotEnd);
        }
        if (occupied != null) {
            message.put("occupied", occupied);
        }

        final String json;
        try {
            json = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.warn("座位事件序列化失败", e);
            return;
        }

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        SeatWebSocketServer.sendToStore(storeId, json);
                    } catch (Exception e) {
                        // 推送失败不能影响已提交的业务事务
                        log.warn("座位事件推送失败：{}", e.getMessage());
                    }
                }
            });
        } else {
            SeatWebSocketServer.sendToStore(storeId, json);
        }
    }
}
