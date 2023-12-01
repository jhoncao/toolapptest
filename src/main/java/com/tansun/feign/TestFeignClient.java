package com.tansun.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "testFeignClient", url = "http://localhost:8080")
public interface TestFeignClient {
    @GetMapping("/someService")
    String callSomeService();

    @GetMapping("/anything")
    String getAnything();
}

