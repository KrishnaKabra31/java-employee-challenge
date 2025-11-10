package com.reliaquest.api.config;

import com.reliaquest.api.exceptions.RetryException;
import java.io.IOException;
import java.util.function.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.RestClient;

@Slf4j
public class RestClientConfig {

    @Retryable(
            retryFor = {RetryException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2))
    public <T> ResponseEntity<T> executeRequest(
            HttpMethod httpMethod, String uri, Object body, ParameterizedTypeReference<T> responseType)
            throws RetryException {
        RestClient client = RestClient.create();
        ResponseEntity<T> response = client.method(httpMethod)
                .uri(uri)
                .body(body == null ? "" : body)
                .retrieve()
                .onStatus(
                        new Predicate<HttpStatusCode>() {
                            @Override
                            public boolean test(HttpStatusCode httpStatusCode) {
                                return httpStatusCode.equals(HttpStatusCode.valueOf(429));
                            }
                        },
                        new RestClient.ResponseSpec.ErrorHandler() {
                            @Override
                            public void handle(HttpRequest request, ClientHttpResponse response) throws IOException {
                                throw new RetryException(response.getStatusCode());
                            }
                        })
                .toEntity(responseType);

        return response;
    }
}
