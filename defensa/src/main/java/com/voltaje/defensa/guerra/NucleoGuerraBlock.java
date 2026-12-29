package com.voltaje.defensa.guerra;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El núcleo de la guerra de bases, ver {@link NucleoGuerraBlockEntity}. Solo lo quita su equipo, y nunca en plena guerra. */
public class NucleoGuerraBlock extends BloqueDefensa<NucleoGuerraBlockEntity> {

    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 0, 16, 6, 16), Block.box(3, 6, 3, 13, 24, 13));

    public NucleoGuerraBlock(Properties p, Supplier<BlockEntityType<? extends NucleoGuerraBlockEntity>> tipo) {
        super(p, NucleoGuerraBlockEntity.class, tipo, FORMA);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof NucleoGuerraBlockEntity n && !n.puedeQuitar(player) ? 0 : super.getDestroyProgress(state, player, level, pos);
    }

    /** Los golpes a mano también le hacen daño, según lo que se lleve. */
    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        super.attack(state, level, pos, player);
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof NucleoGuerraBlockEntity n && n.enCurso()) {
            n.golpe(server, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * player.getAttackStrengthScale(0.5f), player.getUUID());
            player.resetAttackStrengthTicker();
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos desde, boolean movido) {
        super.neighborChanged(state, level, pos, block, desde, movido);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof NucleoGuerraBlockEntity n)
            n.mirarRedstone();
    }
}
