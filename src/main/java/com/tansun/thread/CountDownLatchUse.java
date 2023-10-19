package com.tansun.thread;

import cn.hutool.core.date.StopWatch;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;
 import java.util.concurrent.ExecutorService;
 import java.util.concurrent.Executors;
 /**
  * 本类用于演示 CountDownLatch 的一个用法
  * 多个线程等待一个线程完成工作,然后多个线程同时开始工作
  * 这里假设我们要进行一次压测, 首先准备 1000 个线程,
  * 当 1000 个线程都准备完毕后同时发起请求,来达到模拟高峰期用户访问的效果
  *
  * @author Catch
  */
 @Slf4j
 public class CountDownLatchUse {
     public static void main(String[] args) throws InterruptedException {
         final int threadCount = Runtime.getRuntime().availableProcessors();
         log.info("本次压测准备启动 "+threadCount+" 个线程");
         CountDownLatch initCountDownLatch = new CountDownLatch(1);
         CountDownLatch endCountDownLatch = new CountDownLatch(threadCount);
         ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

         for (int i = 0; i < threadCount; i++) {
             Runnable r=()->{
                 StopWatch stopWatch = new StopWatch();
                 stopWatch.start();
                 try {
                     // 可以在 begin.await() 前进行一些准备或初始化工作
                     initCountDownLatch.await();
                     // 模拟压测耗时, 有的快有的慢
                     long sleepTime = (long) (Math.random() * 5000);
                     Thread.sleep(sleepTime);
                     log.info(Thread.currentThread().getName()+"发起请求..., 请求耗时: "+sleepTime+"ms)");
                     stopWatch.stop();
                 } catch (InterruptedException e) {
                     log.error("线程被中断", e);
                 }finally{
                     endCountDownLatch.countDown();
                 }
             };
             executorService.submit(r);
         }
         Thread.sleep(3000);
         log.info("所有线程已准备完毕, 压测开始!");
         initCountDownLatch.countDown();
         endCountDownLatch.await();
         log.info("所有线程都请求完毕, 压测结束!");
     }
 }