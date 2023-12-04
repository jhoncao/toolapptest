package com.tansun.feign;

import com.tansun.FeignInvokeException;
import com.tansun.util.AtomicCounter;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;


@Configuration
@Slf4j
public class FeignServiceClient {

    @Autowired
    private TestFeignClient testFeignClient;

    @Autowired
    private AtomicCounter testFeignClientfailCount;

    @Retryable(value = FeignException.class, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String callSomeService() {
        testFeignClientfailCount.increment();
        if (Math.random() > 0.5) {
            log.info("testFeignClientFailCount: " + testFeignClientfailCount.getCount());
            throw new FeignInvokeException(HttpStatus.SERVICE_UNAVAILABLE.value(),"Failed to invoke feign service");
        }
        log.info("testFeignClientSuccessCount: " + testFeignClientfailCount.getCount());
        return testFeignClient.callSomeService();
    }


}