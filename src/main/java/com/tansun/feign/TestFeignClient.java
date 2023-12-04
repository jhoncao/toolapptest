package com.tansun.feign;

import com.tansun.config.FeignConfig;
import feign.FeignException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;

@FeignClient(name = "testFeignClient",  url = "http://localhost:8080")
public interface TestFeignClient {
    @GetMapping("/someService")
    String callSomeService();

    @GetMapping("/anything")
    String getAnything();
}

