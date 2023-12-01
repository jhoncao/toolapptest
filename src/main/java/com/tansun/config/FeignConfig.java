package com.tansun.config;

import com.tansun.util.retry.CommonFeignRetry;
import feign.Retryer;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients
public class FeignConfig {

    /**
     * Feign重试配置
     * @return
     */
    @Bean
    public Retryer feignRetryer() {
        return new CommonFeignRetry(100, 1000, 5);
    }
}