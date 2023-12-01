package com.tansun.util.retry;

import feign.RetryableException;
import feign.Retryer;

public class ExponentialBackoffRetryer implements Retryer {

    private int retryMax;
    private long currentInterval;
    private long maxInterval;

    public ExponentialBackoffRetryer(int retryMax, long initialInterval, long maxInterval) {
        this.retryMax = retryMax;
        this.currentInterval = initialInterval;
        this.maxInterval = maxInterval;
    }

    @Override
    public void continueOrPropagate(RetryableException e) {
        if (retryMax-- == 0) {
            throw e;
        }

        try {
            Thread.sleep(currentInterval);
            currentInterval = Math.min(currentInterval * 2, maxInterval);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    @Override
    public Retryer clone() {
        return new ExponentialBackoffRetryer(retryMax, currentInterval, maxInterval);
    }

    public static void main(String[] args) {
       // YourFeignClient client = Feign.builder().retryer(new ExponentialBackoffRetryer(5, 1000, 16000)).target(YourFeignClient.class, "http://your.api.url");

    }
}
