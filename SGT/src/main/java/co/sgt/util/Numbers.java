package co.sgt.util;

import co.sgt.service.AppException;

public final class Numbers {
    private Numbers() { }

    public static int parseQuantity(String text, String field) {
        String clean = text == null ? "" : text.trim();
        if (!clean.matches("\\d{1,7}")) {
            throw new AppException(field + " debe ser un número entero, sin signos.");
        }
        return Integer.parseInt(clean);
    }
}
