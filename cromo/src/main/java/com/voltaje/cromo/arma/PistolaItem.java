package com.voltaje.cromo.arma;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** La pistola inteligente: marca sola a quien tengas delante y sus balas lo persiguen. Dispara energía, sin munición. */
public class PistolaItem extends Item implements ObjetoConEnergia {

    public static final int FE_DISPARO = 150, CADA = 4;
    public static final float DANO = 5;

    public PistolaItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 60_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!p.isCreative() && ObjetoConEnergia.energia(s) < FE_DISPARO) {
            if (level.isClientSide)
                p.displayClientMessage(Component.literal("Sin energía: cárgala en un Cargador").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        p.startUsingItem(mano);
        return InteractionResultHolder.consume(s);
    }

    /** Mientras se mantiene pulsado, una bala cada cuatro ticks. */
    @Override
    public void onUseTick(Level level, LivingEntity quien, ItemStack s, int quedan) {
        if ((getUseDuration(s, quien) - quedan) % CADA != 0)
            return;
        boolean gratis = quien instanceof Player p && p.isCreative();
        if (!gratis && ObjetoConEnergia.energia(s) < FE_DISPARO) {
            quien.stopUsingItem();
            return;
        }
        if (level.isClientSide)
            return;
        if (!gratis)
            ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - FE_DISPARO);
        BalaEntity.disparar(quien, BalaEntity.blanco(quien), DANO);
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity quien) {
        return 72_000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.NONE;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambia) {
        return cambia || antes.getItem() != ahora.getItem();
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return barWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return 0xFF3CBE;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        t.add(Component.literal("Mantén clic derecho: sus balas persiguen a quien tengas delante").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Daño " + Math.round(DANO) + " · " + FE_DISPARO + " FE por disparo").withStyle(ChatFormatting.DARK_AQUA));
    }
}
