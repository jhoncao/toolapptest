package com.tansun.util;

/**
 * 分布式锁的范围枚举
 *
 * @author pupengfei
 * @version 1.0
 * @date 2020/12/10 13:46
 */
public enum LockRangeEnum {

    /**
     * 应用级别，锁的级别在整个应用容器内
     */
    APPLICATION,

    /**
     * 线程级别，锁的级别在每个线程
     */
    THREAD

}
