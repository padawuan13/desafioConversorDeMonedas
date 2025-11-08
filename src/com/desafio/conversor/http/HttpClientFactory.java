package com.desafio.conversor.http;

import java.net.http.HttpClient;
import java.time.Duration;

public class HttpClientFactory {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static HttpClient get() {
        return CLIENT;
    }
}
