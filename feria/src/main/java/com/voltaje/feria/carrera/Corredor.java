package com.voltaje.feria.carrera;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.vehiculo.Mejorable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Uno que está dando vueltas al circuito: un jugador en su vehículo, o un rival que lleva la meta. */
final class Corredor {

    final String nombre;
    /** El jugador que conduce, o nada si es un rival. */
    @Nullable
    final UUID jugador;
    Entity vehiculo;
    int color = 0xFFFFFFFF;

    /** Lo que lleva recorrido desde la salida, sin volver a cero al pasar por meta; y lo que se aparta del medio de la pista, a la derecha. */
    double s, antes, lado;
    /** Cuándo empezó la vuelta que está dando, y lo que tardó en las otras, en ticks. */
    double empezo;
    double ultima = 0, mejor = 0;
    int vuelta = 0;
    /** Cuándo acabó, o 0; y en qué puesto. */
    double acabo = 0;
    int puesto = 0;
    /** Los ticks que lleva fuera de la pista, o yendo al revés. */
    int fuera = 0, alReves = 0;
    boolean abandona = false, adelantada = false;

    // los rivales
    double v = 0, quiere = 0, ritmo = 1;
    float rumbo;
    double altura;
    int reflejos = 0;
    @Nullable
    double[] perfil;

    Corredor(String nombre, @Nullable UUID jugador, Entity vehiculo) {
        this.nombre = nombre;
        this.jugador = jugador;
        this.vehiculo = vehiculo;
    }

    boolean rival() {
        return jugador == null;
    }

    @Nullable
    ServerPlayer enLinea(net.minecraft.server.level.ServerLevel l) {
        return jugador != null && l.getPlayerByUUID(jugador) instanceof ServerPlayer p ? p : null;
    }

    static int color(Entity e) {
        if (e instanceof BolidoEntity b)
            return 0xFF000000 | net.minecraft.world.item.DyeColor.byId(b.color()).getTextureDiffuseColor();
        return 0xFFFFFFFF;
    }

    /** Lo que corre su vehículo sin ninguna mejora: es la medida para que los rivales vayan parejos. */
    static double base(Entity e) {
        return e instanceof Mejorable m ? m.velocidadMaxima() / m.motor() : 0.6;
    }

    /** Un paso de un rival por la trazada. */
    void conducir(Trazada t, java.util.List<Corredor> todos, double ancho, net.minecraft.util.RandomSource r) {
        double tope = perfil == null ? 0.5 : t.velocidad(perfil, s + v) * ritmo;
        // corta por dentro de la curva que viene
        double curva = (t.curva(s + 6) + t.curva(s + 12) + t.curva(s + 18)) / 3, medio = Math.max(0.5, ancho / 2 - 1.6);
        if (acabo > 0)
            tope *= 0.45;
        double busca = Mth.clamp(curva * 45, -1, 1) * medio * 0.8;
        if (Math.abs(curva) > 0.008)
            quiere += (busca - quiere) * 0.06;
        for (Corredor o : todos) {
            if (o == this || o.abandona)
                continue;
            double ds = o.s - s, dl = o.lado - lado;
            // las vueltas no cuentan para chocar: solo lo cerca que está
            ds -= Math.round(ds / t.largo()) * t.largo();
            if (ds > 0 && ds < 5 + v * 9 && Math.abs(dl) < 2.3 && o.v < v + 0.12) {
                // adelanta por donde hay más sitio
                double izq = o.lado - 2.6, der = o.lado + 2.6;
                quiere = der > medio + 0.2 ? izq : izq < -medio - 0.2 ? der : Math.abs(der - lado) < Math.abs(izq - lado) ? der : izq;
                if (ds < 3.6 && Math.abs(dl) < 1.8)
                    tope = Math.min(tope, Math.max(0.08, o.v * 0.96));
            } else if (Math.abs(ds) < 3 && Math.abs(dl) < 2)
                quiere = lado + (dl > 0 ? -1 : 1);
        }
        quiere = Mth.clamp(quiere, -medio, medio);
        v += Mth.clamp(tope - v, -0.055, 0.026);
        v = Math.max(0, v);
        lado += Mth.clamp((quiere - lado) * 0.08, -v * 0.16, v * 0.16);
        antes = s;
        s += v;
    }

    Vec3 sitio(Trazada t) {
        Vec3 p = t.en(s, lado);
        return new Vec3(p.x, altura, p.z);
    }
}
