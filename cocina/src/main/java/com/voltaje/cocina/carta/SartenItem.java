package com.voltaje.cocina.carta;

import java.util.List;

import com.voltaje.cocina.CocinaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** La sartén va encima de la cocina, y también sirve para dar sartenazos. */
public class SartenItem extends Item {

    public SartenItem(Properties p) {
        super(p);
    }

    @Override
    public boolean hurtEnemy(ItemStack s, LivingEntity a, LivingEntity quien) {
        a.level().playSound(null, a, CocinaRegistro.SON_BONK.get(), SoundSource.PLAYERS, 1, 0.9f + a.getRandom().nextFloat() * 0.2f);
        a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
        a.knockback(0.6, quien.getX() - a.getX(), quien.getZ() - a.getZ());
        return true;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Ponla encima de la cocina eléctrica. O dale a alguien con ella").withStyle(ChatFormatting.GRAY));
    }
}
