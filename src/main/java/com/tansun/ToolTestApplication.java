package com.tansun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;


@SpringBootApplication
@EnableDiscoveryClient
public class ToolTestApplication {

  public static void main(String[] args) {
    SpringApplication.run(ToolTestApplication.class, args);
  }

}
