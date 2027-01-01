package com.voltaje.enjambre.ser;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;

/** La piel que se adapta: cubrirse de una materia que ya conoce, y que lo de fuera rebote, resbale o arda. */
public final class Piel {

    /** Lo que gasta cubrirse, por orden de las materias. La aleación es el cuerpo de siempre. */
    private static final int[] COSTE = { 0, 24, 24, 10, 14, 14, 14, 6, 10, 5, 8, 3, 4, 4, 3, 1 };
    public static final int MASA = 5;
    /** Con qué se responde a cada cosa, de mejor a peor. */
    private static final Materia[] FUEGO = { Materia.NETHERITA, Materia.FUEGO, Materia.OBSIDIANA }, BOMBA = { Materia.OBSIDIANA, Materia.NETHERITA }, FLECHA = { Materia.CRISTAL, Materia.DIAMANTE, Materia.ACERO, Materia.HIERRO, Materia.ENDER },
            CAIDA = { Materia.SLIME }, RAYO = { Materia.COBRE }, MAGIA = { Materia.ORO }, GOLPE = { Materia.NETHERITA, Materia.DIAMANTE, Materia.ACERO, Materia.HIERRO, Materia.ENDER, Materia.PIEDRA };

    private Piel() {
    }

    public static int coste(Materia m) {
        return COSTE[m.ordinal()];
    }

    public static MutableComponent texto(Materia m) {
        return Component.translatable("piel.voltaje_enjambre." + m.id);
    }

    public static boolean puede(Cuerpo c, Materia m) {
        return c.sabe(Habilidad.PIEL) && m != Materia.ALEACION && c.conoce(m) && c.tiene(m) >= coste(m) && c.masa > MASA + 1;
    }

    /** Se la pone; con la misma otra vez, se la quita. */
    public static boolean poner(ServerPlayer p, Cuerpo c, @Nullable Materia m) {
        if (m == null || m == Materia.ALEACION || c.piel == m.ordinal()) {
            if (c.piel < 0)
                return false;
            mudar(p, c, -1);
            return true;
        }
        boolean gratis = p.hasInfiniteMaterials();
        if (!gratis && !puede(c, m) || gratis && !c.sabe(Habilidad.PIEL))
            return false;
        if (!gratis) {
            c.materias[m.ordinal()] -= coste(m);
            c.masa -= MASA;
        }
        mudar(p, c, m.ordinal());
        Logros.dar(p, "piel");
        return true;
    }

    private static void mudar(ServerPlayer p, Cuerpo c, int cual) {
        c.pielAntes = c.piel;
        c.piel = cual;
        c.muda = 0;
        c.avisar();
        CuerpoEventos.fuerza(p, c);
        Ataques.sonar(p, EnjambreRegistro.SON_PIEL.get(), 0.9f, 0.95f + p.getRandom().nextFloat() * 0.1f);
    }

    @Nullable
    private static Materia[] remedio(DamageSource s) {
        if (s.is(DamageTypeTags.IS_LIGHTNING))
            return RAYO;
        if (s.is(DamageTypeTags.IS_FIRE))
            return FUEGO;
        if (s.is(DamageTypeTags.IS_EXPLOSION))
            return BOMBA;
        if (s.is(DamageTypeTags.IS_PROJECTILE))
            return FLECHA;
        if (s.is(DamageTypeTags.IS_FALL))
            return CAIDA;
        if (s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.SONIC_BOOM) || s.is(DamageTypes.DRAGON_BREATH))
            return MAGIA;
        return s.getDirectEntity() != null ? GOLPE : null;
    }

    /** Con el segundo nivel se pone sola la que mejor le viene a lo que le está haciendo daño. */
    static void adaptar(ServerPlayer p, Cuerpo c, DamageSource s) {
        if (c.nivel(Habilidad.PIEL) < 2 || c.muda < 60)
            return;
        Materia[] r = remedio(s);
        if (r == null)
            return;
        for (Materia m : r)
            if (c.piel == m.ordinal())
                return;
        for (Materia m : r)
            if (puede(c, m)) {
                poner(p, c, m);
                Cuerpo.decir(p, Component.literal("Nos adaptamos. ").append(texto(m)));
                Logros.dar(p, "adaptado");
                return;
            }
    }

    /** La parte del golpe que pasa. */
    static float deja(Cuerpo c, DamageSource s) {
        Materia m = c.piel();
        if (m == null)
            return 1;
        boolean fuego = s.is(DamageTypeTags.IS_FIRE), bomba = s.is(DamageTypeTags.IS_EXPLOSION), flecha = s.is(DamageTypeTags.IS_PROJECTILE), caida = s.is(DamageTypeTags.IS_FALL), magia = remedio(s) == MAGIA,
                golpe = !fuego && !bomba && !flecha && !caida && !magia && s.getDirectEntity() != null;
        return switch (m) {
            case PIEDRA -> golpe || flecha ? 0.85f : bomba ? 0.8f : 1;
            case ORGANICO, CARBON -> fuego ? 1.6f : 1;
            case HIERRO -> golpe || flecha ? 0.72f : 1;
            case ORO -> magia ? 0.3f : 1;
            case CRISTAL -> flecha ? 0.5f : golpe ? 1.1f : 1;
            case SLIME -> caida ? 0 : golpe ? 0.9f : 1;
            case ACERO -> golpe || flecha ? 0.62f : 1;
            case DIAMANTE -> golpe ? 0.58f : flecha ? 0.45f : 1;
            case OBSIDIANA -> bomba ? 0 : fuego ? 0.4f : golpe || flecha ? 0.8f : 1;
            case FUEGO -> fuego ? 0 : 1;
            case NETHERITA -> fuego ? 0 : golpe || flecha || bomba ? 0.55f : 1;
            default -> 1;
        };
    }
}
