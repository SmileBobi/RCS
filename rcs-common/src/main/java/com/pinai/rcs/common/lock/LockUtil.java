package com.pinai.rcs.common.lock;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.exception.LockFailException;
import com.pinai.rcs.common.processor.TransactionPostProcessor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public interface LockUtil {

    boolean tryLock(String lockKey) ;

    boolean tryLock(long waitTime, String lockKey) ;

    boolean tryLock(long waitTime, long leaseTime, String lockKey) ;

    void unlock(String lockKey);

    <Param> void executeWithLock(String lockKey, Consumer<Param> consumer, Param param);

    <Param> void executeWithLock(long waitTime, String lockKey, Consumer<Param> consumer, Param param) ;

    <Param> void executeWithLock(long waitTime, long leaseTime, String lockKey, Consumer<Param> consumer, Param param) ;

    <Result> Result executeWithLock(String lockKey, Supplier<Result> supplier) ;

    <Result> Result executeWithLock(long waitTime, String lockKey, Supplier<Result> supplier) ;

    <Result> Result executeWithLock(long waitTime, long leaseTime, String lockKey, Supplier<Result> supplier) ;

    /**
     * 获取锁，执行方法后，自动释放锁
     *
     * @param lockKey  锁的key
     * @param function 执行函数
     * @param t        入参
     * @return function 函数执行的返回参数
     */
    <Param, Result> Result executeWithLock(String lockKey, Function<Param, Result> function, Param t) ;

    /**
     * 获取锁，执行方法后，自动释放锁
     *
     * @param waitTime 获取锁等待时间
     * @param lockKey  锁的key
     * @param function 执行函数
     * @param t        入参
     * @return function 函数执行的返回参数
     */
    <Param, Result> Result executeWithLock(long waitTime, String lockKey, Function<Param, Result> function, Param t);

    /**
     * 获取锁，执行方法后，自动释放锁
     *
     * @param waitTime  获取锁等待时间
     * @param leaseTime 获取到的锁，超时释放时间
     * @param lockKey   锁的key
     * @param function  执行函数
     * @param t         入参
     * @return function 函数执行的返回参数
     */
    <Param, Result> Result executeWithLock(long waitTime, long leaseTime, String lockKey, Function<Param, Result> function, Param t);

}
