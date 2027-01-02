package co.sgt.util;

import co.sgt.service.AppException;
import java.text.NumberFormat;
import java.util.Locale;

public final class Money {
    private static final Locale CO = Locale.forLanguageTag("es-CO");

    private Money() { }

    public static String format(long pesos) {
        return "$ " + NumberFormat.getIntegerInstance(CO).format(pesos);
    }

    /** Acepta 3500 o 3.500. Rechaza decimales para no inflar precios por error. */
    public static long parse(String text) {
        String clean = text == null ? "" : text.replace("$", "").trim();
        if (!clean.matches("\\d{1,12}|\\d{1,3}(\\.\\d{3}){1,3}")) {
            throw new AppException("Precio no válido. Escribe pesos sin decimales, por ejemplo 3500.");
        }
        return Long.parseLong(clean.replace(".", ""));
    }
}
