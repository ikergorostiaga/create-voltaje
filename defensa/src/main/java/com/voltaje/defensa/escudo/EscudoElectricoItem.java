package com.voltaje.defensa.escudo;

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
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * Escudo eléctrico de mano: se usa como el escudo normal, pero devuelve las flechas y los disparos a quien los lanza y da un
 * calambre al que le pega. Gasta su batería; sin ella no para nada. Lo hace {@link EscudoEventos}.
 */
public class EscudoElectricoItem extends Item implements ObjetoConEnergia {

    public static final int FE_POR_GOLPE = 500, FE_POR_DISPARO = 800;

    public EscudoElectricoItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 200_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility accion) {
        return ItemAbilities.DEFAULT_SHIELD_ACTIONS.contains(accion);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity quien) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (ObjetoConEnergia.energia(s) < FE_POR_GOLPE) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("El escudo no tiene batería: cárgalo en un cargador").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.pass(s);
        }
        p.startUsingItem(mano);
        return InteractionResultHolder.consume(s);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambiaHueco) {
        return cambiaHueco || !antes.is(ahora.getItem());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Mantén clic derecho para protegerte").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Devuelve las flechas y los disparos, y da calambre a quien te pega").withStyle(ChatFormatting.DARK_GRAY));
    }
}
