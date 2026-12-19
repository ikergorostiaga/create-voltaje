package com.voltaje.item;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Lo que hace cada pieza de la armadura eléctrica. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class ArmaduraEventos {

    private static final ResourceLocation VELOCIDAD = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "pantalones_velocidad");
    private static final ResourceLocation PASO = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "pantalones_paso");

    private static boolean puesta(Player p, EquipmentSlot slot, ArmorItem.Type tipo) {
        ItemStack s = p.getItemBySlot(slot);
        return s.getItem() instanceof ArmaduraElectricaItem a && a.getType() == tipo && ObjetoConEnergia.energia(s) > 0;
    }

    private static void gastar(Player p, EquipmentSlot slot, int fe) {
        if (p.isCreative() || fe <= 0)
            return;
        ItemStack s = p.getItemBySlot(slot);
        ObjetoConEnergia.setEnergia(s, Math.max(0, ObjetoConEnergia.energia(s) - fe));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide)
            return;

        // Casco: visión nocturna
        if (puesta(p, EquipmentSlot.HEAD, ArmorItem.Type.HELMET) && p.tickCount % 20 == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, true));
            gastar(p, EquipmentSlot.HEAD, VoltajeConfig.get(VoltajeConfig.ARMADURA_FE_CASCO) * 20);
        }

        // Pantalones: más velocidad y subir bloques sin saltar
        boolean pantalones = puesta(p, EquipmentSlot.LEGS, ArmorItem.Type.LEGGINGS);
        AttributeInstance vel = p.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance paso = p.getAttribute(Attributes.STEP_HEIGHT);
        if (vel != null) {
            if (pantalones && !vel.hasModifier(VELOCIDAD))
                vel.addTransientModifier(new AttributeModifier(VELOCIDAD, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            else if (!pantalones && vel.hasModifier(VELOCIDAD))
                vel.removeModifier(VELOCIDAD);
        }
        if (paso != null) {
            if (pantalones && !paso.hasModifier(PASO))
                paso.addTransientModifier(new AttributeModifier(PASO, 0.5, AttributeModifier.Operation.ADD_VALUE));
            else if (!pantalones && paso.hasModifier(PASO))
                paso.removeModifier(PASO);
        }
        if (pantalones && p.onGround() && p.getDeltaMovement().horizontalDistanceSqr() > 0.001)
            gastar(p, EquipmentSlot.LEGS, VoltajeConfig.get(VoltajeConfig.ARMADURA_FE_PANTALONES));
    }

    // Pechera: escudo de energía que para buena parte del daño
    @SubscribeEvent
    public static void onDano(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide)
            return;
        if (!puesta(p, EquipmentSlot.CHEST, ArmorItem.Type.CHESTPLATE))
            return;
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR))
            return;
        float dano = event.getAmount();
        if (dano <= 0)
            return;
        float para = dano * VoltajeConfig.get(VoltajeConfig.PECHERA_ABSORBE) / 100f;
        int porPunto = VoltajeConfig.get(VoltajeConfig.PECHERA_FE_DANO);
        ItemStack pechera = p.getItemBySlot(EquipmentSlot.CHEST);
        if (!p.isCreative() && porPunto > 0)
            para = Math.min(para, ObjetoConEnergia.energia(pechera) / (float) porPunto);
        if (para <= 0)
            return;
        gastar(p, EquipmentSlot.CHEST, (int) Math.ceil(para * porPunto));
        event.setAmount(dano - para);
        if (p.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0, p.getZ(),
                    12, 0.4, 0.6, 0.4, 0.15);
            sl.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.6f);
        }
    }

    // Botas: nada de daño de caída
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide)
            return;
        if (!puesta(p, EquipmentSlot.FEET, ArmorItem.Type.BOOTS))
            return;
        float dano = event.getDistance() - 3;
        if (dano <= 0)
            return;
        int coste = Math.round(dano * VoltajeConfig.get(VoltajeConfig.ARMADURA_FE_BOTAS_CAIDA));
        ItemStack botas = p.getItemBySlot(EquipmentSlot.FEET);
        if (!p.isCreative() && ObjetoConEnergia.energia(botas) < coste)
            return;
        gastar(p, EquipmentSlot.FEET, coste);
        event.setDistance(0);
        event.setDamageMultiplier(0);
    }
}
