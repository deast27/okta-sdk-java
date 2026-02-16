package com.okta.sdk.impl.retry;

import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.util.TimeValue;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.net.UnknownHostException;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class OktaHttpRequestRetryStrategyTest {

    private HttpContext context;

    @BeforeMethod
    public void setUp() {
        context = mock(HttpContext.class);
    }

    @Test
    public void testRetryResponseWith429() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(429);

        assertTrue(strategy.retryRequest(response, 1, context));
    }

    @Test
    public void testRetryResponseWith503() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(503);

        assertTrue(strategy.retryRequest(response, 1, context));
    }

    @Test
    public void testRetryResponseWith504() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(504);

        assertTrue(strategy.retryRequest(response, 1, context));
    }

    @Test
    public void testNoRetryResponseWith200() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(200);

        assertFalse(strategy.retryRequest(response, 1, context));
    }

    @Test
    public void testNoRetryWhenMaxRetriesExceeded() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(2);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(429);

        assertFalse(strategy.retryRequest(response, 3, context));
    }

    @Test
    public void testNoRetryWhenMaxRetriesIsZero() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(0);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(429);

        assertFalse(strategy.retryRequest(response, 1, context));
    }

    @Test
    public void testRetryRequestIOExceptionExceedMaxRetries() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(2);
        HttpRequest request = mock(HttpRequest.class);
        IOException exception = new IOException("test");

        assertFalse(strategy.retryRequest(request, exception, 3, context));
    }

    @Test
    public void testRetryRequestNonRetriableException() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpRequest request = mock(HttpRequest.class);
        UnknownHostException exception = new UnknownHostException("test");

        assertFalse(strategy.retryRequest(request, exception, 1, context));
    }

    @Test
    public void testGetRetryIntervalWith429() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(429);
        when(response.getFirstHeader("x-rate-limit-reset")).thenReturn(null);

        TimeValue interval = strategy.getRetryInterval(response, 1, context);
        assertNotNull(interval);
    }

    @Test
    public void testGetRetryIntervalWithNon429() {
        OktaHttpRequestRetryStrategy strategy = new OktaHttpRequestRetryStrategy(3);
        HttpResponse response = mock(HttpResponse.class);
        when(response.getCode()).thenReturn(503);

        TimeValue interval = strategy.getRetryInterval(response, 1, context);
        assertNotNull(interval);
    }
}
