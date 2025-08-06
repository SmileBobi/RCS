package com.pinai.rcs.sequence.bean;

import lombok.Getter;

import java.util.concurrent.atomic.AtomicLong;

public class SequenceRange {

    @Getter
    private final long min;
    @Getter
    private final long max;

    private final AtomicLong current;

    @Getter
    private volatile boolean over;

    public SequenceRange(long min, long max) {
        this.min = min;
        this.max = max;
        this.current = new AtomicLong(min);
        this.over = false;
    }

    public long getAndIncrement() {
        long currentValue = this.current.getAndIncrement();
        if (currentValue > this.max) {
            this.over = true;
            return -1L;
        } else {
            return currentValue;
        }
    }
}
