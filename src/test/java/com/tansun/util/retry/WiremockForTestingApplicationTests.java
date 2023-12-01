package com.tansun.util.retry;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.tansun.feign.TestFeignClient;
import feign.FeignException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.io.IOException;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.exactly;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc
//@ActiveProfiles("test")
class WiremockForTestingApplicationTests {

  private static WireMockServer wireMockServer;

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TestFeignClient testFeignClient;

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
      String response = testFeignClient.callSomeService();
      fail("Expected an exception due to retry exhaustion");
      // Assert - verify the response
    } catch (FeignException e) {
      assertThat("Expected an exception due to retry exhaustion", e.status(), is(HttpStatus.SERVICE_UNAVAILABLE.value()));
    }
  }

  @Test
  void assertWiremockSetup() throws IOException {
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
