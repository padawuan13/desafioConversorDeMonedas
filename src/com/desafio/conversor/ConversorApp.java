package com.desafio.conversor;

import com.desafio.conversor.model.ExchangeResponse;
import com.desafio.conversor.service.CurrencyConverter;
import com.desafio.conversor.service.ExchangeRateService;
import com.desafio.conversor.util.CurrencyNames;
import com.desafio.conversor.util.CurrencyWhitelist;
import com.desafio.conversor.util.NumberFormats;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

public class ConversorApp {

    private static final String[][] PARES = {
            {"USD","ARS"},
            {"ARS","USD"},
            {"USD","BRL"},
            {"BRL","USD"},
            {"USD","COP"},
            {"COP","USD"},
            {"USD","CLP"},
            {"CLP","USD"}
    };

    // Formatos de fecha/hora
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    // Carpeta de logs (relativa al proyecto). Puedes cambiarla si quieres.
    private static final Path LOG_DIR = Paths.get("logs");

    private final ExchangeRateService rateService;
    private final CurrencyConverter converter = new CurrencyConverter();
    private ExchangeResponse cacheUSD; // cache base USD
    private final List<String> history = new ArrayList<>();

    public ConversorApp(String apiKey) {
        this.rateService = new ExchangeRateService(apiKey);
    }

    public void exibirMenu() {
        System.out.println("************************************************");
        System.out.println("Bienvenido/a al Conversor de Monedas $$$");
        System.out.println();

        for (int i = 0; i < PARES.length; i++) {
            String from = PARES[i][0];
            String to   = PARES[i][1];
            String fromName = CurrencyNames.nameOf(from);
            String toName   = CurrencyNames.nameOf(to);
            System.out.printf("%d) %s  ==>  %s%n", (i + 1), fromName, toName);
        }

        int libre = PARES.length + 1;
        int histo = PARES.length + 2;
        int refrescar = PARES.length + 3;

        System.out.printf("%d) Conversión libre (puedes escribir NOMBRE o SIGLA)%n", libre);
        System.out.printf("%d) Ver historial%n", histo);
        System.out.printf("%d) Actualizar tasas (refrescar desde la API)%n", refrescar);
        System.out.println("0) Salir");
        System.out.println();
        System.out.print("Elija una opción válida: ");
        System.out.println("\n************************************************");
    }

    private ExchangeResponse getBaseUSD() throws Exception {
        if (cacheUSD == null) {
            cacheUSD = rateService.fetchLatest("USD");
        }
        return cacheUSD;
    }

