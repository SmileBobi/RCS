package com.pinai.rcs.sequence.core;

import com.pinai.rcs.sequence.Sequence;
import com.pinai.rcs.sequence.bean.SequenceRange;
import com.pinai.rcs.sequence.config.SequenceProperties;
import com.pinai.rcs.sequence.exception.SequenceException;
import com.pinai.rcs.sequence.repository.SequenceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Component
@Slf4j
public class DefaultSequence implements Sequence {

    @Autowired
    private SequenceRepository sequenceRepository;
    @Autowired
    private SequenceProperties sequenceProperties;

    private final Map<String, SequenceRange> sequenceRangeMap = new ConcurrentHashMap<>();

    private final Map<String, Lock> lockMap = new ConcurrentHashMap<>();

    @Override
    public long nextValue(String name) throws SequenceException {
        long value = -1L;
        Integer step = sequenceProperties.getStep();
        if (step > 1) {
            SequenceRange range = this.sequenceRangeMap.computeIfAbsent(name, this::nextRange);
            value = range.getAndIncrement();
            if (value == -1L) {
                Lock lock = this.getLock(name);
                lock.lock();
                try {
                    range = this.sequenceRangeMap.get(name);
                    for (value = range.getAndIncrement(); value == -1L; value = range.getAndIncrement()) {
                        if (range.isOver()) {
                            range = this.nextRange(name);
                            this.sequenceRangeMap.put(name, range);
                        }
                    }
                } finally {
                    lock.unlock();
                }
            }
        } else {
            Lock lock = this.getLock(name);
            lock.lock();
            try {
                value = this.nextDbValue(name);
            } finally {
                lock.unlock();
            }
        }
        if (value < 0L) {
            throw new SequenceException("Sequence value overflow, value = " + value);
        } else {
            return value;
        }
    }

    protected SequenceRange nextRange(String name) {
        for (int i = 0; i < sequenceProperties.getRetryTimes(); i++) {
            Long currentValue = this.getCurrentValue(name);
            Long newValue = currentValue + sequenceProperties.getStep();
            boolean success = this.sequenceRepository.updateCurrentValue(name, currentValue, newValue);
            if (success) {
                return new SequenceRange(currentValue + 1L, newValue);
            }
            try {
                Thread.sleep(1L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        throw new SequenceException("Retried too many times, retryTimes = " + sequenceProperties.getRetryTimes());
    }

    protected Long nextDbValue(String name) {
        for (int i = 0; i < sequenceProperties.getRetryTimes(); i++) {
            Long currentValue = this.getCurrentValue(name);
            Long newValue = currentValue + 1L;
            boolean success = this.sequenceRepository.updateCurrentValue(name, currentValue, newValue);
            if (success) {
                return newValue;
            }
            try {
                Thread.sleep(1L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        throw new SequenceException("Retried too many times, retryTimes = " + sequenceProperties.getRetryTimes());
    }

    protected Long getCurrentValue(String name) {
        Long currentValue = null;
        try {
            currentValue = this.sequenceRepository.selectCurrentValue(name);
        } catch (Exception e) {
            log.warn("ex with sequenceRepository.selectCurrentValue. cause: {}", e.getMessage());
        }
        if (currentValue == null) {
            Lock lock = this.getLock(name);
            lock.lock();
            try {
                this.sequenceRepository.insert(name);
                currentValue = 0L;
            } catch (DuplicateKeyException e) {
                currentValue = this.sequenceRepository.selectCurrentValue(name);
            } catch (Exception e) {
                throw new SequenceException("fail to insert initial value for sequence" + name, e);
            } finally {
                lock.unlock();
            }
        }
        String message;
        if (currentValue < 0L) {
            message = "Sequence value for name(" + name + ") cannot be less than zero, value = " + currentValue + ", please check table shard_sequence";
            throw new SequenceException(message);
        } else if (currentValue > 9223372036853775807L) {
            message = "Sequence value for name(" + name + ") overflow, value = " + currentValue + ", please check table shard_sequence";
            throw new SequenceException(message);
        } else {
            return currentValue;
        }
    }

    protected Lock getLock(String name) {
        Lock lock = this.lockMap.get(name);
        if (lock == null) {
            Lock newLock = new ReentrantLock();
            lock = this.lockMap.putIfAbsent(name, newLock);
            if (lock == null) {
                lock = newLock;
            }
        }
        return lock;
    }
}
