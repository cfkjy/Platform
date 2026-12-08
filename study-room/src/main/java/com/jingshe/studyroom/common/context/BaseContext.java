package com.jingshe.studyroom.common.context;

/**
 * 基于 ThreadLocal 的当前登录用户上下文
 */
public class BaseContext {

    private static final ThreadLocal<Long> CURRENT_ID = new ThreadLocal<>();

    private BaseContext() {
    }

    public static void setCurrentId(Long id) {
        CURRENT_ID.set(id);
    }

    public static Long getCurrentId() {
        return CURRENT_ID.get();
    }

    /**
     * 请求结束时必须清理，避免线程池复用导致的数据串号与内存泄漏
     */
    public static void clear() {
        CURRENT_ID.remove();
    }
}
