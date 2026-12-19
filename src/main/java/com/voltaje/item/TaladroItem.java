package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Taladro eléctrico: pico y pala a la vez, muy rápido, que gasta FE en vez de desgastarse.
 * Sin energía mina despacio, como con la mano.
 */
public class TaladroItem extends DiggerItem implements ObjetoConEnergia {

    public TaladroItem(TagKey<Block> blocks, Properties properties) {
        super(Tiers.DIAMOND, blocks, properties.stacksTo(1)
                .attributes(DiggerItem.createAttributes(Tiers.DIAMOND, 3.0f, -2.8f)));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.TALADRO_CAPACITY);
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    private static int coste() {
        return VoltajeConfig.get(VoltajeConfig.TALADRO_FE_PER_BLOCK);
    }

    private static boolean tieneEnergia(ItemStack stack) {
        return ObjetoConEnergia.energia(stack) >= coste();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float base = super.getDestroySpeed(stack, state);
        if (base <= 1.0f)
            return base;
        return tieneEnergia(stack) ? base * (float) VoltajeConfig.get(VoltajeConfig.TALADRO_SPEED) : 1.0f;
    }

    /** Al romper un bloque gasta energía en vez de durabilidad. */
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0f)
            ObjetoConEnergia.setEnergia(stack, Math.max(0, ObjetoConEnergia.energia(stack) - coste()));
        return true;
    }

    /** Golpear mobs no lo desgasta. */
    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    }

    /** No se desgasta nunca: solo gasta energía. */
    @Override
    public void setDamage(ItemStack stack, int damage) {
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

    /** Con el módulo selector: agachado + clic derecho al aire cambia entre toque de seda y fortuna. */
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int m = com.voltaje.modulos.ModuloHerramientaItem.selector(stack);
        if (!player.isShiftKeyDown() || m == 0)
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            int nuevo = m == 1 ? 2 : 1;
            com.voltaje.modulos.ModuloHerramientaItem.aplicar(stack, nuevo, level.registryAccess());
            player.displayClientMessage(Component.literal(com.voltaje.modulos.ModuloHerramientaItem.nombreModo(nuevo))
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, nuevo == 1 ? 1.2f : 0.9f);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Gasta " + coste() + " FE por bloque").withStyle(ChatFormatting.DARK_GRAY));
        com.voltaje.modulos.ModuloHerramientaItem.lineas(stack, tooltip);
        if (com.voltaje.modulos.ModuloHerramientaItem.selector(stack) != 0)
            tooltip.add(Component.literal("Agachado + clic derecho al aire: seda o fortuna").withStyle(ChatFormatting.DARK_GRAY));
    }
}
