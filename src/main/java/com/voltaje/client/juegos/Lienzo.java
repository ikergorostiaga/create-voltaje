package com.voltaje.client.juegos;

import java.util.Arrays;

/**
 * La pantalla de la máquina recreativa: 96x84 píxeles con 32 colores, como las de antes. Los juegos pintan aquí, y lo mismo se ve
 * al jugar y en el mueble.
 */
public final class Lienzo {

    public static final int ANCHO = 96, ALTO = 84;

    /** Los colores, en 0xRRGGBB. */
    public static final int[] COLORES = { 0x080B14, 0x1D2433, 0x3E485C, 0x7C879B, 0xBFC8D6, 0xFFFFFF, 0xE8352E, 0x8E1B22, 0xF58A2A, 0xFFD23E, 0x46D44E, 0x1C7A33, 0x46E0F0, 0x1C7E9E, 0x2E62E8, 0x1A2C78,
            0xB04CE8, 0x5E2390, 0xFF7AC0, 0x8A5A32, 0x55351D, 0xF6C79A, 0x101A3A, 0x23306B, 0x4C4A98, 0x9A5AA8, 0xE0788E, 0xFFB27A, 0x0E3A2A, 0x2C9C8C, 0xC8F060, 0xFFF3B0 };
    public static final byte NEGRO = 0, NOCHE = 1, GRIS_O = 2, GRIS = 3, CLARO = 4, BLANCO = 5, ROJO = 6, GRANATE = 7, NARANJA = 8, AMARILLO = 9, VERDE = 10, VERDE_O = 11, CIAN = 12, CIAN_O = 13, AZUL = 14, AZUL_O = 15,
            MORADO = 16, MORADO_O = 17, ROSA = 18, MARRON = 19, MARRON_O = 20, PIEL = 21, CIELO_1 = 22, CIELO_2 = 23, CIELO_3 = 24, CIELO_4 = 25, CIELO_5 = 26, CIELO_6 = 27, BOSQUE = 28, MAR = 29, LIMA = 30, CREMA = 31;

    private static final String LETRAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!.:-+>/x?";
    /** Cada letra, de 3x5: quince bits, por filas. */
    private static final int[] BITS = {
            0b010101111101101, 0b110101110101110, 0b011100100100011, 0b110101101101110, 0b111100110100111, 0b111100110100100, 0b011100101101011, 0b101101111101101, 0b111010010010111, 0b001001001101010,
            0b101101110101101, 0b100100100100111, 0b101111111101101, 0b110101101101101, 0b010101101101010, 0b110101110100100, 0b010101101111011, 0b110101110101101, 0b011100010001110, 0b111010010010010,
            0b101101101101111, 0b101101101101010, 0b101101111111101, 0b101101010101101, 0b101101010010010, 0b111001010100111, 0b111101101101111, 0b010110010010111, 0b110001010100111, 0b110001010001110,
            0b101101111001001, 0b111100110001110, 0b011100111101111, 0b111001010010010, 0b111101111101111, 0b111101111001110, 0b010010010000010, 0b000000000000010, 0b000010000010000, 0b000000111000000,
            0b000010111010000, 0b100010001010100, 0b001001010100100, 0b000101010101000, 0b110001010000010 };

    public final byte[] p = new byte[ANCHO * ALTO];

    public void limpiar(byte c) {
        Arrays.fill(p, c);
    }

    public void punto(int x, int y, byte c) {
        if (x >= 0 && y >= 0 && x < ANCHO && y < ALTO)
            p[y * ANCHO + x] = c;
    }

    public byte lee(int x, int y) {
        return x >= 0 && y >= 0 && x < ANCHO && y < ALTO ? p[y * ANCHO + x] : 0;
    }

    public void caja(int x, int y, int w, int h, byte c) {
        for (int j = Math.max(0, y); j < Math.min(ALTO, y + h); j++)
            for (int i = Math.max(0, x); i < Math.min(ANCHO, x + w); i++)
                p[j * ANCHO + i] = c;
    }

    public void marco(int x, int y, int w, int h, byte c) {
        caja(x, y, w, 1, c);
        caja(x, y + h - 1, w, 1, c);
        caja(x, y, 1, h, c);
        caja(x + w - 1, y, 1, h, c);
    }

    /** Un ladrillo con su brillo arriba a la izquierda y su sombra abajo a la derecha. */
    public void bloque(int x, int y, int w, int h, byte luz, byte color, byte sombra) {
        caja(x, y, w, h, color);
        caja(x, y, w - 1, 1, luz);
        caja(x, y, 1, h - 1, luz);
        caja(x + 1, y + h - 1, w - 1, 1, sombra);
        caja(x + w - 1, y + 1, 1, h - 1, sombra);
    }

    /** Un dibujo escrito con letras: cada una es un color de la clave, y el punto no se pinta. */
    public void dibujo(int x, int y, String[] filas, String clave, byte... colores) {
        for (int j = 0; j < filas.length; j++)
            for (int i = 0; i < filas[j].length(); i++) {
                int k = clave.indexOf(filas[j].charAt(i));
                if (k >= 0)
                    punto(x + i, y + j, colores[k]);
            }
    }

    public static int ancho(String s) {
        return s.length() * 4 - 1;
    }

    public void texto(String s, int x, int y, byte c) {
        texto(s, x, y, c, 1);
    }

    public void texto(String s, int x, int y, byte c, int escala) {
        for (int n = 0; n < s.length(); n++, x += 4 * escala) {
            int k = LETRAS.indexOf(s.charAt(n));
            if (k < 0)
                continue;
            for (int b = 0; b < 15; b++)
                if ((BITS[k] >> 14 - b & 1) != 0)
                    caja(x + b % 3 * escala, y + b / 3 * escala, escala, escala, c);
        }
    }

    /** Con una sombra negra debajo, para que se lea encima de lo que sea. */
    public void rotulo(String s, int y, byte c) {
        int x = (ANCHO - ancho(s)) / 2;
        for (int i = -1; i <= 1; i++)
            for (int j = -1; j <= 1; j++)
                texto(s, x + i, y + j, NEGRO);
        texto(s, x, y, c);
    }

    public void centrado(String s, int y, byte c, int escala) {
        texto(s, (ANCHO - ancho(s) * escala - escala + 1) / 2, y, c, escala);
    }

    // ------------------------------------------------------------------ para mandarla por la red

    /** Lo pintado, apretado: cuántos seguidos hay de cada color. */
    public byte[] apretar() {
        byte[] r = new byte[p.length * 2];
        int n = 0;
        for (int i = 0; i < p.length;) {
            int k = 1;
            while (k < 255 && i + k < p.length && p[i + k] == p[i])
                k++;
            r[n++] = (byte) k;
            r[n++] = p[i];
            i += k;
        }
        return Arrays.copyOf(r, n);
    }

    public void soltar(byte[] r) {
        int i = 0;
        for (int n = 0; n + 1 < r.length && i < p.length; n += 2)
            for (int k = r[n] & 255; k > 0 && i < p.length; k--)
                p[i++] = (byte) Math.floorMod(r[n + 1], COLORES.length);
    }
}
