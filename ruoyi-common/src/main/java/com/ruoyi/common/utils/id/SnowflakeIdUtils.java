package com.ruoyi.common.utils.id;

/**
 * Snowflake ID utility for business primary keys.
 */
public final class SnowflakeIdUtils {
    private static final SnowflakeIdWorker WORKER = new SnowflakeIdWorker(1L, 1L);

    private SnowflakeIdUtils() {}

    public static long nextId() {
        return WORKER.nextId();
    }
}
