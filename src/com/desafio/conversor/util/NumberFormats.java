package com.desafio.conversor.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class NumberFormats {
    private static final ThreadLocal<DecimalFormat> DF = ThreadLocal.withInitial(() -> {
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(new Locale("es", "CL"));
        sym.setGroupingSeparator('.');  // 1.234
        sym.setDecimalSeparator(',');   // 1,23

        DecimalFormat df = new DecimalFormat("#,##0.####", sym);
        df.setMinimumFractionDigits(0);
        df.setMaximumFractionDigits(4);
        df.setGroupingUsed(true);
        return df;
    });

    public static String fmt(double value) {
        return DF.get().format(value);
    }
}
