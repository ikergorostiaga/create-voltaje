package com.voltaje.enjambre.ser;

import java.util.List;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Las crías de un jugador: hacerlas, mandarlas y volver a meterlas en el cuerpo. */
public final class Crias {

    public static final int MASA = 20;
    /** En la orden para una sola: lo que no es un trabajo es «vuelve al cuerpo». */
    public static final int ADENTRO = 7;
    private static final int[] TOPE = { 0, 2, 4, 6 };

    private Crias() {
    }

    /** Las que están cargadas en el mundo donde está. */
    public static List<CriaEntity> de(Player p) {
        Level l = p.level();
        return l.getEntitiesOfClass(CriaEntity.class, p.getBoundingBox().inflate(160), x -> x.isAlive() && x.es(p));
    }

    /** Las que puede tener: según lo que sepa, y una más por cada nivel de su nido. */
    public static int tope(Player p, Cuerpo c) {
        int n = TOPE[c.nivel(Habilidad.CRIAS)];
        return n == 0 ? 0 : n + c.nido;
    }

    public static boolean hacer(ServerPlayer p, Cuerpo c) {
        if (!c.sabe(Habilidad.CRIAS) || !c.formado())
            return false;
        if (de(p).size() >= tope(p, c)) {
            Cuerpo.decir(p, "No podemos dirigir más crías a la vez");
            return false;
        }
        if (!p.hasInfiniteMaterials()) {
            if (c.masa < MASA + 5) {
                Cuerpo.decir(p, "No nos queda masa para otra cría. Absorbe algo");
                return false;
            }
            c.masa -= MASA;
        }
        ServerLevel l = p.serverLevel();
        CriaEntity e = new CriaEntity(EnjambreRegistro.CRIA.get(), l);
        Vec3 d = Ataques.llano(p);
        // cada una hacia un lado, que no caigan unas encima de otras
        d = d.yRot((p.getRandom().nextFloat() - 0.5f) * 2.6f);
        e.moveTo(p.getX() + d.x * 0.6, p.getY() + p.getBbHeight() * 0.45, p.getZ() + d.z * 0.6, p.getYRot(), 0);
        e.nace(p, c);
        e.setDeltaMovement(d.x * 0.3, 0.3, d.z * 0.3);
        l.addFreshEntity(e);
        Red.efecto(l, Red.SALPICA, p, e.position(), 0.5f, c.color);
        Ataques.sonar(p, EnjambreRegistro.SON_CRIA.get(), 0.9f, 1);
        Logros.dar(p, "cria");
        if (de(p).size() >= 6)
            Logros.dar(p, "camada");
        c.avisar();
        return true;
    }

    public static void todas(ServerPlayer p, Cuerpo c, int que) {
        List<CriaEntity> l = de(p);
        for (CriaEntity e : l)
            if (que == ADENTRO)
                adentro(p, c, e);
            else
                e.mandar(Math.floorMod(que, CriaEntity.TRABAJOS.length));
        if (!l.isEmpty())
            Ataques.sonar(p, EnjambreRegistro.SON_CRIA.get(), 0.6f, 1.3f);
    }

    public static void una(ServerPlayer p, Cuerpo c, int dato) {
        if (!(p.level().getEntity(dato >> 3) instanceof CriaEntity e) || !e.es(p) || !e.isAlive())
            return;
        int que = dato & 7;
        if (que == ADENTRO)
            adentro(p, c, e);
        else if (que < CriaEntity.TRABAJOS.length)
            e.mandar(que);
        Ataques.sonar(e, EnjambreRegistro.SON_CRIA.get(), 0.5f, 1.4f);
    }

    private static void adentro(ServerPlayer p, Cuerpo c, CriaEntity e) {
        if (e.distanceToSqr(p) > 32 * 32) {
            Cuerpo.decir(p, "Esa cría está demasiado lejos");
            return;
        }
        c.ganar(e.vale());
        if (!e.lleva().isEmpty() && !p.getInventory().add(e.lleva().copy()))
            e.spawnAtLocation(e.lleva().copy());
        Red.efecto(p.serverLevel(), Red.TRAGA, p, e.position().add(0, 0.2, 0), 0.7f, c.color);
        e.discard();
        c.avisar();
    }

    /** El nivel de su nido, mirado de vez en cuando. */
    static void tick(ServerPlayer p, Cuerpo c) {
        if (p.tickCount % 40 != 0)
            return;
        NidoBlockEntity n = NidoBlockEntity.suyo(p, c);
        int antes = c.nido;
        c.nido = n != null ? n.nivel : c.hogar == null ? 0 : c.nido;
        if (c.nido != antes)
            c.avisar();
    }
}
