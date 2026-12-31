package com.voltaje.cromo.ciber;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un terminal con datos dentro. Clic derecho y toca romper el código; una vez vacío, no da más. */
public class NodoBlock extends Block {

    public static final BooleanProperty BOVEDA = BooleanProperty.create("boveda"), VACIO = BooleanProperty.create("vacio");
    private static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 24, 14);

    public NodoBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(BOVEDA, false).setValue(VACIO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BOVEDA, VACIO);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (st.getValue(VACIO))
            return InteractionResult.PASS;
        if (p instanceof ServerPlayer s)
            Sesiones.abrirNodo(s, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (st.getValue(VACIO) || r.nextInt(2) == 0)
            return;
        var c = st.getValue(BOVEDA) ? new org.joml.Vector3f(0.75f, 0.35f, 1) : new org.joml.Vector3f(1, 0.75f, 0.2f);
        level.addParticle(new DustParticleOptions(c, 0.7f), pos.getX() + 0.2 + r.nextDouble() * 0.6, pos.getY() + 1.5, pos.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.08, 0);
    }
}
