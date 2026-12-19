package com.voltaje.accion;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;

/**
 * Trampolín eléctrico: con energía te lanza hacia arriba a la altura elegida (clic derecho cambia entre 1, 2 y 3) y
 * nunca te hace daño al caer en él. Agachado aterrizas sin rebotar.
 */
public class TrampolinBlock extends BloqueConBE<AccionBlockEntity> {

    public static final IntegerProperty ALTURA = IntegerProperty.create("altura", 1, 3);
    /** Velocidad hacia arriba de cada altura, y los bloques que sube más o menos. */
    static final double[] IMPULSO = { 0, 1.0, 1.4, 1.9 };
    public static final int[] BLOQUES = { 0, 5, 9, 15 };

    public TrampolinBlock(Properties properties, Supplier<BlockEntityType<? extends AccionBlockEntity>> tipo) {
        super(properties, AccionBlockEntity.class, tipo, Block.box(0, 0, 0, 16, 12, 16));
        registerDefaultState(defaultBlockState().setValue(ALTURA, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ALTURA);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // el trampolín amortigua: nunca hace daño caer en él
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter getter, Entity entity) {
        Level level = entity.level();
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getY() - 0.2, entity.getZ());
        BlockState st = level.getBlockState(pos);
        if (entity.isSuppressingBounce() || !st.is(this) || !st.getValue(ACTIVA)) {
            super.updateEntityAfterFallOn(getter, entity);
            return;
        }
        Vec3 v = entity.getDeltaMovement();
        entity.setDeltaMovement(v.x, IMPULSO[st.getValue(ALTURA)], v.z);
        entity.resetFallDistance();
        if (level instanceof ServerLevel sl && level.getBlockEntity(pos) instanceof AccionBlockEntity be) {
            be.gastar();
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), pos.getY() + 0.8, entity.getZ(), 8, 0.3, 0.05, 0.3, 0.2);
            level.playSound(null, pos, SoundEvents.SLIME_BLOCK_FALL, SoundSource.BLOCKS, 0.7f, 1.2f + st.getValue(ALTURA) * 0.15f);
        }
    }
}
