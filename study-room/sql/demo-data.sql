-- 营业趋势演示数据（近 14 天，均为已完成订单）
USE study_room;

DROP PROCEDURE IF EXISTS gen_demo_reservations;
DELIMITER $$
CREATE PROCEDURE gen_demo_reservations()
BEGIN
    DECLARE d INT DEFAULT 0;
    DECLARE i INT DEFAULT 0;
    DECLARE cnt INT DEFAULT 0;
    WHILE d <= 13 DO
        SET i = 0;
        SET cnt = 3 + (d % 3);
        WHILE i < cnt DO
            INSERT INTO reservation (
                reservation_no, user_id, store_id, seat_id, area_id, biz_date,
                start_time, end_time, slot_start, slot_end, amount,
                status, pay_status, pay_method, verify_code, create_time, update_time
            ) VALUES (
                CONCAT('DEMO', d, '_', i),
                1, 1, 1 + (i % 5), 1,
                DATE_SUB(CURDATE(), INTERVAL d DAY),
                DATE_ADD(DATE_SUB(CURDATE(), INTERVAL d DAY), INTERVAL 10 HOUR),
                DATE_ADD(DATE_SUB(CURDATE(), INTERVAL d DAY), INTERVAL 12 HOUR),
                20, 24,
                ROUND(10 + RAND() * 30, 2),
                3, 1, 1,
                CONCAT('DEMO', d, '_', i),
                NOW(), NOW()
            );
            SET i = i + 1;
        END WHILE;
        SET d = d + 1;
    END WHILE;
END$$
DELIMITER ;

CALL gen_demo_reservations();
DROP PROCEDURE gen_demo_reservations;
