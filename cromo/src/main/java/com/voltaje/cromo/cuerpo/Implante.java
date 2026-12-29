package com.voltaje.cromo.cuerpo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoItems;

import net.minecraft.world.item.Item;

/**
 * Los implantes: a qué parte van, la energía que gastan y sus números en cada calidad (común, raro y legendario). El orden no se guarda, solo el
 * nombre: se pueden meter otros en medio.
 */
public enum Implante {

    /** Ver de noche. Los números: nada (el raro quita la ceguera y el legendario también la oscuridad). */
    OJO_NOCTURNO(Tipo.OJOS, true, "Ves en la oscuridad como si fuera de día.", f(20, 10, 5), f(0, 0, 0)),
    /** Los bloques a los que ve a través de las paredes, y los aumentos. */
    OJO_TACTICO(Tipo.OJOS, true, "Zoom, y ves enemigos y cofres a través de las paredes.", f(40, 30, 20), f(24, 40, 64), f(4, 8, 16)),
    /** Los segundos bajo el agua no se cuentan: respira siempre. El número es lo que nada más rápido. */
    BRANQUIAS(Tipo.PULMONES, true, "Respiras bajo el agua y donde no hay aire, como en la Luna.", f(40, 25, 10), f(0, 0.3f, 0.6f)),
    /** La vida con la que revives y los segundos que tarda en recargarse. */
    SEGUNDO_CORAZON(Tipo.CORAZON, true, "Si mueres, arranca y revives ahí mismo.", f(0, 0, 0), f(0.3f, 0.6f, 1), f(600, 420, 240)),
    /** Lo que engorda de más cada comida. */
    DIGESTOR(Tipo.ESTOMAGO, true, "Come solo de tu inventario en cuanto tienes hambre.", f(0, 0, 0), f(1, 1.5f, 2)),
    /** Los ticks entre curación y curación. */
    NANOBOTS(Tipo.SANGRE, true, "Una nube de robots diminutos te cura sola.", f(0, 0, 0), f(80, 50, 25)),
    /** La armadura, la dureza y lo que aguantas los empujones. */
    PIEL_BLINDADA(Tipo.PIEL, true, "Placas bajo la piel que paran los golpes.", f(0, 0, 0), f(4, 7, 10), f(1, 2, 4), f(0.1f, 0.2f, 0.4f)),
    /** Los segundos que dura y los que tarda en volver. */
    CAMUFLAJE(Tipo.PIEL, false, "Te vuelves invisible unos segundos.", f(0, 0, 0), f(6, 10, 15), f(45, 35, 25)),
    /** Lo que le cabe y los FE que da cada segundo al andar. */
    COLUMNA_BATERIA(Tipo.COLUMNA, false, "Una batería en cada vértebra, que se recarga al andar.", f(0, 0, 0), f(100_000, 250_000, 600_000), f(40, 100, 250)),
    /** Los bloques de salto de más y los que caes de más sin daño. */
    PIERNAS_RESORTE(Tipo.PIERNAS, true, "Saltas más alto, siempre.", f(0, 0, 0), f(1, 2, 3), f(2, 4, 6)),
    /** Los bloques del supersalto y los segundos corriendo por la pared. */
    PIERNAS_TITANIO(Tipo.PIERNAS, true, "Supersalto, sin daño al caer y corres por las paredes.", f(0, 0, 0), f(8, 13, 20), f(2, 3.5f, 6));

    /** Lo que cabe en el cuerpo sin la columna. */
    public static final int BATERIA = 25_000;

    public final Tipo tipo;
    /** Si se puede apagar desde el panel. El camuflaje no: se usa con su tecla. */
    public final boolean interruptor;
    public final String resumen, id;
    private final float[] porSegundo;
    private final float[][] valores;

    Implante(Tipo tipo, boolean interruptor, String resumen, float[] porSegundo, float[]... valores) {
        this.tipo = tipo;
        this.interruptor = interruptor;
        this.resumen = resumen;
        this.porSegundo = porSegundo;
        this.valores = valores;
        this.id = name().toLowerCase(Locale.ROOT);
    }

    private static float[] f(float... v) {
        return v;
    }

    /** El número {@code n} de este implante en esa calidad. */
    public float valor(int n, Calidad c) {
        return valores[n][c.ordinal()];
    }

    /** Los FE que gasta cada segundo mientras está encendido. */
    public int gasto(Calidad c) {
        return Math.round(porSegundo[c.ordinal()]);
    }

    public Item item() {
        return CromoItems.IMPLANTES.get(this).get();
    }

