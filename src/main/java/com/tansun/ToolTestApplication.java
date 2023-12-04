package com.tansun;

import com.tansun.service.retry.SpringMockOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.retry.annotation.EnableRetry;


@SpringBootApplication
@EnableDiscoveryClient
@EnableRetry
@EnableFeignClients(basePackages = "com.tansun.feign")
//@Slf4j
//@EnableRetry(proxyTargetClass = true)  //针对接口实现的类，需要加上这个注解
public class ToolTestApplication {

  public static void main(String[] args) {
    SpringApplication.run(ToolTestApplication.class, args);
  }

  /**
   * 模拟操作逻辑都包含在 commandLineRunner 方法中，应用程序启动时执行这些操作
   * @param mockOperation
   * @return
   */
//  @Bean
//  public CommandLineRunner commandLineRunner(SpringMockOperation mockOperation) {
//    return args -> {
//      try {
//        String objectStorageResult = mockOperation.accessObjectStorage("bucket1", "objectKey1");
//        log.info("Object Storage Result: " + objectStorageResult);
//      } catch (Exception e) {
//        log.error("Operation failed: " + e.getMessage());
//      }
//    };
//  }

}
