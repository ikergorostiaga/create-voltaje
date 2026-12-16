package com.voltaje.antena;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Antena: manda energía sin cables a otras antenas del mismo canal.
 * - Clic derecho con la mano vacía: cambia de canal (1 a 16).
 * - Agachado + clic derecho: cambia entre emisora (luz roja) y receptora (luz verde).
 * Las emisoras reciben energía por cables; las receptoras la sueltan por todas sus caras.
 */
public class AntenaBlock extends Block implements IBE<AntenaBlockEntity> {

    public static final BooleanProperty EMISORA = BooleanProperty.create("emisora");
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 4, 14),
            Block.box(6, 4, 6, 10, 12, 10),
            Block.box(3, 12, 3, 13, 15, 13));

    public AntenaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(EMISORA, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EMISORA);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) {
            boolean emisora = !state.getValue(EMISORA);
            level.setBlockAndUpdate(pos, state.setValue(EMISORA, emisora));
            withBlockEntityDo(level, pos, be -> be.avisar(player, emisora));
        } else {
            withBlockEntityDo(level, pos, be -> be.siguienteCanal(player));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<AntenaBlockEntity> getBlockEntityClass() {
        return AntenaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AntenaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.ANTENA.get();
    }
}
