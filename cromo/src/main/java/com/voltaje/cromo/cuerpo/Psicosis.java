package com.voltaje.cromo.cuerpo;

import java.util.Comparator;
import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.red.EfectoPayload;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * La ciberpsicosis: cuanto más cromo, menos humanidad. Primero ve cosas que no están (eso lo pone su juego), luego se le escapan los brazos y al final
 * pierde el control. Solo les pasa a los jugadores en supervivencia.
 */
public final class Psicosis {

    /** Lo que dura un inhibidor. */
    public static final int INHIBIDOR = 24_000;

    private Psicosis() {
    }

    private static int hasta(RandomSource r, int minimo, int extra) {
        return 20 * (minimo + r.nextInt(extra));
    }

    public static void tick(ServerLevel server, Player p, Cuerpo c) {
        int n = p.isCreative() || p.isSpectator() || p.isSleeping() || p.isPassenger() ? 0 : c.locura();
        if (c.psicosis > 0) {
            if (n < 3) {
                acabar(p, c);
                return;
            }
            atacar(server, p, c);
            if (c.psicosis == 1)
                acabar(p, c);
            return;
        }
        if (n < 2) {
            c.proximo = 0;
            return;
        }
        if (c.proximo <= 0)
            c.proximo = n == 2 ? hasta(p.getRandom(), 45, 60) : hasta(p.getRandom(), 75, 90);
        if (--c.proximo > 0)
            return;
        if (n == 2)
            espasmo(server, p);
        else
            estallar(p, c, 100 + p.getRandom().nextInt(80));
    }

    /** Empieza un ataque. */
    public static void estallar(LivingEntity p, Cuerpo c, int ticks) {
        c.psicosis = ticks;
        c.avisar();
        Armas.sonar(p, CromoRegistro.SON_PSICOSIS.get(), 1, 1);
        EfectoPayload.enviar(p, EfectoPayload.PSICOSIS, ticks);
        com.voltaje.cromo.LogrosCromo.dar(p, "psicosis");
    }

    private static void acabar(Player p, Cuerpo c) {
        c.psicosis = 0;
        c.proximo = 0;
        CuerpoEventos.atributo(p, Attributes.ATTACK_DAMAGE, "psicosis", 0, Operation.ADD_VALUE);
        c.avisar();
        EfectoPayload.enviar(p, EfectoPayload.PSICOSIS, 0);
    }

    private static boolean presa(Player p, LivingEntity x) {
        return x != p && x.isAlive() && !(x instanceof ArmorStand) && !x.isInvulnerable() && !(x instanceof OwnableEntity m && m.getOwnerUUID() != null)
                && (!(x instanceof Player otro) || p.canHarmPlayer(otro) && !otro.isCreative() && !otro.isSpectator());
    }

    /** Al que se va a tirar: el más cercano, amigo o enemigo. Vale en los dos lados. */
    public static LivingEntity victima(Player p, double r) {
        return p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r, r / 2, r), x -> presa(p, x)).stream()
                .min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }

    /** En pleno ataque pega él solo a lo que tenga cerca. */
    private static void atacar(ServerLevel server, Player p, Cuerpo c) {
        if (c.psicosis % 9 != 0)
            return;
        LivingEntity x = victima(p, 2.6);
        if (x != null && p.hasLineOfSight(x))
            golpear(p, x, 1);
        else if (c.psicosis % 27 == 0)
            p.swing(InteractionHand.MAIN_HAND, true);
    }

    /** Un brazo que se le dispara: pega a quien tenga delante, y si no hay nadie, se da a sí mismo. */
    public static void espasmo(ServerLevel server, Player p) {
        Vec3 mira = p.getLookAngle();
        List<LivingEntity> l = server.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(2.8),
                x -> presa(p, x) && x.position().subtract(p.position()).normalize().dot(mira) > 0.2 && p.hasLineOfSight(x));
        Armas.sonar(p, CromoRegistro.SON_GLITCH.get(), 0.7f, 1);
        EfectoPayload.enviar(p, EfectoPayload.ESPASMO, 0);
        if (l.isEmpty()) {
            p.swing(InteractionHand.MAIN_HAND, true);
            p.hurt(server.damageSources().generic(), Math.min(2, p.getHealth() - 1));
        } else
            golpear(p, l.get(0), 0.7f);
    }

    private static void golpear(Player p, LivingEntity x, float parte) {
        p.swing(InteractionHand.MAIN_HAND, true);
        x.hurt(p.damageSources().playerAttack(p), (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * parte);
        x.knockback(0.4, p.getX() - x.getX(), p.getZ() - x.getZ());
    }
}
