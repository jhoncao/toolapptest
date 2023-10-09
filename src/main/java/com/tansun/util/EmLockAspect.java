//package com.tansun.util;
//
//import cn.hutool.core.lang.UUID;
//import lombok.extern.slf4j.Slf4j;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.annotation.Pointcut;
//import org.aspectj.lang.reflect.MethodSignature;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.stereotype.Component;
//
//import java.lang.reflect.Method;
//import java.util.concurrent.TimeUnit;
//
///**
// * 分布式锁切面
// *
// * @version 1.0
// * @date 2020/12/8 17:59
// */
//@Slf4j
//@Component
//@Aspect
//@Configuration
//public class EmLockAspect {
//
//    @Autowired
//    private RedisLock redisLock;
//
//    /**
//     * 应用级别的容器的id
//     */
//    private final String appUUID = UUID.randomUUID().toString();
//
//    /**
//     * 线程级别的线程的id
//     */
//    private final ThreadLocal<String> threadUUID = ThreadLocal.withInitial(UUID.randomUUID()::toString);
//
//    /**
//     * 定义切点
//     */
//    @Pointcut("@annotation(com.emdata.lowvis.common.redislock.EmLock)")
//    public void lockAop() {
//
//    }
//
//    @Around("lockAop()")
//    public Object doAround(ProceedingJoinPoint point) throws Throwable {
//        // 获取方法
//        MethodSignature signature = (MethodSignature) point.getSignature();
//        Method method = signature.getMethod();
//
//        // 看有没有日志注解
//        EmLock emLock = method.getAnnotation(EmLock.class);
//        if (emLock == null) {
//            return point.proceed();
//        }
//
//        // 获取锁的级别
//        LockRangeEnum lockRangeEnum = emLock.lockRange();
//        String uuid = lockRangeEnum == LockRangeEnum.APPLICATION ? appUUID : threadUUID.get();
//
//        // 获取锁的key和超时时间
//        String key = emLock.key();
//        int timeout = emLock.timeout();
//        TimeUnit timeUnit = emLock.timeUnit();
//
//        // 加锁
//        boolean lock = redisLock.lock(key, uuid, timeout, timeUnit);
//
//        Object proceed = null;
//
//        try {
//            if (lock) {
//                log.info("获取到锁，继续执行...");
//                // 继续执行
//                proceed = point.proceed();
//            }
//        } finally {
//            // 自动释放，则释放锁
//            if (emLock.autoRelease()) {
//                redisLock.release(key, uuid);
//            }
//        }
//
//        return proceed;
//    }
//
//}
