package com.technonext.ridesharing.biddingservice.util;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * TSID (Time-Sorted ID) Generator following Singleton pattern.
 * <p>
 * Singleton is intentionally used here because:
 * 1. Maintains global counter state for ID uniqueness
 * 2. Used in JPA @PrePersist callbacks where DI isn't available
 * 3. High-frequency operation requiring performance optimization
 * 4. Algorithm requires single instance to prevent duplicate IDs
 * <p>
 * Alternative patterns (Factory, DI) would break uniqueness guarantees
 * or create performance overhead in this specific use case.
 */
@SuppressWarnings("java:S6548") // Singleton justified for TSID generation
public final class TsidGenerator {

    private static final TsidGenerator INSTANCE = new TsidGenerator();

    public static TsidGenerator getInstance() {
        return INSTANCE;
    }

    private static final long CUSTOM_EPOCH = 1577836800000L; // Jan 1, 2020
    private static final int NODE_BITS = 10;
    private static final int COUNTER_BITS = 12;

    private static final long MAX_NODE_ID = (1L << NODE_BITS) - 1;
    private static final long MAX_COUNTER = (1L << COUNTER_BITS) - 1;

    private final long nodeId;
    private final AtomicLong lastState = new AtomicLong(0L);

    private TsidGenerator() {
        this.nodeId = resolveNodeId();
    }

    public String generate() {
        long now = System.currentTimeMillis() - CUSTOM_EPOCH;

        while (true) {
            long last = lastState.get();
            long lastTime = last >>> COUNTER_BITS;
            long lastCount = last & MAX_COUNTER;

            if (now > lastTime) {
                long newState = now << COUNTER_BITS;
                if (lastState.compareAndSet(last, newState)) {
                    return String.valueOf(combineParts(now, 0));
                }
            } else if (lastCount < MAX_COUNTER) {
                long newState = (lastTime << COUNTER_BITS) | (lastCount + 1);
                if (lastState.compareAndSet(last, newState)) {
                    return String.valueOf(combineParts(lastTime, lastCount + 1));
                }
            } else {
                now = waitNextMillis(lastTime);
            }
        }
    }

    private long combineParts(long timestamp, long counter) {
        return (timestamp << (NODE_BITS + COUNTER_BITS)) |
            (nodeId << COUNTER_BITS) |
            counter;
    }

    private long waitNextMillis(long lastTimestamp) {
        long now;
        do {
            now = System.currentTimeMillis() - CUSTOM_EPOCH;
        } while (now <= lastTimestamp);
        return now;
    }

    private long resolveNodeId() {
        try {
            String env = System.getenv("TSID_NODE_ID");
            if (env != null) {
                long parsed = Long.parseLong(env);
                if (parsed >= 0 && parsed <= MAX_NODE_ID) return parsed;
            }
        } catch (Exception ignored) {}

        return ThreadLocalRandom.current().nextLong(0, MAX_NODE_ID + 1);
    }
}
