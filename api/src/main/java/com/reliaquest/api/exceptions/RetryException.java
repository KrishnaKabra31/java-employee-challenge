package com.reliaquest.api.exceptions;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.HttpClientErrorException;

public class RetryException extends HttpClientErrorException {
    public RetryException(HttpStatusCode statusCode) {
        super(statusCode);
    }
}
