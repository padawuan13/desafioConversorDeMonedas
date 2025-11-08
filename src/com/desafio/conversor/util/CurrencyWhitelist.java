package com.desafio.conversor.util;

import java.util.Set;

public class CurrencyWhitelist {
    private static final Set<String> ALLOWED = Set.of("ARS", "BOB", "BRL", "CLP", "COP", "USD");

    public static boolean isAllowed(String code) {
        return ALLOWED.contains(code.toUpperCase());
    }

    public static Set<String> allowed() {
        return ALLOWED;
    }
}
