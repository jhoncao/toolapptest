package com.tansun.util;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.tansun.feign.FeignServiceClient;
import com.tansun.service.retry.SpringMockOperation;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.io.IOException;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.exactly;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
//@ActiveProfiles("test")
class WiremockTests {

  private static WireMockServer wireMockServer;

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private FeignServiceClient feignServiceClient;
  
  @Autowired
  private SpringMockOperation mockOperation;

  @BeforeAll
  static void init() {
    wireMockServer = new WireMockServer(
        new WireMockConfiguration().port(8080)
    );
    wireMockServer.start();
    WireMock.configureFor("localhost", 8080);
  }

  @Test
  void testCallHttpBinAnything() throws Exception {
    stubFor(WireMock.get(urlMatching("/anything"))
        .willReturn(aResponse()
            .withStatus(OK.value())));

    mockMvc.perform(MockMvcRequestBuilders.get("/demo"))
            .andExpect(status().isOk());

    verify(getRequestedFor(urlPathEqualTo("/anything")));
  }

  @Test
  void testFeignRetry() {
    try {
      stubFor(WireMock.get(urlMatching("/someService"))
              .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))); // 例如模拟503服务不可用
      String response = feignServiceClient.callSomeService();
      fail("Expected an exception due to retry exhaustion");
      // Assert - verify the response
    } catch (FeignException e) {
      assertThat("Expected an exception due to retry exhaustion", e.status(), is(HttpStatus.SERVICE_UNAVAILABLE.value()));
      log.error("Operation failed: " + e.getMessage());
    }
  }
  
  @Test
  void testAccessObjectStorage() {
    try {
      String response = mockOperation.accessObjectStorage("bucket1", "objectKey1");
      if(response.equals("Data from bucket1")) {
        log.info("Retry success!");
        assertEquals("Data from bucket1", response);
      }else {
        log.info("Retry failed!");
        fail("Expected an exception due to retry exhaustion");
      }
    } catch (Exception e) {
      assertThat("Expected an exception due to retry exhaustion", e.getMessage(), is("Failed to access object storage"));
      log.error("Operation failed: " + e.getMessage());
    }
  }

  @Test
  void testAccessRedis() {
    try {
      String response = mockOperation.accessRedis("key1", "value1");
      if(response.equals("Redis value for key1")) {
        log.info("Retry success!");
        assertEquals("Redis value for key1", response);
      }else {
        log.info("Retry failed!");
        fail("Expected an exception due to retry exhaustion");
      }
    } catch (Exception e) {
      assertThat("Expected an exception due to retry exhaustion", e.getMessage(), is("Failed to access redis"));
      log.error("Operation failed: " + e.getMessage());
    }
  }

    @Test
    void testSendMessageToQueue() {
      try {
        String response = mockOperation.sendMessageToQueue("queue", "message");
        if(response.equals("Message sent to queue")) {
          log.info("Retry success!");
          assertEquals("Message sent to queue", response);
        }else {
          log.info("Retry failed!");
          fail("Expected an exception due to retry exhaustion");
        }
      } catch (Exception e) {
        assertThat("Expected an exception due to retry exhaustion", e.getMessage(), is("Failed to send message to queue"));
        log.error("Operation failed: " + e.getMessage());
      }
    }

    @Test
    void testQueryDatabase() {
      try {
        int response = mockOperation.queryDatabase("db");
        if(response == 1) {
          log.info("Retry success!");
          assertEquals(1, response);
        }else {
          log.info("Retry failed!");
          fail("Expected an exception due to retry exhaustion");
        }
      } catch (Exception e) {
        assertThat("Expected an exception due to retry exhaustion", e.getMessage(), is("Database query failed"));
        log.error("Operation failed: " + e.getMessage());
      }
    }

    @Test
    void testPerformSocketOperation() {
      try {
        String response = mockOperation.performSocketOperation("socket1", 7001,"socket1");
        if(response.equals("Response from socket1:7001")) {
          log.info("Retry success!");
          assertEquals("Response from socket1:7001", response);
        }else {
          log.info("Retry failed!");
          fail("Expected an exception due to retry exhaustion");
        }
      } catch (Exception e) {
        assertThat("Expected an exception due to retry exhaustion", e.getMessage(), is("Socket operation failed"));
        log.error("Operation failed: " + e.getMessage());
      }
    }


  @Test
  void testWiremockSetup() throws IOException {
    stubFor(WireMock.get(urlMatching("/test/abc"))
            .willReturn(aResponse().withBody("Test success!")));

    // execute request through the http client
    OkHttpClient client = new OkHttpClient();

    Request request = new Request.Builder()
            .url("http://localhost:8080/test/abc")
            .get()
            .build();

    // Act - call the endpoint
    Response response = client.newCall(request).execute();

    String responseBody = response.body().string();
    // Assert - verify the response
    assertEquals("Test success!", responseBody);
    verify(exactly(1), getRequestedFor(urlEqualTo("/test/abc")));

  }

}
