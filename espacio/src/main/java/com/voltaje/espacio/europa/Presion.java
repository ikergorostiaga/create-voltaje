package com.voltaje.espacio.europa;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * La presión del océano de Europa: cuanto más hondo, más aprieta. Sin traje casi no se puede bajar, con el traje espacial hasta la mitad,
 * y con el traje blindado entero, con el visor abisal o dentro del batiscafo, hasta el fondo.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Presion {

    /** Los bloques por debajo del hielo que se aguantan. */
    public static final int SIN_TRAJE = 10, CON_TRAJE = 45, TODO = 999;
    public static final ResourceKey<DamageType> DANO = ResourceKey.create(Registries.DAMAGE_TYPE, VoltajeEspacio.rl("presion"));

    private Presion() {
    }

    public static boolean visor(ItemStack casco) {
        return casco.getOrDefault(EspacioRegistro.VISOR.get(), false);
    }

    /** Hasta dónde puede bajar con lo que lleva puesto. */
    public static int aguanta(LivingEntity v) {
        if (v.getVehicle() instanceof BatiscafoEntity)
            return TODO;
        if (!Oxigeno.trajeEntero(v))
            return SIN_TRAJE;
        if (visor(v.getItemBySlot(EquipmentSlot.HEAD)))
            return TODO;
        for (EquipmentSlot h : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
            if (!TrajeEspacialItem.blindado(v.getItemBySlot(h)))
                return CON_TRAJE;
        return TODO;
    }

    /** Lo hondo que está, en bloques por debajo del hielo. En seco (en una base con aire) no hay presión. */
    public static double hondura(LivingEntity v) {
        return v.isEyeInFluid(FluidTags.WATER) || v.getVehicle() instanceof BatiscafoEntity b && b.isInWater() ? Europa.hondura(v.level(), v.getY()) : 0;
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 20 != 0)
            return;
        // el visor abisal deja ver a oscuras debajo del agua, en cualquier mundo
        if (p.isEyeInFluid(FluidTags.WATER) && visor(p.getItemBySlot(EquipmentSlot.HEAD)))
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
        if (!Europa.es(p.level()) || p.isCreative() || p.isSpectator() || !p.isAlive())
            return;
        double sobra = hondura(p) - aguanta(p);
        if (sobra <= -8 || hondura(p) <= 0)
            return;
        if (sobra <= 0) {
            p.displayClientMessage(Component.literal("Cruje el traje: más abajo la presión te aplasta").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        p.hurt(p.damageSources().source(DANO), 1 + (float) Math.min(12, sobra / 7));
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.PLAYERS, 0.6f, 0.5f);
        p.displayClientMessage(Component.literal("¡La presión te aplasta! Sube").withStyle(ChatFormatting.RED), true);
    }

    /** Lo que muerde al que va dentro del batiscafo se lo lleva el casco. */
    @SubscribeEvent
    public static void alGolpear(LivingIncomingDamageEvent event) {
        if (event.getEntity().getVehicle() instanceof BatiscafoEntity b && event.getSource().getEntity() instanceof LivingEntity malo && malo != event.getEntity()) {
            b.golpear(event.getAmount());
            event.setCanceled(true);
        }
    }

}
