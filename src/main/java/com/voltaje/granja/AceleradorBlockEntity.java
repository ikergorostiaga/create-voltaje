package com.voltaje.granja;

import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Acelerador de cultivos: gasta FE para dar "ticks de crecimiento" extra a las plantas
 * de su área, así crecen varias veces más rápido. Sirve para cultivos, brotes, caña, cactus...
 */
public class AceleradorBlockEntity extends MaquinaGranja {

    public AceleradorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 0, 0);
    }

    @Override
    protected String nombre() {
        return "Acelerador de cultivos";
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (!gastar(VoltajeConfig.get(VoltajeConfig.ACELERADOR_FE_PER_TICK))) {
            trabajando = false;
            return;
        }
        trabajando = true;
        int r = radio();
        int veces = VoltajeConfig.get(VoltajeConfig.ACELERADOR_TICKS_EXTRA);
        for (int i = 0; i < veces; i++) {
            BlockPos p = worldPosition.offset(level.random.nextInt(2 * r + 1) - r, level.random.nextInt(4) - 1,
                    level.random.nextInt(2 * r + 1) - r);
            BlockState st = level.getBlockState(p);
            if (!st.isRandomlyTicking() || !esPlanta(st))
                continue;
            st.randomTick(level, p, level.random);
            if (level.random.nextInt(12) == 0)
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5,
                        2, 0.25, 0.25, 0.25, 0);
        }
    }

    private static boolean esPlanta(BlockState st) {
        return st.getBlock() instanceof BonemealableBlock || st.is(BlockTags.CROPS) || st.is(BlockTags.SAPLINGS)
                || st.getBlock() instanceof SugarCaneBlock || st.getBlock() instanceof CactusBlock
                || st.getBlock() instanceof NetherWartBlock;
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Gasta " + VoltajeConfig.get(VoltajeConfig.ACELERADOR_FE_PER_TICK) + " FE/t")
                .withStyle(ChatFormatting.GRAY));
    }
}