    public void run() {
        try (Scanner sc = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                exibirMenu();
                System.out.print("Opción: ");
                String opt = sc.nextLine().trim();

                switch (opt) {
                    case "0" -> { System.out.println("¡Hasta luego!"); running = false; }
                    default -> {
                        int libre = PARES.length + 1;
                        int histo = PARES.length + 2;
                        int refrescar = PARES.length + 3;
                        try {
                            int n = Integer.parseInt(opt);
                            if (n >= 1 && n <= PARES.length) {
                                String from = PARES[n - 1][0];
                                String to   = PARES[n - 1][1];
                                convertirFijo(from, to, sc);
                            } else if (n == libre) {
                                convertirLibre(sc);
                            } else if (n == histo) {
                                mostrarHistorial();
                            } else if (n == refrescar) {
                                refreshRates();
                            } else {
                                System.out.println("Opción inválida. Intente nuevamente.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Opción inválida. Intente nuevamente.");
                        }
                    }
                }

                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("Error en la aplicación: " + e.getMessage());
        }
    }

    private void refreshRates() {
        try {
            cacheUSD = null;              // limpiar caché
            getBaseUSD();                 // vuelve a consultar
            System.out.println("✅ Tasas actualizadas correctamente (base USD).");
            // (Opcional) Registrar acción de refresco
            appendLog("[" + nowTs() + "] (INFO) Tasas actualizadas (base USD).");
        } catch (Exception e) {
            System.out.println("No se pudo actualizar: " + e.getMessage());
            appendLog("[" + nowTs() + "] (ERROR) Falló actualizar tasas: " + e.getMessage());
        }
    }

    private void convertirFijo(String from, String to, Scanner sc) {
        try {
            String fromName = CurrencyNames.nameOf(from);
            String toName   = CurrencyNames.nameOf(to);

            double amount = leerMonto(sc, "Monto en " + fromName + ": ");
            ExchangeResponse resp = getBaseUSD(); // base USD
            double result = converter.convertUsingBase(resp, from, to, amount);

            String amountStr = NumberFormats.fmt(amount);
            String resultStr = NumberFormats.fmt(result);

            String lineaSimple = amountStr + " " + fromName + " = " + resultStr + " " + toName;
            System.out.println(lineaSimple);

            // Registrar con timestamp y siglas
            String log = "[" + nowTs() + "] " + lineaSimple + "  (" + from + "→" + to + ")";
            history.add(log);
            appendLog(log);

        } catch (Exception ex) {
            System.out.println("No se pudo convertir: " + ex.getMessage());
            appendLog("[" + nowTs() + "] (ERROR) Conversión fija fallida (" + from + "→" + to + "): " + ex.getMessage());
        }
    }

    private void convertirLibre(Scanner sc) {
        try {
            System.out.print("Moneda origen (ej: CLP o 'peso chileno'): ");
            String fromInput = sc.nextLine().trim();

            System.out.print("Moneda destino (ej: USD o 'dólar estadounidense'): ");
            String toInput = sc.nextLine().trim();

            // Resolver a SIGLAS aunque el usuario escriba nombres
            String from = CurrencyNames.codeOf(fromInput);
            String to   = CurrencyNames.codeOf(toInput);

            // Validar contra la lista blanca
            if (!CurrencyWhitelist.isAllowed(from) || !CurrencyWhitelist.isAllowed(to)) {
                String msg = "Moneda no permitida. Permitidas: " + CurrencyWhitelist.allowed();
                System.out.println(msg);
                appendLog("[" + nowTs() + "] (WARN) " + msg + "  (entrada: " + fromInput + "→" + toInput + ")");
                return;
            }

            // Pedimos el monto usando el nombre legible
            String fromName = CurrencyNames.nameOf(from);
            double amount = leerMonto(sc, "Monto en " + fromName + ": ");

            // Convertir con base USD (cacheada)
            ExchangeResponse resp = getBaseUSD();
            double result = converter.convertUsingBase(resp, from, to, amount);

            // Nombres y formato de números
            String toName    = CurrencyNames.nameOf(to);
            String amountStr = NumberFormats.fmt(amount);
            String resultStr = NumberFormats.fmt(result);

            String lineaSimple = amountStr + " " + fromName + " = " + resultStr + " " + toName;
            System.out.println(lineaSimple);

            // Registrar con timestamp y siglas
            String log = "[" + nowTs() + "] " + lineaSimple + "  (" + from + "→" + to + ")";
            history.add(log);
            appendLog(log);

        } catch (Exception ex) {
            System.out.println("No se pudo convertir: " + ex.getMessage());
            appendLog("[" + nowTs() + "] (ERROR) Conversión libre fallida: " + ex.getMessage());
        }
    }

    private double leerMonto(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim().replace(",", ".");
            try {
                double v = Double.parseDouble(line);
                if (v < 0) {
                    System.out.println("Debe ser un número positivo.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido (use punto para decimales).");
            }
        }
    }

    private void mostrarHistorial() {
        if (history.isEmpty()) {
            System.out.println("Sin conversiones todavía.");
            return;
        }
        System.out.println("Historial de conversiones:");
        for (String h : history) {
            System.out.println("- " + h);
        }
        System.out.println();
        System.out.println("🗂  También quedan guardadas en: " + getLogPath());
    }

    /* ===================== util de logging ===================== */

    private static String nowTs() {
        return LocalDateTime.now().format(TS_FMT);
    }

    private static Path getLogPath() {
        // logs/conversiones-YYYYMMDD.log
        String fileName = "conversiones-" + LocalDate.now().format(DAY_FMT) + ".log";
        return LOG_DIR.resolve(fileName);
    }

    private static void appendLog(String line) {
        try {
            // asegurar carpeta
            Files.createDirectories(LOG_DIR);
            // escribir línea con salto final
            Files.writeString(
                    getLogPath(),
                    line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    CREATE, APPEND
            );
        } catch (IOException e) {
            // no interrumpimos la app; solo informamos en consola
            System.out.println("(WARN) No se pudo escribir el log: " + e.getMessage());
        }
    }
}
