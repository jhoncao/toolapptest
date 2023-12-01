package com.tansun.util.retry;

import com.tansun.feign.TestFeignClient;
import org.junit.Rule;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit4.SpringRunner;

import com.github.tomakehurst.wiremock.junit.WireMockRule;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;



import feign.FeignException;
import org.springframework.http.HttpStatus;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;


import static org.junit.Assert.fail;


@RunWith(SpringRunner.class)
@SpringBootTest
public class FeignRetryTest {

    @MockBean
    private TestFeignClient testFeignClient;

    @Rule
    public WireMockRule wireMockRule = new WireMockRule(wireMockConfig().port(8080));

    @Before
    public void setup() {
        stubFor(get(urlEqualTo("/someService"))
                .willReturn(aResponse().withStatus(503))); // 例如模拟503服务不可用
    }


    @Test
    public void testFeignRetry() {
        try {
            String response = testFeignClient.callSomeService();
            fail("Expected an exception due to retry exhaustion");
        } catch (FeignException e) {
            assertThat("Expected an exception due to retry exhaustion", e.status(), is(HttpStatus.SERVICE_UNAVAILABLE.value()));
        }
    }


}