package com.tansun.feign;

import feign.FeignException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "testFeignClient", url = "http://localhost:8080")
public interface TestFeignClient {
    @GetMapping("/someService")
    String callSomeService() throws FeignException;
}