    @Nullable
    public static Implante de(String id) {
        for (Implante i : values())
            if (i.id.equalsIgnoreCase(id))
                return i;
        return null;
    }

    /** Sus números, para el objeto y para la pantalla del cuerpo. */
    public List<String> datos(Calidad c) {
        List<String> l = new ArrayList<>();
        int q = c.ordinal();
        switch (this) {
            case OJO_NOCTURNO -> {
                if (q >= 1)
                    l.add(q == 1 ? "La ceguera no te afecta" : "Ni la ceguera ni la oscuridad te afectan");
            }
            case OJO_TACTICO -> {
                l.add("Ve a través de las paredes: " + n(0, c) + " bloques");
                l.add("Zoom: x" + n(1, c) + " (la rueda lo cambia)");
            }
            case BRANQUIAS -> {
                l.add("Aire sin límite");
                if (q > 0)
                    l.add("Nadas un " + Math.round(valor(0, c) * 100) + " % más rápido");
            }
            case SEGUNDO_CORAZON -> {
                l.add("Revives con el " + Math.round(valor(0, c) * 100) + " % de la vida");
                l.add("Se recarga en " + Math.round(valor(1, c) / 60) + " minutos");
                l.add("Cada arranque: " + CuerpoEventos.FE_CORAZON + " FE");
            }
            case DIGESTOR -> {
                l.add("Empieza por la peor comida, y no te sienta mal");
                if (q > 0)
                    l.add("La comida llena un " + Math.round((valor(0, c) - 1) * 100) + " % más");
                if (q == 2)
                    l.add("Sin comida, la hace con energía");
            }
            case NANOBOTS -> {
                l.add("Medio corazón cada " + coma(valor(0, c) / 20) + " s");
                l.add(q == 0 ? "Paran 5 s si te pegan" : q == 1 ? "En combate curan a la mitad" : "Curan también en combate");
                l.add("Cada curación: " + CuerpoEventos.feNanobots(c) + " FE");
            }
            case PIEL_BLINDADA -> {
                l.add("Armadura: +" + n(0, c) + ", dureza: +" + n(1, c));
                l.add("Los golpes te empujan un " + Math.round(valor(2, c) * 100) + " % menos");
                l.add("Cada golpe: " + CuerpoEventos.FE_GOLPE + " FE por punto de daño");
            }
            case CAMUFLAJE -> {
                l.add("Dura " + n(0, c) + " s y vuelve en " + n(1, c) + " s");
                l.add("Los monstruos te pierden de vista");
                l.add("Cada uso: " + CuerpoEventos.feCamuflaje(c) + " FE. Si pegas, se acaba");
            }
            case COLUMNA_BATERIA -> {
                l.add("Batería del cuerpo: " + miles(Math.round(valor(0, c))) + " FE");
                l.add("Al andar: +" + n(1, c) + " FE/s");
            }
            case PIERNAS_RESORTE -> {
                l.add("Salto: +" + n(0, c) + (q == 0 ? " bloque" : " bloques"));
                l.add("Caes " + n(1, c) + " bloques más sin daño");
                l.add("Cada salto: " + CuerpoEventos.FE_SALTO + " FE");
            }
            case PIERNAS_TITANIO -> {
                l.add("Supersalto: " + n(0, c) + " bloques (" + CuerpoEventos.feSupersalto(c) + " FE)");
                l.add("Por las paredes: " + coma(valor(1, c)) + " s seguidos");
                l.add("Caer no te hace daño: " + CuerpoEventos.FE_CAIDA + " FE por bloque");
            }
        }
        if (gasto(c) > 0)
            l.add("Gasta " + gasto(c) + " FE/s");
        return l;
    }

    /** Cómo se usa, si hay que hacer algo. */
    @Nullable
    public String uso() {
        return switch (this) {
            case OJO_TACTICO -> "Mantén %z para mirar de cerca";
            case CAMUFLAJE -> "Pulsa %v para desaparecer";
            case PIERNAS_TITANIO -> "Agáchate un segundo y salta. Corre pegado a una pared para subirte a ella";
            default -> null;
        };
    }

    private String n(int cual, Calidad c) {
        return String.valueOf(Math.round(valor(cual, c)));
    }

    /** Con coma decimal, y sin ella si es entero. */
    public static String coma(float v) {
        return v == Math.round(v) ? String.valueOf(Math.round(v)) : String.format(Locale.ROOT, "%.1f", v).replace('.', ',');
    }

    /** 250000 → 250.000 */
    public static String miles(int v) {
        return String.format(Locale.ROOT, "%,d", v).replace(',', '.');
    }
}
