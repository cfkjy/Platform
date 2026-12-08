package com.jingshe.studyroom.common.constant;

/**
 * 业务常量
 */
public class BizConstant {

    private BizConstant() {
    }

    /* ========== 预约状态 ========== */
    public static final int RESERVATION_PENDING_PAYMENT = 0;
    public static final int RESERVATION_RESERVED = 1;
    public static final int RESERVATION_IN_USE = 2;
    public static final int RESERVATION_COMPLETED = 3;
    public static final int RESERVATION_CANCELLED = 4;
    public static final int RESERVATION_EXPIRED = 5;

    /* ========== 支付状态 ========== */
    public static final int PAY_UNPAID = 0;
    public static final int PAY_PAID = 1;
    public static final int PAY_REFUNDED = 2;

    /* ========== 支付方式 ========== */
    public static final int PAY_METHOD_WECHAT = 1;
    public static final int PAY_METHOD_CARD = 2;

    /* ========== 座位 / 门店状态 ========== */
    public static final int SEAT_DISABLED = 0;
    public static final int SEAT_ENABLED = 1;
    public static final int SEAT_OCCUPIED = 2;

    public static final int STORE_CLOSED = 0;
    public static final int STORE_OPEN = 1;

    /* ========== 会员卡 ========== */
    public static final int CARD_TYPE_COUNT = 1;
    public static final int CARD_TYPE_BALANCE = 2;
    public static final int CARD_STATUS_NORMAL = 1;

    public static final int CARD_RECORD_DEDUCT = 1;
    public static final int CARD_RECORD_RECHARGE = 2;
    public static final int CARD_RECORD_REFUND = 3;

    /* ========== 时段规则 ========== */
    /** 每个时段 30 分钟 */
    public static final int SLOT_MINUTES = 30;
    /** 一天 48 个时段 */
    public static final int SLOTS_PER_DAY = 48;
    /** 单次最多预约 8 个时段（4 小时） */
    public static final int MAX_RESERVE_SLOTS = 8;
    /** 最多可提前预约 7 天 */
    public static final int MAX_RESERVE_DAYS = 7;
    /** 待支付超时时间（分钟） */
    public static final int PAY_TIMEOUT_MINUTES = 15;
    /** 开始前多少小时可免费取消 */
    public static final int CANCEL_BEFORE_HOURS = 2;

    /* ========== Redis Key ========== */
    public static final String LOCK_RESERVATION = "lock:reservation:";
    public static final String RESERVATION_TIMEOUT_ZSET = "reservation:timeout";
}
