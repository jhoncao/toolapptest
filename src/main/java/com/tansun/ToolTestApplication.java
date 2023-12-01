package com.tansun;

import com.tansun.service.retry.SpringMockOperation;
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
  @Bean
  public CommandLineRunner commandLineRunner(SpringMockOperation mockOperation) {
    return args -> {
      try {
        String objectStorageResult = mockOperation.accessObjectStorage("bucket1", "objectKey1");
        System.out.println("Object Storage Result: " + objectStorageResult);
      } catch (Exception e) {
        System.err.println("Operation failed: " + e.getMessage());
      }

      try {
        String redisResult = mockOperation.accessRedis("key1", "value1");
        System.out.println("Redis Result: " + redisResult);
      } catch (Exception e) {
        System.err.println("Operation failed: " + e.getMessage());
      }

      try {
        String mqResult = mockOperation.sendMessageToQueue("queue1", "message1");
        System.out.println("MQ Result: " + mqResult);
      } catch (Exception e) {
        System.err.println("Operation failed: " + e.getMessage());
      }

      try {
        int dbResult = mockOperation.queryDatabase("query1");
        System.out.println("DB Result: " + dbResult);
      } catch (Exception e) {
        System.err.println("Operation failed: " + e.getMessage());
      }

      try {
        String feignResult = mockOperation.performSocketOperation("http://www.baidu.com", 3,"message1");
        System.out.println("Feign Result: " + feignResult);
      } catch (Exception e) {
        System.err.println("Operation failed: " + e.getMessage());
      }
    };
  }

}
