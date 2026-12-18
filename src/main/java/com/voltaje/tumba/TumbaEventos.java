package com.voltaje.tumba;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Al morir un jugador, sus cosas van a una tumba en vez de quedarse tiradas por el suelo. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class TumbaEventos {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alMorir(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !VoltajeConfig.get(VoltajeConfig.TUMBA_ACTIVA) || event.getDrops().isEmpty())
            return;
        ServerLevel level = p.serverLevel();
        BlockPos pos = sitio(level, p.blockPosition());
        if (pos == null)
            return;
        BlockState st = VoltajeBlocks.TUMBA.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, p.getDirection().getOpposite());
        if (!level.setBlock(pos, st, 3) || !(level.getBlockEntity(pos) instanceof TumbaBlockEntity t))
            return;
        List<ItemStack> cosas = new ArrayList<>();
        for (ItemEntity e : event.getDrops())
            cosas.add(e.getItem());
        t.llenar(p, cosas);
        event.setCanceled(true);
        p.sendSystemMessage(Component.literal("Tus cosas están en una tumba en " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ())
                .withStyle(ChatFormatting.GOLD));
    }

    /** Un sitio libre cerca de donde murió (subiendo o bajando un poco si hace falta). */
    private static BlockPos sitio(ServerLevel level, BlockPos muerte) {
        int min = level.getMinBuildHeight() + 1, max = level.getMaxBuildHeight() - 2;
        BlockPos base = new BlockPos(muerte.getX(), Math.max(min, Math.min(max, muerte.getY())), muerte.getZ());
        for (int dy = 0; dy <= 24; dy++) {
            BlockPos q = base.above(dy);
            if (q.getY() <= max && libre(level, q))
                return q;
        }
        for (int dy = 1; dy <= 24; dy++) {
            BlockPos q = base.below(dy);
            if (q.getY() >= min && libre(level, q))
                return q;
        }
        return null;
    }

    private static boolean libre(ServerLevel level, BlockPos q) {
        BlockState st = level.getBlockState(q);
        return level.getWorldBorder().isWithinBounds(q) && (st.isAir() || st.canBeReplaced())
                && !(st.getBlock() instanceof TumbaBlock);
    }
}
