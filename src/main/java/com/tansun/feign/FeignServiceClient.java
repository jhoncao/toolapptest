package com.tansun.feign;

import com.tansun.FeignInvokeException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
@Slf4j
public class FeignServiceClient {

@Autowired
private TestFeignClient testFeignClient;
    private static AtomicInteger testFeignClientfailCount = new AtomicInteger(0);

    @Retryable(value = FeignException.class, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String callSomeService() {
        log.info("testFeignClientfailCount: " + testFeignClientfailCount.incrementAndGet());
        if (Math.random() > 0.5) {
            throw new FeignInvokeException(HttpStatus.SERVICE_UNAVAILABLE.value(),"Failed to invoke feign service");
        }
        return testFeignClient.callSomeService();
    }


}