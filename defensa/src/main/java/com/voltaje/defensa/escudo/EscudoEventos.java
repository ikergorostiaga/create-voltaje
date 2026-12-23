package com.voltaje.defensa.escudo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/** Lo que hace el escudo eléctrico cuando le dan. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public class EscudoEventos {

    /** El escudo eléctrico que está levantando, o null. */
    @Nullable
    private static ItemStack escudo(LivingEntity e) {
        ItemStack s = e.getUseItem();
        return e.isBlocking() && s.getItem() instanceof EscudoElectricoItem ? s : null;
    }

    /** Las flechas y disparos rebotan antes de tocarlo y vuelven a quien los lanzó. */
    @SubscribeEvent
    public static void alDarle(ProjectileImpactEvent event) {
        Projectile p = event.getProjectile();
        if (!(p.level() instanceof ServerLevel server) || !(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity yo) || p.getOwner() == yo)
            return;
        ItemStack s = escudo(yo);
        if (s == null || ObjetoConEnergia.energia(s) < EscudoElectricoItem.FE_POR_DISPARO)
            return;
        Vec3 v = p.getDeltaMovement();
        // solo si viene de frente
        if (v.multiply(1, 0, 1).normalize().dot(yo.getViewVector(1).multiply(1, 0, 1).normalize()) > -0.1)
            return;
        event.setCanceled(true);
        gastar(s, EscudoElectricoItem.FE_POR_DISPARO);
        Entity quien = p.getOwner();
        double rapidez = Math.max(0.8, v.length() * 1.15);
        Vec3 vuelve = quien != null && quien.isAlive() ? quien.getBoundingBox().getCenter().add(0, quien.distanceTo(p) * 0.03, 0).subtract(p.position())
                : v.scale(-1);
        vuelve = vuelve.normalize().scale(rapidez);
        p.setOwner(yo);
        if (p instanceof AbstractArrow flecha)
            flecha.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (p instanceof AbstractHurtingProjectile bola)
            bola.accelerationPower = Math.max(0.1, bola.accelerationPower);
        p.setDeltaMovement(vuelve);
        p.setYRot((float) Math.toDegrees(Math.atan2(vuelve.x, vuelve.z)));
        p.setXRot((float) Math.toDegrees(Math.atan2(vuelve.y, vuelve.horizontalDistance())));
        p.hasImpulse = true;
        p.hurtMarked = true;
        chispa(server, yo);
        if (yo instanceof ServerPlayer sp)
            DefensaLogros.dar(sp, "escudo");
    }

    /** Un golpe cuerpo a cuerpo (o una explosión): lo para, y al que pega le da calambre. */
    @SubscribeEvent
    public static void alParar(LivingShieldBlockEvent event) {
        if (!event.getOriginalBlock() || !(event.getEntity().level() instanceof ServerLevel server))
            return;
        ItemStack s = escudo(event.getEntity());
        if (s == null)
            return;
        if (ObjetoConEnergia.energia(s) < EscudoElectricoItem.FE_POR_GOLPE) {
            event.setBlocked(false);
            event.getEntity().stopUsingItem();
            return;
        }
        gastar(s, EscudoElectricoItem.FE_POR_GOLPE);
        chispa(server, event.getEntity());
        if (event.getDamageSource().getDirectEntity() instanceof LivingEntity malo && malo != event.getEntity()
                && malo.distanceToSqr(event.getEntity()) < 25) {
            Danos.golpear(server, malo, 4, event.getEntity().getUUID());
            malo.knockback(0.8, event.getEntity().getX() - malo.getX(), event.getEntity().getZ() - malo.getZ());
        }
    }

    private static void gastar(ItemStack s, int fe) {
        ObjetoConEnergia.setEnergia(s, Math.max(0, ObjetoConEnergia.energia(s) - fe));
    }

    private static void chispa(ServerLevel server, LivingEntity yo) {
        Vec3 c = yo.getEyePosition().add(yo.getViewVector(1).scale(0.8));
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y - 0.3, c.z, 14, 0.3, 0.4, 0.3, 0.2);
        server.playSound(null, yo.getX(), yo.getY(), yo.getZ(), DefensaRegistro.SON_BURBUJA.get(), SoundSource.PLAYERS, 0.9f, 1.4f);
    }
}
