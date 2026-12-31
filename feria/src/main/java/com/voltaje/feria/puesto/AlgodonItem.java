package com.voltaje.feria.puesto;

import java.util.List;

import com.voltaje.feria.FeriaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Algodón de azúcar. Un poco de comida y mucha energía. */
public class AlgodonItem extends Item {

    public AlgodonItem(Properties p) {
        super(p);
    }

    public static int sabor(ItemStack s) {
        return Math.floorMod(s.getOrDefault(FeriaRegistro.COLOR.get(), 0), AlgodonBlockEntity.COLORES.length);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity e) {
        if (!l.isClientSide) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 1));
            e.addEffect(new MobEffectInstance(MobEffects.JUMP, 400, 0));
        }
        return super.finishUsingItem(s, l, e);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Sabor: " + AlgodonBlockEntity.SABORES[sabor(s)]).withStyle(ChatFormatting.LIGHT_PURPLE));
        t.add(Component.literal("Te da un subidón de azúcar").withStyle(ChatFormatting.GRAY));
    }
}
