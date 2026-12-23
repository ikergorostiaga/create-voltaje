package com.voltaje.defensa.camuflaje;

import com.voltaje.VoltajeComponents;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Lo que hace el traje de camuflaje completo: los enemigos no te eligen como objetivo si no te tienen encima. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public final class Camuflaje {

    /** Tan cerca ya te notan, aunque no te vean. */
    private static final double CERCA = 2.5;
    private static final int GASTO = 10;
    private static final String VISTO = "voltaje_defensa:visto";

    private Camuflaje() {
    }

    private static boolean completo(LivingEntity p) {
        return p.getItemBySlot(EquipmentSlot.CHEST).is(DefensaItems.CAMUFLAJE_CHAQUETA.get()) && p.getItemBySlot(EquipmentSlot.HEAD).is(DefensaItems.CAMUFLAJE_CAPUCHA.get())
                && p.getItemBySlot(EquipmentSlot.LEGS).is(DefensaItems.CAMUFLAJE_PANTALONES.get()) && p.getItemBySlot(EquipmentSlot.FEET).is(DefensaItems.CAMUFLAJE_BOTAS.get());
    }

    /** Si el camuflaje está funcionando. Va apuntado en la chaqueta, así que también lo saben los juegos de los demás. */
    public static boolean oculto(LivingEntity p) {
        return p instanceof Player && completo(p) && p.getItemBySlot(EquipmentSlot.CHEST).getOrDefault(VoltajeComponents.ACTIVA.get(), false);
    }

    /** Del todo invisible: camuflado y agachado. */
    public static boolean invisible(LivingEntity p) {
        return p.isCrouching() && oculto(p);
    }

    /** Disparar o pegar descubre al que va camuflado. */
    public static void descubrir(Player p, int ticks) {
        p.getPersistentData().putLong(VISTO, p.level().getGameTime() + ticks);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) {
            // un temblor en el aire, apenas nada, para que los tuyos te encuentren
            if (invisible(p) && p.getRandom().nextInt(14) == 0)
                p.level().addParticle(ParticleTypes.ENCHANT, p.getRandomX(0.6), p.getRandomY(), p.getRandomZ(0.6), 0, 0.02, 0);
            return;
        }
        ItemStack c = p.getItemBySlot(EquipmentSlot.CHEST);
        if (!c.is(DefensaItems.CAMUFLAJE_CHAQUETA.get()))
            return;
        boolean antes = c.getOrDefault(VoltajeComponents.ACTIVA.get(), false), lleno = completo(p) && ObjetoConEnergia.energia(c) >= GASTO * 10;
        long queda = p.getPersistentData().getLong(VISTO) - p.level().getGameTime();
        // al volver al mundo la hora puede haber cambiado
        boolean ahora = lleno && (queda <= 0 || queda > 200);
        if (ahora != antes) {
            c.set(VoltajeComponents.ACTIVA.get(), ahora);
            if (lleno || antes)
                p.displayClientMessage(Component.literal(ahora ? "Camuflaje activo" : !completo(p) ? "Camuflaje apagado" : lleno ? "¡Te han descubierto!" : "El traje no tiene batería")
                        .withStyle(ahora ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        }
        if (!ahora)
            return;
        if (p.tickCount % 10 == 0) {
            if (!p.isCreative())
                ObjetoConEnergia.setEnergia(c, ObjetoConEnergia.energia(c) - GASTO * 10);
            int perdidos = 0;
            for (Mob m : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(40), m -> m.getTarget() == p && m instanceof Enemy && m.distanceToSqr(p) > CERCA * CERCA)) {
                m.setTarget(null);
                m.setLastHurtByMob(null);
                m.getNavigation().stop();
                perdidos++;
            }
            if (perdidos >= 3 && p instanceof ServerPlayer sp)
                DefensaLogros.dar(sp, "camuflaje");
        }
    }

    @SubscribeEvent
    public static void alElegirObjetivo(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Enemy && event.getNewAboutToBeSetTarget() instanceof Player p && oculto(p) && event.getEntity().distanceToSqr(p) > CERCA * CERCA)
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void alMirar(LivingEvent.LivingVisibilityEvent event) {
        if (oculto(event.getEntity()))
            event.modifyVisibility(0.07);
    }

    @SubscribeEvent
    public static void alPegar(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide)
            descubrir(event.getEntity(), 100);
    }
}
