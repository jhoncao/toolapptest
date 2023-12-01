package com.tansun.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class DistributedLockSimulation {

    @Autowired
    private DistributedLockService lockService;

    public void simulateMultipleThreads(int threadCount) throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    distributedLock();
                } catch (InterruptedException e) {
                    log.error("Thread {} was break", Thread.currentThread().getName(), e);
                } finally {
                    latch.countDown();  // 每个线程完成后，计数器减一
                }
            });
        }

        latch.await();  // 主线程等待，直到所有线程完成其工作
        executorService.shutdown();

        // 如果需要，等待任务执行完毕，或者指定超时
        if (!executorService.awaitTermination(10, TimeUnit.MINUTES)) {
            log.warn("The thread pool did not shut down within the expected 10 minutes");
        }
    }


    /**
     * 分布式锁:模拟多线程并发获取锁
     * @return String
     */
    public String distributedLock() throws InterruptedException {
        String uuid = UUID.randomUUID().toString();
        int retryCount = 100;
        int timeout = 500;
        int processTime = 50;
        int baseSleepTime = 100;

        for (int i = 0; i < retryCount; i++) {
            if (lockService.acquireLock("lock", uuid, timeout, TimeUnit.MILLISECONDS)) {
                try {
                    log.info("Lock Acquired: Thead {} NO.{},process time {}ms", Thread.currentThread().getName(), i + 1, processTime);
                    Thread.sleep(processTime);
                    return "DistributedLock is done!";
                } finally {
                    lockService.releaseLock("lock", uuid);
                }
            } else {
                int sleepTime = baseSleepTime * (i + 1); // increasing sleep time
                log.info("Lock Not Acquired: Thread {} NO.{} not acquired the lock, waiting for {} ms and retry ", Thread.currentThread().getName(), i + 1, sleepTime);
                Thread.sleep(sleepTime);
            }
        }
        log.warn("Failed to acquire lock: Thread {} retried {} times and not acquired the lock", Thread.currentThread().getName(), retryCount);
        return "Failed to acquire lock after " + retryCount + " attempts.";
    }
}

