package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * Multiherramienta eléctrica: pico, hacha, pala y azada en una, que gasta energía en vez de desgastarse.
 * Agachado + clic derecho al aire: cambia entre picar un bloque o un cuadrado de 3x3.
 * Clic derecho en un bloque: descorteza troncos o ara la tierra (agachado: hace caminos).
 */
public class MultiherramientaItem extends DiggerItem implements ObjetoConEnergia {

    public MultiherramientaItem(TagKey<Block> bloques, Properties properties) {
        super(Tiers.NETHERITE, bloques, properties.stacksTo(1).fireResistant()
                .attributes(DiggerItem.createAttributes(Tiers.NETHERITE, 5.0f, -2.8f)));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.MULTI_CAPACIDAD);
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    public static int coste() {
        return VoltajeConfig.get(VoltajeConfig.MULTI_FE_POR_BLOQUE);
    }

    public static boolean tieneEnergia(ItemStack stack) {
        return ObjetoConEnergia.energia(stack) >= coste();
    }

    public static boolean modo3x3(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.ACTIVA.get(), false);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float base = super.getDestroySpeed(stack, state);
        if (base <= 1.0f)
            return base;
        if (!tieneEnergia(stack))
            return 1.0f;
        // En 3x3 va algo más lenta, como las herramientas de área de otros mods
        return modo3x3(stack) ? base * 0.8f : base * 1.4f;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0f)
            ObjetoConEnergia.setEnergia(stack, Math.max(0, ObjetoConEnergia.energia(stack) - coste()));
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown())
            return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            // Con el módulo selector hay 4 modos: un bloque o 3x3, cada uno con seda o con fortuna
            int sel = com.voltaje.modulos.ModuloHerramientaItem.selector(stack);
            boolean nuevo = !modo3x3(stack);
            String extra = "";
            if (sel != 0) {
                nuevo = sel == 2 ? !modo3x3(stack) : modo3x3(stack);
                int nuevoSel = sel == 1 ? 2 : 1;
                com.voltaje.modulos.ModuloHerramientaItem.aplicar(stack, nuevoSel, level.registryAccess());
                extra = ", " + com.voltaje.modulos.ModuloHerramientaItem.nombreModo(nuevoSel);
            }
            stack.set(VoltajeComponents.ACTIVA.get(), nuevo);
            player.displayClientMessage(Component.literal((nuevo ? "Modo 3x3" : "Modo un bloque") + extra).withStyle(ChatFormatting.AQUA), true);
            level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5f, nuevo ? 1.2f : 0.9f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        if (!tieneEnergia(stack))
            return InteractionResult.PASS;
        BlockState st = level.getBlockState(pos);
        ItemAbility[] orden = player != null && player.isShiftKeyDown()
                ? new ItemAbility[] { ItemAbilities.SHOVEL_FLATTEN, ItemAbilities.AXE_STRIP, ItemAbilities.HOE_TILL }
                : new ItemAbility[] { ItemAbilities.AXE_STRIP, ItemAbilities.HOE_TILL, ItemAbilities.SHOVEL_FLATTEN };
        for (ItemAbility a : orden) {
            BlockState nuevo = st.getToolModifiedState(ctx, a, false);
            if (nuevo == null || nuevo == st)
                continue;
            SoundEvent sonido = a == ItemAbilities.AXE_STRIP ? SoundEvents.AXE_STRIP
                    : a == ItemAbilities.HOE_TILL ? SoundEvents.HOE_TILL : SoundEvents.SHOVEL_FLATTEN;
            level.playSound(player, pos, sonido, SoundSource.BLOCKS, 1f, 1f);
            if (!level.isClientSide) {
                level.setBlock(pos, nuevo, Block.UPDATE_ALL_IMMEDIATE);
                ObjetoConEnergia.setEnergia(stack, Math.max(0, ObjetoConEnergia.energia(stack) - coste()));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(ability) || ItemAbilities.DEFAULT_AXE_ACTIONS.contains(ability)
                || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(ability) || ItemAbilities.DEFAULT_HOE_ACTIONS.contains(ability);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    }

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
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal(modo3x3(stack) ? "Modo 3x3" : "Modo un bloque").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Agachado + clic derecho al aire: cambiar de modo").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Gasta " + coste() + " FE por bloque").withStyle(ChatFormatting.DARK_GRAY));
        com.voltaje.modulos.ModuloHerramientaItem.lineas(stack, tooltip);
    }
}
