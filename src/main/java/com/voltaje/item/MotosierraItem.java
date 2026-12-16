package com.voltaje.item;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Motosierra eléctrica: un hacha muy rápida que gasta FE. Al cortar un tronco tala el árbol
 * entero de una vez (agáchate para cortar solo un bloque).
 */
public class MotosierraItem extends AxeItem implements ObjetoConEnergia {

    public MotosierraItem(Properties properties) {
        super(Tiers.DIAMOND, properties.stacksTo(1)
                .attributes(AxeItem.createAttributes(Tiers.DIAMOND, 5.0f, -3.0f)));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.MOTOSIERRA_CAPACITY);
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    private static int coste() {
        return VoltajeConfig.get(VoltajeConfig.MOTOSIERRA_FE_PER_BLOCK);
    }

    private static boolean tieneEnergia(ItemStack stack) {
        return ObjetoConEnergia.energia(stack) >= coste();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float base = super.getDestroySpeed(stack, state);
        if (base <= 1.0f)
            return base;
        return tieneEnergia(stack) ? base * 1.5f : 1.0f;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level.isClientSide || state.getDestroySpeed(level, pos) == 0.0f)
            return true;
        if (!tieneEnergia(stack))
            return true;
        ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - coste());
        if (state.is(BlockTags.LOGS) && miner instanceof Player player && !player.isShiftKeyDown())
            talar(stack, level, pos, player);
        return true;
    }

    /** Busca los troncos unidos (también en diagonal) y los rompe todos. */
    private void talar(ItemStack stack, Level level, BlockPos inicio, Player player) {
        int max = VoltajeConfig.get(VoltajeConfig.MOTOSIERRA_MAX_TRONCOS);
        Set<BlockPos> vistos = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        vistos.add(inicio);
        cola.add(inicio);
        int talados = 0;
        while (!cola.isEmpty() && talados < max) {
            BlockPos p = cola.poll();
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = 0; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos n = p.offset(dx, dy, dz);
                        if (!vistos.add(n) || !level.getBlockState(n).is(BlockTags.LOGS))
                            continue;
                        if (!tieneEnergia(stack) || talados >= max)
                            return;
                        level.destroyBlock(n, true, player);
                        ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - coste());
                        talados++;
                        cola.add(n);
                    }
        }
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    }

    /** No se desgasta nunca (ni al pelar troncos): solo gasta energía. */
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

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Tala el árbol entero (agáchate para cortar solo un bloque)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Gasta " + coste() + " FE por bloque").withStyle(ChatFormatting.DARK_GRAY));
    }
}
