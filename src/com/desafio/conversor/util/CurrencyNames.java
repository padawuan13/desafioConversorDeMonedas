package com.desafio.conversor.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CurrencyNames {
    private static final Map<String, String> CODE_TO_NAME = new HashMap<>();
    private static final Map<String, String> NAME_TO_CODE = new HashMap<>();

    static {
        // Nombres en español
        CODE_TO_NAME.put("USD", "Dólar estadounidense");
        CODE_TO_NAME.put("ARS", "Peso argentino");
        CODE_TO_NAME.put("BRL", "Real brasileño");
        CODE_TO_NAME.put("CLP", "Peso chileno");
        CODE_TO_NAME.put("COP", "Peso colombiano");
        CODE_TO_NAME.put("BOB", "Boliviano");

        // Mapeos inversos simples (acepta nombre o sigla)
        putName("USD", "usd", "dolar", "dólar", "dolar estadounidense", "dólar estadounidense");
        putName("ARS", "ars", "peso argentino", "argentino");
        putName("BRL", "brl", "real", "real brasileno", "real brasileño", "brasileno", "brasileño");
        putName("CLP", "clp", "peso chileno", "chileno");
        putName("COP", "cop", "peso colombiano", "colombiano");
        putName("BOB", "bob", "boliviano");
    }

    private static void putName(String code, String... names) {
        for (String n : names) {
            NAME_TO_CODE.put(normalize(n), code);
        }
        NAME_TO_CODE.put(code.toLowerCase(Locale.ROOT), code);
    }

    private static String normalize(String s) {
        s = s.toLowerCase(Locale.ROOT).trim();
        // Normalización mínima para tildes comunes
        s = s.replace("á","a").replace("é","e").replace("í","i").replace("ó","o").replace("ú","u").replace("ñ","n");
        return s;
    }

    /** Devuelve el nombre bonito para mostrar en pantalla. */
    public static String nameOf(String code) {
        return CODE_TO_NAME.getOrDefault(code.toUpperCase(Locale.ROOT), code.toUpperCase(Locale.ROOT));
    }

    /** Acepta sigla o nombre y devuelve la SIGLA (USD, CLP, …). */
    public static String codeOf(String userInput) {
        if (userInput == null) return null;
        String norm = normalize(userInput);
        return NAME_TO_CODE.getOrDefault(norm, userInput.toUpperCase(Locale.ROOT));
    }
}
