package com.voltaje.ascensor;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Botonera de la cabina: se pone en una pared de la cabina (como un botón).
 * Clic derecho: sube un piso. Agachado + clic derecho: baja un piso. Funciona parado y en marcha.
 */
public class BotoneraBlock extends FaceAttachedHorizontalDirectionalBlock {

    public static final com.mojang.serialization.MapCodec<BotoneraBlock> CODEC = simpleCodec(BotoneraBlock::new);

    private static final VoxelShape PARED_N = Block.box(5, 3, 14, 11, 13, 16);
    private static final VoxelShape PARED_S = Block.box(5, 3, 0, 11, 13, 2);
    private static final VoxelShape PARED_O = Block.box(14, 3, 5, 16, 13, 11);
    private static final VoxelShape PARED_E = Block.box(0, 3, 5, 2, 13, 11);
    private static final VoxelShape SUELO_NS = Block.box(5, 0, 3, 11, 2, 13);
    private static final VoxelShape SUELO_EO = Block.box(3, 0, 5, 13, 2, 11);
    private static final VoxelShape TECHO_NS = Block.box(5, 14, 3, 11, 16, 13);
    private static final VoxelShape TECHO_EO = Block.box(3, 14, 5, 13, 16, 11);

    public BotoneraBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.WALL));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        Direction f = state.getValue(FACING);
        boolean ns = f.getAxis() == Direction.Axis.Z;
        return switch (state.getValue(FACE)) {
            case FLOOR -> ns ? SUELO_NS : SUELO_EO;
            case CEILING -> ns ? TECHO_NS : TECHO_EO;
            default -> switch (f) {
                case SOUTH -> PARED_S;
                case WEST -> PARED_O;
                case EAST -> PARED_E;
                default -> PARED_N;
            };
        };
    }

    /** El motor de ascensor más cercano (la botonera está en su cabina). */
    @Nullable
    public static MotorAscensorBlockEntity motorCercano(Level level, BlockPos pos) {
        MotorAscensorBlockEntity mejor = null;
        double dist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-6, -6, -6), pos.offset(6, 6, 6)))
            if (level.getBlockEntity(p) instanceof MotorAscensorBlockEntity m) {
                double d = p.distSqr(pos);
                if (d < dist) {
                    dist = d;
                    mejor = m;
                }
            }
        return mejor;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5f, 1.4f);
        MotorAscensorBlockEntity m = motorCercano(level, pos);
        if (m == null) {
            player.displayClientMessage(Component.literal("No hay ningún motor de ascensor cerca"), true);
            return InteractionResult.SUCCESS;
        }
        boolean subir = !player.isShiftKeyDown();
        Integer destino = Pisos.siguiente(Pisos.pisos(level, m.rail()), m.getBlockPos().getY(), subir);
        if (destino == null) {
            player.displayClientMessage(Component.literal(subir ? "Ya estás en el piso de arriba" : "Ya estás en el piso de abajo"), true);
            return InteractionResult.SUCCESS;
        }
        m.viajar(destino, player);
        return InteractionResult.SUCCESS;
    }
}
