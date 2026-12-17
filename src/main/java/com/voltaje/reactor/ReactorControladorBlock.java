package com.voltaje.reactor;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Controlador del reactor de fusión. Va en el centro de una cara de un cubo hueco de 3x3x3 hecho de
 * carcasa (o cristal) del reactor, mirando hacia fuera. Por dentro, el hueco del centro tiene que estar vacío.
 */
public class ReactorControladorBlock extends HorizontalDirectionalBlock implements IBE<ReactorBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<ReactorControladorBlock> CODEC = simpleCodec(ReactorControladorBlock::new);
    public static final BooleanProperty FORMADO = BooleanProperty.create("formado");
    public static final BooleanProperty ACTIVA = BooleanProperty.create("activa");

    public ReactorControladorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(FORMADO, false).setValue(ACTIVA, false));
    }

    public static int luz(BlockState state) {
        return state.getValue(ACTIVA) ? 15 : state.getValue(FORMADO) ? 6 : 0;
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMADO, ACTIVA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    /** Con algo en la mano se coloca o se usa el objeto (para poder poner bloques, botones o cables pegados). */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                be.comprobar();
                player.displayClientMessage(Component.literal(be.estadoTexto()), true);
            });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, ReactorBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Plasma girando dentro de la cámara cuando está encendido. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVA))
            return;
        BlockPos c = pos.relative(state.getValue(FACING).getOpposite());
        double t = (level.getGameTime() % 40) / 40.0 * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double a = t + i * Math.PI * 2 / 3 + random.nextDouble() * 0.3;
            level.addParticle(ParticleTypes.END_ROD, c.getX() + 0.5 + Math.cos(a) * 0.35, c.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    c.getZ() + 0.5 + Math.sin(a) * 0.35, 0, 0, 0);
        }
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5,
                (random.nextDouble() - 0.5) * 0.2, (random.nextDouble() - 0.5) * 0.2, (random.nextDouble() - 0.5) * 0.2);
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5, 0, 0.01, 0);
    }

    @Override
    public Class<ReactorBlockEntity> getBlockEntityClass() {
        return ReactorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ReactorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.REACTOR.get();
    }
}
