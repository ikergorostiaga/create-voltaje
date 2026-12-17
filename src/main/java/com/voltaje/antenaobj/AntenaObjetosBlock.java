package com.voltaje.antenaobj;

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
 * Antena de objetos: como la antena de energía, pero manda objetos.
 * - Clic derecho con la mano vacía: cambia de canal (1 a 16).
 * - Agachado + clic derecho: cambia entre emisora (luz roja) y receptora (luz verde).
 * A la emisora se le meten cosas con tolvas, embudos o tubos; la receptora las suelta en los
 * inventarios que tenga pegados (o se pueden sacar de ella).
 */
public class AntenaObjetosBlock extends Block implements IBE<AntenaObjetosBlockEntity> {

    public static final BooleanProperty EMISORA = BooleanProperty.create("emisora");
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 6, 15),
            Block.box(6, 6, 6, 10, 12, 10),
            Block.box(3, 12, 3, 13, 15, 13));

    public AntenaObjetosBlock(Properties properties) {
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
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, AntenaObjetosBlockEntity::soltarContenido);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<AntenaObjetosBlockEntity> getBlockEntityClass() {
        return AntenaObjetosBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AntenaObjetosBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.ANTENA_OBJETOS.get();
    }
}
