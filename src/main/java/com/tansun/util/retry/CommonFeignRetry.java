package com.tansun.util.retry;

import feign.RetryableException;
import feign.Retryer;
import lombok.extern.slf4j.Slf4j;

import static java.util.concurrent.TimeUnit.SECONDS;

@Slf4j
public class CommonFeignRetry extends Retryer.Default {

    private static final String METRICS_KEY = "feign_retry_count";

    public CommonFeignRetry() {
        // 重试5次，最大间隔时间1秒
        super(100, SECONDS.toMillis(1), 5);
    }

    public CommonFeignRetry(long period, long maxPeriod, int maxAttempts) {
        super(period, maxPeriod, maxAttempts);
    }

    @Override
    public void continueOrPropagate(RetryableException e) {
        log.warn("[FeignRetryAble] Message[{}]", e.getMessage());
        super.continueOrPropagate(e);
    }

    @Override
    public Retryer clone() {
        return new CommonFeignRetry();
    }
}
