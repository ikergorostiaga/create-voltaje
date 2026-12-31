package com.voltaje.cromo.ciber;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * El código de un nodo: una tabla de pares y las secuencias que hay que meter. Se elige primero de la fila de arriba, luego de la columna en la que
 * se ha caído, luego de la fila, y así. Todo sale de un número, de modo que la pantalla y el servidor ven la misma tabla.
 */
public final class Brecha {

    public static final String[] CODIGOS = { "1C", "55", "BD", "E9", "7A", "FF" };
    /** Por dificultad: qué trozo del camino bueno es cada secuencia. */
    private static final int[][][] TROZOS = { { { 0, 2 }, { 2, 5 } }, { { 0, 2 }, { 2, 4 }, { 3, 6 } }, { { 0, 2 }, { 1, 4 }, { 3, 6 } }, { { 0, 3 }, { 2, 5 }, { 3, 7 } }, { { 0, 3 }, { 2, 5 }, { 3, 7 } } };

    public final int dificultad, lado, hueco, segundos;
    public final int[] tabla;
    public final int[][] secuencias;
    /** Un camino que las mete todas (para las pruebas y para la ayuda). */
    public final int[] solucion;

    public Brecha(long semilla, int dificultad) {
        this.dificultad = Mth.clamp(dificultad, 0, TROZOS.length - 1);
        RandomSource r = RandomSource.create(semilla ^ 0x5DEECE66DL);
        int[][] trozos = TROZOS[this.dificultad];
        lado = this.dificultad < 2 ? 5 : 6;
        hueco = trozos[trozos.length - 1][1];
        segundos = 50 - this.dificultad * 5;
        tabla = new int[lado * lado];
        for (int i = 0; i < tabla.length; i++)
            tabla[i] = r.nextInt(this.dificultad < 2 ? 5 : 6);
        solucion = camino(r);
        secuencias = new int[trozos.length][];
        for (int k = 0; k < trozos.length; k++) {
            secuencias[k] = new int[trozos[k][1] - trozos[k][0]];
            for (int i = 0; i < secuencias[k].length; i++)
                secuencias[k][i] = tabla[solucion[trozos[k][0] + i]];
        }
    }

    private int[] camino(RandomSource r) {
        while (true) {
            int[] c = new int[hueco];
            int linea = 0, n = 0;
            for (; n < hueco; n++) {
                int casilla = -1;
                for (int k = 0; k < 20 && casilla < 0; k++) {
                    int o = r.nextInt(lado), x = n % 2 == 0 ? linea * lado + o : o * lado + linea;
                    if (!usada(c, n, x))
                        casilla = x;
                }
                if (casilla < 0)
                    break;
                c[n] = casilla;
                linea = n % 2 == 0 ? casilla % lado : casilla / lado;
            }
            if (n == hueco)
                return c;
        }
    }

    private static boolean usada(int[] c, int n, int x) {
        for (int i = 0; i < n; i++)
            if (c[i] == x)
                return true;
        return false;
    }

    /** Si después de esas elecciones se puede coger esa casilla. */
    public boolean vale(List<Integer> elegidas, int casilla) {
        int n = elegidas.size();
        if (n >= hueco || casilla < 0 || casilla >= tabla.length || elegidas.contains(casilla))
            return false;
        if (n == 0)
            return casilla < lado;
        int antes = elegidas.get(n - 1);
        return n % 2 == 1 ? casilla % lado == antes % lado : casilla / lado == antes / lado;
    }

    /** Qué secuencias están ya metidas: un bit por cada una. */
    public int hechas(List<Integer> elegidas) {
        int m = 0;
        for (int k = 0; k < secuencias.length; k++) {
            int[] s = secuencias[k];
            for (int i = 0; i + s.length <= elegidas.size(); i++) {
                boolean bien = true;
                for (int j = 0; j < s.length && bien; j++)
                    bien = tabla[elegidas.get(i + j)] == s[j];
                if (bien) {
                    m |= 1 << k;
                    break;
                }
            }
        }
        return m;
    }

    /** Lo mismo, pero comprobando antes que cada paso era legal: es lo que usa el servidor. -1 si hay trampa. */
    public int comprobar(List<Integer> elegidas) {
        java.util.ArrayList<Integer> l = new java.util.ArrayList<>();
        for (int c : elegidas) {
            if (!vale(l, c))
                return -1;
            l.add(c);
        }
        return hechas(l);
    }

    public boolean todas(int mascara) {
        return mascara == (1 << secuencias.length) - 1;
    }
}
