package com.tansun.thread;

import lombok.extern.slf4j.Slf4j;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.HashMap;
import java.util.Map;
@Slf4j
public class WaitingThreadsDetector {
    private static final int WAITING_TIME_THRESHOLD = 5;  // 设置超时阈值，比如5秒
    private final ThreadMXBean threadMXBean;
    private final Map<Long, Long> threadWaitingTimes = new HashMap<>();

    public WaitingThreadsDetector() {
        this.threadMXBean = ManagementFactory.getThreadMXBean();
    }

    public void detectWaitingThreads(int waitingTime, String threadState) {
        ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(false, false);
        for (ThreadInfo threadInfo : threadInfos) {
            long threadId = threadInfo.getThreadId();
            if(threadInfo.getThreadState() != Thread.State.WAITING && threadInfo.getThreadState() != Thread.State.TIMED_WAITING && threadInfo.getThreadState() != Thread.State.BLOCKED){
                threadState = threadInfo.getThreadState().toString();
                log.info(threadState + " {} ID-{}", threadInfo.getThreadName(),threadId);
                threadWaitingTimes.remove(threadId);  // 线程不再 WAITING 状态，移除它的等待时间
            }else{
                threadWaitingTimes.put(threadId, threadWaitingTimes.getOrDefault(threadId, 0L) + waitingTime);
                if (threadWaitingTimes.get(threadId) > WAITING_TIME_THRESHOLD) {
                    threadState = threadInfo.getThreadState().toString();
                    log.info(threadState + " {} is timeouted! ID-{},waited time-{}s",threadInfo.getThreadName(),threadId,threadWaitingTimes.get(threadId));
                }
            }
        }
    }

    public static void startUp(int waitingTime, String threadState) throws InterruptedException {
        WaitingThreadsDetector detector = new WaitingThreadsDetector();
        while (true) {
            detector.detectWaitingThreads(waitingTime,threadState);
            Thread.sleep(waitingTime * 1000);
        }
    }
}
