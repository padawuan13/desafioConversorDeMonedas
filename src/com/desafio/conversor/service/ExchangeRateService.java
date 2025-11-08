package com.desafio.conversor.service;

import com.desafio.conversor.http.HttpClientFactory;
import com.desafio.conversor.model.ExchangeResponse;
import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient;

public class ExchangeRateService {

    private final String apiKey;
    private final Gson gson = new Gson();

    public ExchangeRateService(String apiKey) {
        this.apiKey = apiKey;
    }

    private String getLatestForBase(String baseCode) throws Exception {
        String url = "https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/" + baseCode;
        HttpClient client = HttpClientFactory.get();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new IllegalStateException("HTTP " + response.statusCode() + " al consultar la API");
        }
        return response.body();
    }

    public ExchangeResponse fetchLatest(String baseCode) throws Exception {
        String json = getLatestForBase(baseCode);
        return gson.fromJson(json, ExchangeResponse.class);
    }
}
