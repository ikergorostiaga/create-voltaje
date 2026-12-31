package com.voltaje.planeta.centro;

import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El capullo donde duerme el Escorpión de cristal. Al tocarlo se rompe y sale. */
public class CapulloBlock extends Block {

    private static final VoxelShape FORMA = box(1, 0, 1, 15, 16, 15);

    public CapulloBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext ctx) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult h) {
        if (level instanceof ServerLevel l) {
            if (l.getDifficulty() == Difficulty.PEACEFUL) {
                p.displayClientMessage(Component.literal("Algo se mueve dentro, pero en modo pacífico no sale").withStyle(ChatFormatting.GOLD), true);
                return InteractionResult.CONSUME;
            }
            if (!despertar(l, pos))
                p.displayClientMessage(Component.literal("Necesita más sitio alrededor: siete por siete, y cinco de alto").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lo rompe y hace salir al escorpión, si cabe. */
    public static boolean despertar(ServerLevel l, BlockPos p) {
        EscorpionEntity e = PlanetaRegistro.ESCORPION.get().create(l);
        if (e == null)
            return false;
        e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, l.random.nextFloat() * 360, 0);
        BlockState st = l.getBlockState(p);
        l.removeBlock(p, false);
        if (!l.noCollision(e, e.getBoundingBox().deflate(0.5, 0, 0.5).move(0, 0.6, 0))) {
            l.setBlockAndUpdate(p, st);
            return false;
        }
        l.levelEvent(2001, p, Block.getId(st));
        l.sendParticles(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 60, 0.4, 0.4, 0.4, 0.2);
        l.addFreshEntity(e);
        return true;
    }

    @Override
    public void animateTick(BlockState st, Level l, BlockPos p, RandomSource r) {
        if (r.nextInt(3) == 0)
            l.addParticle(ParticleTypes.END_ROD, p.getX() + r.nextDouble(), p.getY() + r.nextDouble(), p.getZ() + r.nextDouble(), r.nextGaussian() * 0.02, 0.02, r.nextGaussian() * 0.02);
    }
}
