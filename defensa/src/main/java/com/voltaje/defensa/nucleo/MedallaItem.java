package com.voltaje.defensa.nucleo;

import com.voltaje.defensa.ItemConTexto;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Medalla del defensor: con ella encima, durante una oleada aguantas más y corres más cerca del núcleo. */
public class MedallaItem extends ItemConTexto {

    public MedallaItem(Properties p) {
        super(p.stacksTo(1), "Llévala encima: cerca de un núcleo atacado te da Resistencia y Velocidad", "Solo se consigue en la tienda del núcleo");
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int hueco, boolean enMano) {
        if (level.isClientSide || !(e instanceof ServerPlayer p) || level.getGameTime() % 40 != 0)
            return;
        NucleoBlockEntity n = NucleoBlockEntity.cercano(level, p.blockPosition(), 48);
        if (n == null || !n.enCurso())
            return;
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, true, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, true, false, true));
    }
}
