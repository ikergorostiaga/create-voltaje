package com.voltaje.cromo.ciber;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El círculo de luz por el que se vuelve al cuerpo con todo lo robado: hay que quedarse dentro un par de segundos. */
public class SalidaBlock extends Block {

    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 3, 16);

    public SalidaBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide)
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("Métete dentro y espera para desconectarte").withStyle(net.minecraft.ChatFormatting.AQUA), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        for (int i = 0; i < 4; i++) {
            double a = r.nextDouble() * Mth.TWO_PI;
            level.addParticle(new DustParticleOptions(new org.joml.Vector3f(0.25f, 0.95f, 1), 0.9f), pos.getX() + 0.5 + Math.cos(a) * 0.9, pos.getY() + r.nextDouble() * 2.4, pos.getZ() + 0.5 + Math.sin(a) * 0.9, 0, 0.12, 0);
        }
    }
}
