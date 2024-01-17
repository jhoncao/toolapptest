package com.tansun.feign;

import com.tansun.FeignInvokeException;
import com.tansun.util.AtomicCounter;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

import javax.annotation.Resource;


@Configuration
@Slf4j
public class FeignServiceClient {

    @Resource
    private TestFeignClient testFeignClient;

    @Resource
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