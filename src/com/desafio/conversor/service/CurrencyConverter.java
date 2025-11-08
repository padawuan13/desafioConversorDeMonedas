package com.desafio.conversor.service;

import com.desafio.conversor.model.ExchangeResponse;

public class CurrencyConverter {

    public double convertUsingBase(ExchangeResponse resp, String from, String to, double amount) {
        String base = resp.base_code.toUpperCase();
        from = from.toUpperCase();
        to = to.toUpperCase();

        if (from.equals(to)) return amount;

        double rateFromToBase;
        if (from.equals(base)) {
            rateFromToBase = 1.0;
        } else {
            Double r = resp.conversion_rates.get(from);
            if (r == null || r == 0) throw new IllegalArgumentException("No hay tasa para " + from);
            rateFromToBase = 1.0 / r;
        }

        Double rateBaseToTo = resp.conversion_rates.get(to);
        if (rateBaseToTo == null || rateBaseToTo == 0) {
            throw new IllegalArgumentException("No hay tasa para " + to);
        }

        double rateFromTo = rateFromToBase * rateBaseToTo;
        return amount * rateFromTo;
    }
}
