package com.voltaje.vehiculo;

import java.util.List;

import com.voltaje.VoltajeComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Los vehículos que se pueden mejorar en un taller: cada mejora tiene tres niveles y todas caben en un número, dos bits cada una. */
public interface Mejorable {

    enum Mejora {
        MOTOR("Motor", "Corre más y sale más fuerte"), TURBO("Turbo", "Con la tecla de correr, un acelerón"), RUEDAS("Ruedas", "Gira mejor y no resbala"), BATERIA("Batería", "Llega más lejos");

        public final String nombre, texto;

        Mejora(String nombre, String texto) {
            this.nombre = nombre;
            this.texto = texto;
        }
    }

    int MAXIMO = 3;

    int mejoras();

    void mejoras(int todas);

    default int nivel(Mejora m) {
        return nivel(mejoras(), m);
    }

    default void nivel(Mejora m, int n) {
        int b = m.ordinal() * 2;
        mejoras(mejoras() & ~(3 << b) | (n & 3) << b);
    }

    static int nivel(int todas, Mejora m) {
        return todas >> m.ordinal() * 2 & 3;
    }

    /** Cuánto más corre con ese motor. */
    default float motor() {
        return 1 + 0.12f * nivel(Mejora.MOTOR);
    }

    /** Cuánto más gira y se agarra con esas ruedas. */
    default float ruedas() {
        return 1 + 0.12f * nivel(Mejora.RUEDAS);
    }

    static int conBateria(int capacidad, int todas) {
        return (int) Math.min(Integer.MAX_VALUE, capacidad * (1 + 0.5 * nivel(todas, Mejora.BATERIA)));
    }

    /** Lo que corre ahora mismo sin turbo, en bloques por tick: para enseñarlo en el taller. */
    float velocidadMaxima();

    // ------------------------------------------------------------------ guardado en su objeto

    static int de(ItemStack s) {
        return s.getOrDefault(VoltajeComponents.MEJORAS.get(), 0);
    }

    static void guardar(ItemStack s, int todas) {
        if (todas != 0)
            s.set(VoltajeComponents.MEJORAS.get(), todas);
    }

    static void ayuda(ItemStack s, List<Component> t) {
        int todas = de(s);
        if (todas == 0)
            return;
        StringBuilder b = new StringBuilder();
        for (Mejora m : Mejora.values())
            if (nivel(todas, m) > 0)
                b.append(b.isEmpty() ? "" : " · ").append(m.nombre).append(' ').append("I".repeat(nivel(todas, m)));
        t.add(Component.literal(b.toString()).withStyle(ChatFormatting.GOLD));
    }
}
