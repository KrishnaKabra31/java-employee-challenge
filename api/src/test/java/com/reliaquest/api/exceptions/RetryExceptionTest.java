package com.reliaquest.api.exceptions;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatusCode;

class RetryExceptionTest {

    @Test
    void constructsWithStatusCode() {
        RetryException ex = new RetryException(HttpStatusCode.valueOf(429));
        assertEquals(429, ex.getStatusCode().value());
    }
}
