package com.voltaje.enjambre.caza;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Los cazadores: cuánto llama la atención un enjambre que come mucho, y lo que pasa cuando llama demasiada. */
public final class Caza {

    public static final ResourceKey<DamageType> ELECTRICO = ResourceKey.create(Registries.DAMAGE_TYPE, VoltajeEnjambre.rl("electrico"));
    /** La tregua que dejan después de venir: un día. */
    public static final int TREGUA = 24_000;
    /** Lo que llama la atención cada punto de masa. */
    private static final float POR_MASA = 0.035f;

    private Caza() {
    }

    public static DamageSource electrico(Level l, @Nullable Entity de) {
        return new DamageSource(l.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ELECTRICO), de, de);
    }

    private static boolean activos(ServerLevel l) {
        return l.getGameRules().getBoolean(EnjambreRegistro.CAZADORES) && l.getDifficulty() != Difficulty.PEACEFUL;
    }

    /** Ha comido: se nota más cuanto más se lleva, y menos bajo tierra. */
    public static void comer(ServerPlayer p, Cuerpo c, float masa) {
        if (p.isCreative() || c.tregua > 0 || !activos(p.serverLevel()))
            return;
        llamar(p, c, Math.min(4, masa * POR_MASA) * (p.level().canSeeSky(p.blockPosition().above()) ? 1 : 0.4f));
    }

    public static void llamar(ServerPlayer p, Cuerpo c, float n) {
        float antes = c.atencion;
        c.atencion = Math.min(100, c.atencion + n);
        if (antes < 50 && c.atencion >= 50)
            Cuerpo.decir(p, "Alguien nos ha visto comer. Nos están buscando");
        else if (antes < 85 && c.atencion >= 85)
            Cuerpo.decir(p, "Están muy cerca. Con la forma de un animal, o hechos un charco, nos perderán el rastro");
        if ((int) antes != (int) c.atencion)
            c.avisar();
    }

    public static void tick(ServerPlayer p, Cuerpo c) {
        if (c.calambre > 0) {
            c.calambre--;
            // hecho un charco, la red se queda en el suelo
            if (c.liquido || c.calambre == 0) {
                c.calambre = 0;
                c.avisar();
            }
        }
        if (c.tregua > 0)
            c.tregua--;
        if (p.tickCount % 20 != 0)
            return;
        if (c.atencion > 0 && c.atencion < 100) {
            boolean oculto = c.liquido || !c.criatura.isEmpty();
            float antes = c.atencion;
            c.atencion = Math.max(0, c.atencion - (oculto ? 0.6f : 0.004f));
            if ((int) antes != (int) c.atencion)
                c.avisar();
        }
        if (c.atencion >= 100 && activos(p.serverLevel()) && c.entero() && p.level().dimensionType().hasSkyLight() && !p.level().dimensionType().hasCeiling() && p.level().canSeeSky(p.blockPosition().above()))
            venir(p, c);
    }

    /** Cae una patrulla alrededor. Cuanto más sepa hacer, más son. */
    public static List<CazadorEntity> venir(ServerPlayer p, Cuerpo c) {
        ServerLevel l = p.serverLevel();
        int sabe = 0;
        for (int n : c.niveles)
            sabe += n;
        int cuantos = 3 + (sabe >= 12 ? 1 : 0) + (sabe >= 26 ? 1 : 0) + (c.nivel(Habilidad.TITAN) > 0 ? 2 : 0);
        List<CazadorEntity> r = new ArrayList<>();
        double gira = p.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < cuantos; i++) {
            double a = gira + i * Math.PI * 2 / cuantos, d = 9 + p.getRandom().nextDouble() * 5;
            BlockPos q = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(p.getX() + Math.cos(a) * d, p.getY(), p.getZ() + Math.sin(a) * d));
            CazadorEntity e = new CazadorEntity(EnjambreRegistro.CAZADOR.get(), l);
            e.tipo(i == 0 ? CazadorEntity.CAPITAN : i % 2 == 0 ? CazadorEntity.PORRA : CazadorEntity.RIFLE);
            e.moveTo(q.getX() + 0.5, Math.max(q.getY(), p.getY()) + 26 + i * 5, q.getZ() + 0.5, (float) Math.toDegrees(a) + 90, 0);
            e.cae(true);
            e.setTarget(p);
            l.addFreshEntity(e);
            r.add(e);
        }
        c.atencion = 0;
        c.tregua = TREGUA;
        c.avisar();
        radio(p, "Objetivo a la vista. Usad las armas eléctricas, es lo único que le duele");
        c.decir(30, "¡Cazadores! Sus armas son eléctricas. La piel de cobre nos protege");
        Ataques.sonar(p, EnjambreRegistro.SON_ALARMA.get(), 1, 1);
        Logros.dar(p, "cazados");
        return r;
    }

    /** Lo que se oye por la radio de los cazadores. */
    static void radio(ServerPlayer p, String que) {
        p.sendSystemMessage(Component.literal("[Contención] ").withStyle(ChatFormatting.GOLD).append(Component.literal(que).withStyle(ChatFormatting.GRAY)));
    }

    /** Ha caído uno: si era el último, se acabó. */
    static void caido(ServerPlayer p, CazadorEntity e) {
        if (Cuerpo.alien(p) == null)
            return;
        boolean quedan = !p.level().getEntitiesOfClass(CazadorEntity.class, p.getBoundingBox().inflate(70), x -> x != e && x.isAlive() && !x.sube()).isEmpty();
        if (quedan) {
            if (e.tipo() == CazadorEntity.CAPITAN)
                radio(p, "¡Ha caído el capitán! Seguid disparando");
            return;
        }
        radio(p, "Patrulla perdida. Repito: patrulla perdida…");
        Cuerpo.decir(p, "No queda ninguno. Tardarán en volver");
        Logros.dar(p, "patrulla");
    }

    public static void calambre(ServerPlayer p, Cuerpo c, int dura) {
        // la piel de cobre se lo lleva al suelo
        if (c.lleva(com.voltaje.enjambre.ser.Materia.COBRE) || c.nivel(Habilidad.CONDUCTOR) >= 2)
            dura /= 3;
        c.calambre = dura;
        c.absorbe = false;
        p.hurt(electrico(p.level(), null), 2);
        Cuerpo.decir(p, c.sabe(Habilidad.LIQUIDO) ? "¡Una red! Hechos un charco se nos escurre" : "¡Una red eléctrica! No podemos movernos");
        c.avisar();
    }

    /** Cuánto del daño eléctrico le llega. */
    public static float deja(Cuerpo c) {
        float k = c.nivel(Habilidad.CONDUCTOR) >= 2 ? 0.6f : c.sabe(Habilidad.CONDUCTOR) ? 1 : 1.4f;
        return c.lleva(com.voltaje.enjambre.ser.Materia.COBRE) ? k * 0.35f : k;
    }

    /** El módulo de un cazador: les borra lo que saben de nosotros. */
    public static boolean borrar(Player p) {
        Cuerpo c = Cuerpo.alien(p);
        if (c == null || !(p instanceof ServerPlayer sp))
            return false;
        c.atencion = 0;
        c.tregua = Math.max(c.tregua, TREGUA);
        c.avisar();
        Cuerpo.decir(p, "Hemos entrado en su radio y borrado nuestro rastro. Un día de tranquilidad");
        Ataques.sonar(p, EnjambreRegistro.SON_RADIO.get(), 1, 0.8f);
        Logros.dar(sp, "borrar");
        return true;
    }
}
