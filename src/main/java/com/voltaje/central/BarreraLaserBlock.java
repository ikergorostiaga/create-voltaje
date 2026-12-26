package com.voltaje.central;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Barrera láser: tres rayos rojos hasta la pared de enfrente. Quema a quien los cruza y da señal de alarma. Con redstone se apaga;
 * con clic derecho se elige si es fija o va a pulsos.
 */
public class BarreraLaserBlock extends HorizontalDirectionalBlock implements IBE<BarreraLaserBlockEntity>, IWrenchable {

    public static final MapCodec<BarreraLaserBlock> CODEC = simpleCodec(BarreraLaserBlock::new);
    /** Los rayos están puestos; ha pillado a alguien hace poco. */
    public static final BooleanProperty ACTIVA = BlockStateProperties.LIT, ALERTA = BlockStateProperties.TRIGGERED;
    private static final VoxelShape[] FORMAS = { box(3, 0, 0, 13, 16, 5), box(11, 0, 3, 16, 16, 13), box(3, 0, 11, 13, 16, 16), box(0, 0, 3, 5, 16, 13) };

    public BarreraLaserBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVA, false).setValue(ALERTA, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ACTIVA, ALERTA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction cara = ctx.getClickedFace();
        return defaultBlockState().setValue(FACING, cara.getAxis().isHorizontal() ? cara : ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMAS[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            if (be.propia()) {
                player.displayClientMessage(Component.literal("Va con la corriente de la central: no se deja tocar").withStyle(ChatFormatting.RED), true);
                return;
            }
            boolean pulsos = be.cambiarRitmo();
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4f, 1.4f);
            player.displayClientMessage(Component.literal(pulsos ? "A pulsos: 2 segundos sí, 2 no" : "Fija").withStyle(ChatFormatting.AQUA), true);
        });
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction d) {
        return state.getValue(ALERTA) ? 15 : 0;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(ALERTA))
            level.setBlockAndUpdate(pos, state.setValue(ALERTA, false));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(FACING, r.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(FACING)));
    }

    @Override
    public Class<BarreraLaserBlockEntity> getBlockEntityClass() {
        return BarreraLaserBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BarreraLaserBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BARRERA_LASER.get();
    }
}
