package org.sqa.simplyrugby.util;

import org.springframework.stereotype.Component;

/**
 * Snowflake Algorithm ID Generator
 */
@Component
public class SnowflakeIdGenerator {
    // Start timestamp (2024-01-01 00:00:00)
    private static final long START_TIMESTAMP = 1704038400000L;
    
    // Number of bits for worker ID
    private static final long WORKER_ID_BITS = 5L;
    // Number of bits for datacenter ID
    private static final long DATACENTER_ID_BITS = 5L;
    // Number of bits for sequence
    private static final long SEQUENCE_BITS = 12L;
    
    // Maximum worker ID
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    // Maximum datacenter ID
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    // Maximum sequence number
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);
    
    // Left shift bits for worker ID
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    // Left shift bits for datacenter ID
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    // Left shift bits for timestamp
    private static final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;
    
    private final long workerId;
    private final long datacenterId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;
    
    public SnowflakeIdGenerator() {
        // For simplicity, use fixed workerId and datacenterId
        this.workerId = 1;
        this.datacenterId = 1;
        
        if (workerId > MAX_WORKER_ID || workerId < 0) {
            throw new IllegalArgumentException("Worker ID can't be greater than " + MAX_WORKER_ID + " or less than 0");
        }
        if (datacenterId > MAX_DATACENTER_ID || datacenterId < 0) {
            throw new IllegalArgumentException("Datacenter ID can't be greater than " + MAX_DATACENTER_ID + " or less than 0");
        }
    }
    
    /**
     * Generate 20-digit Snowflake Algorithm ID
     */
    public synchronized String nextId() {
        long timestamp = timeGen();
        
        if (timestamp < lastTimestamp) {
            throw new RuntimeException("Clock moved backwards. Refusing to generate id");
        }
        
        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0) {
                timestamp = tilNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }
        
        lastTimestamp = timestamp;
        
        long id = ((timestamp - START_TIMESTAMP) << TIMESTAMP_LEFT_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
        
        // Convert to 20-digit string
        return String.format("%020d", id);
    }
    
    private long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }
    
    private long timeGen() {
        return System.currentTimeMillis();
    }
} 