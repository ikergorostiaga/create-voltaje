package com.voltaje.enjambre.ser;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** El segundo núcleo: guarda masa aparte y, cuando destrozan el cuerpo, lo rehace en el sitio. */
public final class Nucleo {

    /** Lo que tarda en juntar las piezas, y la masa guardada que hace falta como poco. */
    public static final int DURA = 90;
    public static final float HACE_FALTA = 20;

    private Nucleo() {
    }

    /** Le han destrozado: si tiene masa guardada, no se muere. */
    static boolean salvar(ServerPlayer p, Cuerpo c) {
        if (!c.sabe(Habilidad.NUCLEO) || c.reserva < HACE_FALTA || c.nucleo > 0)
            return false;
        int n = c.nivel(Habilidad.NUCLEO);
        ServerLevel l = p.serverLevel();
        Ataques.soltar(p, c);
        p.setHealth(p.getMaxHealth());
        p.clearFire();
        p.removeAllEffects();
        p.stopRiding();
        c.liquido = c.absorbe = c.titan = false;
        c.calambre = 0;
        c.criatura = "";
        c.golpe = 0;
        c.masa = 0;
        c.nucleo = n >= 3 ? DURA / 2 : DURA;
        c.medir(p);
        CuerpoEventos.fuerza(p, c);
        // el cuerpo revienta: las piezas que salen volando se clavan en los de alrededor
        Red.efecto(l, Red.REVIENTA, p, p.position().add(0, 0.9, 0), c.nucleo, c.color);
        if (n >= 2)
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.5), v -> Ataques.vale(p, v))) {
                Vec3 d = v.position().subtract(p.position());
                Ataques.herir(p, v, n >= 3 ? 16 : 9, d.horizontalDistance() < 0.1 ? Ataques.llano(p) : d.normalize(), 1.1, 0.4);
            }
        p.setDeltaMovement(0, 0.35, 0);
        p.hurtMarked = true;
        Ataques.sonar(p, EnjambreRegistro.SON_NUCLEO.get(), 1.3f, 1);
        Cuerpo.decir(p, "Hemos perdido el cuerpo. Aguanta: lo estamos rehaciendo");
        c.avisar();
        return true;
    }

    static void tick(ServerPlayer p, Cuerpo c) {
        if (c.nucleo > 0) {
            p.fallDistance = 0;
            p.clearFire();
            if (--c.nucleo > 0)
                return;
            c.masa = Math.min(c.reserva, c.max());
            c.reserva = 0;
            c.forma = Cuerpo.FORMAR / 4;
            c.medir(p);
            CuerpoEventos.fuerza(p, c);
            Ataques.sonar(p, EnjambreRegistro.SON_FORMAR.get(), 1, 1.2f);
            Logros.dar(p, "renacer");
            c.avisar();
            return;
        }
        // lo que le sobra lo va guardando
        float tope = c.maxReserva();
        if (c.reserva < tope && c.masa > c.max() * 0.6f) {
            float n = Math.min(tope - c.reserva, 0.04f * c.nivel(Habilidad.NUCLEO));
            c.masa -= n;
            c.reserva += n;
            if (c.reserva >= tope)
                Cuerpo.decir(p, "La reserva está llena. Si nos destrozan, volveremos");
            if (p.tickCount % 20 == 0 || c.reserva >= tope)
                c.avisar();
        }
        c.reserva = Math.min(c.reserva, tope);
    }
}
