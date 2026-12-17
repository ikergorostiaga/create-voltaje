package com.voltaje.item;

import com.voltaje.Voltaje;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/** El modo 3x3 de la multiherramienta: al romper un bloque rompe también los 8 de alrededor. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class MultiherramientaEventos {

    private static boolean rompiendo = false;

    @SubscribeEvent
    public static void alRomper(BlockEvent.BreakEvent event) {
        if (rompiendo || !(event.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown())
            return;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof MultiherramientaItem herr) || !MultiherramientaItem.modo3x3(stack))
            return;
        Level level = player.level();
        BlockPos centro = event.getPos();
        BlockState original = event.getState();
        if (!herr.isCorrectToolForDrops(stack, original))
            return;
        float dureza = original.getDestroySpeed(level, centro);
        // El plano del cuadrado: perpendicular a hacia donde mira el jugador
        Direction.Axis eje = Math.abs(player.getXRot()) > 50 ? Direction.Axis.Y : player.getDirection().getAxis();
        rompiendo = true;
        try {
            for (int a = -1; a <= 1; a++)
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0)
                        continue;
                    BlockPos p = switch (eje) {
                        case X -> centro.offset(0, a, b);
                        case Y -> centro.offset(a, 0, b);
                        case Z -> centro.offset(a, b, 0);
                    };
                    BlockState st = level.getBlockState(p);
                    float d = st.getDestroySpeed(level, p);
                    if (st.isAir() || d < 0 || d > dureza + 3 || !herr.isCorrectToolForDrops(stack, st))
                        continue;
                    if (!MultiherramientaItem.tieneEnergia(stack))
                        return;
                    player.gameMode.destroyBlock(p);
                }
        } finally {
            rompiendo = false;
        }
    }
}
