package com.voltaje.display;

/** Números bonitos para las pantallas: 1.234.567 */
public final class Formato {
    private Formato() {
    }

    public static String miles(long n) {
        return String.format(java.util.Locale.ROOT, "%,d", n).replace(',', '.');
    }
}
