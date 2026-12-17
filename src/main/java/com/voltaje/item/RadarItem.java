package com.voltaje.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/**
 * Radar de minerales: clic derecho marca durante 10 segundos las menas que hay cerca (se ven a través
 * de la piedra) y dice cuáles hay.
 */
public class RadarItem extends Item implements ObjetoConEnergia {

    public RadarItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 50_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int fe = VoltajeConfig.get(VoltajeConfig.RADAR_FE);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("El radar no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        int r = VoltajeConfig.get(VoltajeConfig.RADAR_RADIO);
        BlockPos centro = player.blockPosition();
        if (level.isClientSide) {
            com.voltaje.client.RadarCliente.escanear(level, centro, r);
        } else {
            if (!player.isCreative())
                ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
            player.displayClientMessage(resumen(level, centro, r), true);
            level.playSound(null, centro, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.6f, 1.8f);
        }
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static boolean esMena(BlockState state) {
        return state.is(Tags.Blocks.ORES);
    }

    /** "12 menas: 7 Mineral de hierro, 3 Carbón... (la más cercana a 4 bloques)". */
    private static Component resumen(Level level, BlockPos centro, int r) {
        Map<Block, Integer> cuenta = new HashMap<>();
        double cerca = Double.MAX_VALUE;
        Block masCerca = null;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++)
            for (int y = -r; y <= r; y++)
                for (int z = -r; z <= r; z++) {
                    p.set(centro.getX() + x, centro.getY() + y, centro.getZ() + z);
                    BlockState st = level.getBlockState(p);
                    if (!esMena(st))
                        continue;
                    cuenta.merge(st.getBlock(), 1, Integer::sum);
                    double d = Math.sqrt(x * x + y * y + z * z);
                    if (d < cerca) {
                        cerca = d;
                        masCerca = st.getBlock();
                    }
                }
        if (cuenta.isEmpty())
            return Component.literal("Radar: no hay menas cerca").withStyle(ChatFormatting.GRAY);
        int total = cuenta.values().stream().mapToInt(Integer::intValue).sum();
        List<Map.Entry<Block, Integer>> lista = new ArrayList<>(cuenta.entrySet());
        lista.sort((a, b) -> b.getValue() - a.getValue());
        MutableComponent c = Component.literal("Radar: " + total + " menas. ").withStyle(ChatFormatting.AQUA);
        for (int i = 0; i < Math.min(3, lista.size()); i++) {
            if (i > 0)
                c.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            c.append(Component.literal(lista.get(i).getValue() + " ").withStyle(ChatFormatting.WHITE))
                    .append(lista.get(i).getKey().getName().copy().withStyle(ChatFormatting.WHITE));
        }
        c.append(Component.literal(" (la más cercana: ").withStyle(ChatFormatting.GRAY))
                .append(masCerca.getName().copy().withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(" a " + Math.round(cerca) + " bloques)").withStyle(ChatFormatting.GRAY));
        return c;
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
        tooltip.add(Component.literal("Clic derecho: marca las menas que hay a " + VoltajeConfig.get(VoltajeConfig.RADAR_RADIO)
                + " bloques (se ven a través de la piedra)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal(VoltajeConfig.get(VoltajeConfig.RADAR_FE) + " FE por uso").withStyle(ChatFormatting.DARK_GRAY));
    }
}
