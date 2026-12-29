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
    OJO_NOCTURNO(Tipo.OJOS, 5, true, "Ves en la oscuridad como si fuera de día.", f(20, 10, 5), f(0, 0, 0)),
    /** Los bloques a los que ve a través de las paredes, y los aumentos. */
    OJO_TACTICO(Tipo.OJOS, 8, true, "Zoom, y ves enemigos y cofres a través de las paredes.", f(40, 30, 20), f(24, 40, 64), f(4, 8, 16)),
    /** Los segundos bajo el agua no se cuentan: respira siempre. El número es lo que nada más rápido. */
    BRANQUIAS(Tipo.PULMONES, 6, true, "Respiras bajo el agua y donde no hay aire, como en la Luna.", f(40, 25, 10), f(0, 0.3f, 0.6f)),
    /** La vida con la que revives y los segundos que tarda en recargarse. */
    SEGUNDO_CORAZON(Tipo.CORAZON, 10, true, "Si mueres, arranca y revives ahí mismo.", f(0, 0, 0), f(0.3f, 0.6f, 1), f(600, 420, 240)),
    /** Lo que engorda de más cada comida. */
    DIGESTOR(Tipo.ESTOMAGO, 4, true, "Come solo de tu inventario en cuanto tienes hambre.", f(0, 0, 0), f(1, 1.5f, 2)),
    /** Los ticks entre curación y curación. */
    NANOBOTS(Tipo.SANGRE, 8, true, "Una nube de robots diminutos te cura sola.", f(0, 0, 0), f(80, 50, 25)),
    /** La armadura, la dureza y lo que aguantas los empujones. */
    PIEL_BLINDADA(Tipo.PIEL, 9, true, "Placas bajo la piel que paran los golpes.", f(0, 0, 0), f(4, 7, 10), f(1, 2, 4), f(0.1f, 0.2f, 0.4f)),
    /** Los segundos que dura y los que tarda en volver. */
    CAMUFLAJE(Tipo.PIEL, 10, false, "Te vuelves invisible unos segundos.", f(0, 0, 0), f(6, 10, 15), f(45, 35, 25)),
    /** Lo que le cabe y los FE que da cada segundo al andar. */
    COLUMNA_BATERIA(Tipo.COLUMNA, 8, false, "Una batería en cada vértebra, que se recarga al andar.", f(0, 0, 0), f(100_000, 250_000, 600_000), f(40, 100, 250)),
    /** Los bloques de salto de más y los que caes de más sin daño. */
    PIERNAS_RESORTE(Tipo.PIERNAS, 6, true, "Saltas más alto, siempre.", f(0, 0, 0), f(1, 2, 3), f(2, 4, 6)),
    /** Los bloques del supersalto y los segundos corriendo por la pared. */
    PIERNAS_TITANIO(Tipo.PIERNAS, 11, true, "Supersalto, sin daño al caer y corres por las paredes.", f(0, 0, 0), f(8, 13, 20), f(2, 3.5f, 6)),
    /** El daño de cada golpe y hasta dónde llega el salto. */
    CUCHILLAS_MANTIS(Tipo.BRAZOS, 13, true, "Dos cuchillas que salen de los antebrazos.", f(0, 0, 0), f(9, 13, 18), f(8, 12, 16)),
    /** El daño, lo deprisa que rompe la piedra y el radio del golpe en el suelo. */
    BRAZOS_GORILA(Tipo.BRAZOS, 13, true, "Puños que rompen la piedra y lanzan a los enemigos.", f(0, 0, 0), f(10, 15, 21), f(6, 9, 13), f(4, 5, 6.5f)),
    /** El daño y los bloques que alcanza el látigo, y lo lejos que llega al enganchar. */
    LATIGO_ENERGIA(Tipo.BRAZOS, 13, true, "Un hilo de energía que corta a todos los que tengas delante.", f(0, 0, 0), f(7, 10, 14), f(5, 6.5f, 8), f(12, 16, 22)),
    /** Los misiles de cada salva, los segundos que tarda en recargarse y el daño de cada uno. */
    LANZAMISILES(Tipo.ANTEBRAZO, 12, false, "Una salva de misiles que persiguen a sus blancos.", f(0, 0, 0), f(2, 4, 6), f(10, 8, 6), f(8, 10, 12)),
    /** Los segundos que dura y los que tarda en volver. */
    ACELERADOR(Tipo.CEREBRO, 16, false, "Cámara lenta: todo se frena menos tú.", f(0, 0, 0), f(4, 7, 10), f(40, 32, 25)),
    /** Lo mismo, y el daño de más y la vida que roba cada golpe. */
    BERSERKER(Tipo.CEREBRO, 16, false, "Furia: pegas y corres mucho más, y cada golpe te cura.", f(0, 0, 0), f(8, 12, 16), f(60, 50, 40), f(0.5f, 0.8f, 1.2f), f(0.1f, 0.2f, 0.3f)),
    /** Los bloques a los que llega, los segundos que dura y a cuántos más se contagia. */
    CUBIERTA_HACKEO(Tipo.CEREBRO, 13, false, "Hackea monstruos, torretas y puertas de hierro.", f(0, 0, 0), f(16, 24, 32), f(10, 16, 24), f(0, 2, 4));

    /** Lo que cabe en el cuerpo sin la columna. */
    public static final int BATERIA = 25_000;

    public final Tipo tipo;
    /** La humanidad que cuesta uno común; los de más calidad encajan mejor. */
    private final int coste;
    /** Si se puede apagar desde el panel. El camuflaje no: se usa con su tecla. */
    public final boolean interruptor;
    public final String resumen, id;
    private final float[] porSegundo;
    private final float[][] valores;

    Implante(Tipo tipo, int coste, boolean interruptor, String resumen, float[] porSegundo, float[]... valores) {
        this.tipo = tipo;
        this.coste = coste;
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

    /** La humanidad que se lleva: común entera, raro un 15 % menos y legendario un tercio menos. */
    public int coste(Calidad c) {
        return Math.round(coste * new float[] { 1, 0.85f, 0.66f }[c.ordinal()]);
    }

    /** Si es de los que tardan en volver a poderse usar: los segundos, según la calidad. */
    public float recarga(Calidad c) {
        return switch (this) {
            case SEGUNDO_CORAZON, LANZAMISILES -> valor(1, c);
            case CAMUFLAJE, ACELERADOR, BERSERKER -> valor(0, c) + valor(1, c);
            case CUBIERTA_HACKEO -> Cerebro.RECARGA_HACKEO / 20f;
            default -> 0;
        };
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
            case CUCHILLAS_MANTIS -> {
                l.add("Daño: " + n(0, c) + ", y la mitad a los de alrededor");
                l.add("Salto de caza: " + n(1, c) + " bloques");
                l.add("Cada golpe: " + Armas.FE_CUCHILLAS + " FE");
            }
            case BRAZOS_GORILA -> {
                l.add("Daño: " + n(0, c) + ", y salen volando");
                l.add("Rompen " + (q == 0 ? "piedra y hierro" : q == 1 ? "lo de un pico de hierro" : "hasta la obsidiana"));
                l.add("Golpe en el suelo: " + coma(valor(2, c)) + " bloques");
                l.add("Cada puñetazo: " + Armas.FE_GORILA + " FE");
            }
            case LATIGO_ENERGIA -> {
                l.add("Daño: " + n(0, c) + " a todos los que haya a " + coma(valor(1, c)) + " bloques");
                l.add("Enganche: " + n(2, c) + " bloques");
                l.add("Cada latigazo: " + Armas.FE_LATIGO + " FE");
            }
            case LANZAMISILES -> {
                l.add(n(0, c) + " misiles que persiguen, de " + n(2, c) + " de daño");
                l.add("No rompen bloques. Se recarga en " + n(1, c) + " s");
                l.add("Cada misil: " + Armas.FE_MISIL + " FE");
            }
            case ACELERADOR -> {
                l.add("Dura " + n(0, c) + " s y vuelve en " + n(1, c) + " s");
                l.add("Todo a " + Cerebro.RADIO_LENTO + " bloques va a la cuarta parte");
                l.add("Cada uso: " + Cerebro.FE_ACELERADOR + " FE");
            }
            case BERSERKER -> {
                l.add("Dura " + n(0, c) + " s y vuelve en " + n(1, c) + " s");
                l.add("Pegas un " + Math.round(valor(2, c) * 100) + " % más, y el " + Math.round(valor(3, c) * 100) + " % te cura");
                l.add("Cada uso: " + Cerebro.FE_BERSERKER + " FE. Luego te quedas agotado");
            }
            case CUBIERTA_HACKEO -> {
                l.add("Alcance: " + n(0, c) + " bloques. Dura " + n(1, c) + " s");
                l.add("Los monstruos se pelean entre ellos" + (q == 0 ? "" : ", y se contagia a " + n(2, c) + " más"));
                l.add("Apaga torretas y abre puertas de hierro");
                l.add("Cada hackeo: " + Cerebro.FE_HACKEO + " FE");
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
            case CUCHILLAS_MANTIS -> "Con la mano vacía: clic izquierdo corta, y clic derecho salta sobre tu presa";
            case BRAZOS_GORILA -> "Con la mano vacía: clic derecho agarra a un enemigo y otro clic lo lanza. Agachado, golpeas el suelo";
            case LATIGO_ENERGIA -> "Con la mano vacía: clic izquierdo, latigazo. Clic derecho engancha a uno y lo trae";
            case LANZAMISILES -> "Mantén %g para apuntar y suelta para disparar la salva";
            case ACELERADOR -> "Pulsa %x para frenar el mundo";
            case BERSERKER -> "Pulsa %n para enfurecerte";
            case CUBIERTA_HACKEO -> "Mira a un monstruo, una torreta o una puerta de hierro y pulsa %h";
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
