package com.reliaquest.api.config;

import static org.junit.jupiter.api.Assertions.*;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.reliaquest.api.exceptions.RetryException;
import com.reliaquest.api.model.ServerResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

class RestClientConfigTest {

    private WireMockServer server;
    private RestClientConfig config;

    @BeforeEach
    void setUp() {
        server = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        server.start();
        WireMock.configureFor("localhost", server.port());
        config = new RestClientConfig();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void executeRequest_success() {
        String body = "{\"data\":{\"status\":\"ok\"},\"status\":\"success\"}";
        server.stubFor(WireMock.get(WireMock.urlEqualTo("/ok"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withBody(body)
                        .withHeader("Content-Type", "application/json")));

        ResponseEntity<ServerResponse<Object>> res = config.executeRequest(
                HttpMethod.GET,
                "http://localhost:" + server.port() + "/ok",
                null,
                new ParameterizedTypeReference<ServerResponse<Object>>() {});
        assertEquals(200, res.getStatusCode().value());
        assertEquals("success", res.getBody().getStatus());
    }

    @Test
    void executeRequest_429_throwsRetryException() {
        server.stubFor(WireMock.get(WireMock.urlEqualTo("/rate"))
                .willReturn(WireMock.aResponse().withStatus(429)));

        assertThrows(
                RetryException.class,
                () -> config.executeRequest(
                        HttpMethod.GET,
                        "http://localhost:" + server.port() + "/rate",
                        null,
                        new ParameterizedTypeReference<ServerResponse<Object>>() {}));
    }
}
