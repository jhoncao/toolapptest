package com.tansun.util;

import org.springframework.data.redis.core.RedisAccessor;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class CounterMonitor {
    private ExecutorService executorService;
    private Future<Void> future;
    private AtomicInteger exceptioncount = new AtomicInteger(0);

    public CounterMonitor() {
        this.executorService = Executors.newSingleThreadExecutor(new DaemonThreadFactory());
    }

    public void startMonitoring( long checkInterval) {
        Callable<Void> monitoringTask = () -> {
            while (true) {
                if (exceptioncount.intValue() <= 0 ) {
                    return null;
                }
                //定时检查异常计数，redis验证通则归零
                Thread.sleep(checkInterval);
                exceptioncount.getAndSet(0);
            }
        };
        future = executorService.submit(monitoringTask);
    }

    public void stopMonitoring() throws InterruptedException, ExecutionException {
        future.cancel(true);
        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.SECONDS);
    }

    private static class DaemonThreadFactory implements ThreadFactory {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread daemonThread = Executors.defaultThreadFactory().newThread(runnable);
            daemonThread.setDaemon(true);
            return daemonThread;
        }
    }
}
