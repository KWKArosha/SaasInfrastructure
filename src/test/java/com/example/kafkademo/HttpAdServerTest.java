package com.example.kafkademo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

class HttpAdServerTest {

    @Test
    void requestsCreativeFromConfiguredAdService() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpAdServer adServer = new HttpAdServer(builder, "http://ad-service");

        server.expect(requestTo("http://ad-service/v1/ads?slot=main"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "adId": "demo-campaign",
                          "advertiser": "Demo advertiser",
                          "headline": "Sample headline",
                          "description": "Sample description",
                          "callToAction": "Learn more",
                          "clickUrl": "https://example.com/",
                          "slot": "main",
                          "simulated": true
                        }
                        """, MediaType.APPLICATION_JSON));

        AdCreative creative = adServer.serve("main");

        assertEquals("demo-campaign", creative.adId());
        assertEquals("main", creative.slot());
        server.verify();
    }

    @Test
    void reportsUnknownEventAsNotRecorded() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpAdServer adServer = new HttpAdServer(builder, "http://ad-service");

        server.expect(requestTo("http://ad-service/v1/ads/unknown/impressions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertFalse(adServer.recordImpression("unknown"));
        server.verify();
    }

    @Test
    void exposesUpstreamFailureAsBadGateway() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpAdServer adServer = new HttpAdServer(builder, "http://ad-service");

        server.expect(requestTo("http://ad-service/v1/ads?slot=main"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> adServer.serve("main"));

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
        server.verify();
    }
}
