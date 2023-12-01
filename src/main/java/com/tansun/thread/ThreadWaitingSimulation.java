package com.tansun.thread;

import lombok.extern.slf4j.Slf4j;

/**
 * Thread State:
 *
 * 1. NEW: 线程刚被创建，但还未开始执行。
 * 2. RUNNABLE: 线程正在Java虚拟机中执行，但它可能因为操作系统的其他线程而被挂起。
 * 3. BLOCKED: 线程正在等待监视器锁，通常是因为它试图进入一个被其他线程锁定的synchronized代码块/方法。
 * 4. WAITING: 线程无限期地等待另一个线程执行某个操作。举例: 一个线程调用了Object.wait()（无超时参数）将会处于WAITING状态，直到另一个线程调用Object.notify()或Object.notifyAll()来唤醒它。
 *
 * 5. TIMED_WAITING: 如前所述，线程等待另一个线程执行操作，但会有时间限制。举例: 当线程调用以下方法之一并且指定了超时参数时，该线程将进入TIMED_WAITING状态：
 * Thread.sleep(long millis)
 * Object.wait(long timeoutMillis)
 * Thread.join(long millis)
 * LockSupport.parkNanos(long nanos)
 * LockSupport.parkUntil(long deadline)
 *
 * 6. TERMINATED: 线程已经执行完成或者因为某种原因异常终止。
 *
 * 线程的状态可以通过调用Java API中的方法和构造来改变。例如，调用Thread.sleep()方法可以使线程进入TIMED_WAITING状态，而进入synchronized代码块可以使线程进入BLOCKED状态（如果锁被其他线程持有）。线程的状态也可以通过Java API中的方法来查询。例如，Thread.getState()方法可以返回线程的状态。
 *
 */


@Slf4j
public class ThreadWaitingSimulation {

    private static final Object sharedObject = new Object();
    private static final int SLEEPING_TIME = 5;  // 设置超时阈值，比如5秒
    private static String threadState;

    public static void main(String[] args) {
        // Start a thread to simulate long waiting
        Thread threadA = new Thread(() -> {
            synchronized (sharedObject) {
                log.info("Thread A acquired the lock.");
            }
        }, "Acquiring lock-ThreadA");

        // Start a thread to simulate long waiting
        Thread threadB = new Thread(() -> {
            synchronized (sharedObject) {
                try {
                    // Simulate long waiting by waiting for 15 seconds
                   Thread.sleep(SLEEPING_TIME * 1000 * 3);
                } catch (InterruptedException e) {
                    log.error("Thread B is interrupted!",e);
                }
                log.info("Thread B released the lock.");
            }
        }, "First acquired lock -ThreadB");

        threadB.start();
        try {
            Thread.sleep(SLEEPING_TIME * 100); // 确保线程B首先启动并获取到锁
        } catch (InterruptedException e) {
            log.error("Thread B is interrupted!",e);
        }

        threadState = threadB.getState().toString();
        log.info(threadState + " {} is started!, id-{}",threadB.getName(),threadB.getId());

        threadA.start();
        try {
            Thread.sleep(SLEEPING_TIME * 100); // 给线程A一些时间尝试获取锁
        } catch (InterruptedException e) {
            log.error("Thread is interrupted!",e);
        }

        threadState = threadA.getState().toString();
        log.info( threadState +" {} ",threadA.getName());  // 应该打印 BLOCKED

        // Start another thread to run the detector to find and print waiting threads that exceed the threshold
        Thread detectorThread = new Thread(() -> {
            try {
                // Wait for a short moment to ensure the longWaitingThread has started waiting
                Thread.sleep(SLEEPING_TIME * 1000);
                // Run the detector
                WaitingThreadsDetector.startUp(SLEEPING_TIME,threadState);
            } catch (InterruptedException e) {
                log.error("Detector thread is interrupted!",e);
            }
        }, "Detector-Thread");

        detectorThread.start();

        threadState = detectorThread.getState().toString();
        log.info(threadState + " {} is started!, id-{}",detectorThread.getName(),detectorThread.getId());

        try {
            threadA.join();  // 等待线程A完成
            threadB.join();  // 等待线程B完成
        } catch (InterruptedException e) {
            log.error("Thread A/B is interrupted!",e);
        }

        threadState = threadA.getState().toString();
        log.info(threadState + " {} is after completion" ,threadA.getName());  // 应该打印 TERMINATED



    }
}