package com.tansun.controller;

import com.tansun.feign.TestFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class DemoController {

  @Resource
  private TestFeignClient testFeignClient;

  @GetMapping("/demo")
  public String getAnything() {
    return testFeignClient.getAnything();
  }
}
