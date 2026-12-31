package com.voltaje.cromo.ciudad.bloque;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.cromo.ciudad.CiudadBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un proyector de anuncios. En una pared, el anuncio sale plano y enorme; en el suelo, un holograma que da vueltas. */
public class AnuncioBlock extends HorizontalDirectionalBlock implements IBE<AnuncioBlockEntity>, IWrenchable {

    public static final BooleanProperty SUELO = BooleanProperty.create("suelo");
    public static final MapCodec<AnuncioBlock> CODEC = simpleCodec(AnuncioBlock::new);
    private static final VoxelShape N = Block.box(2, 0, 12, 14, 4, 16), S = Block.box(2, 0, 0, 14, 4, 4), E = Block.box(0, 0, 2, 4, 4, 14), W = Block.box(12, 0, 2, 16, 4, 14), BASE = Block.box(3, 0, 3, 13, 5, 13);

    public AnuncioBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SUELO, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, SUELO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction cara = c.getClickedFace();
        return defaultBlockState().setValue(SUELO, cara.getAxis().isVertical()).setValue(FACING, cara.getAxis().isVertical() ? c.getHorizontalDirection().getOpposite() : cara);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext c) {
        if (st.getValue(SUELO))
            return BASE;
        return switch (st.getValue(FACING)) {
            case SOUTH -> S;
            case EAST -> E;
            case WEST -> W;
            default -> N;
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext c) {
        return Shapes.empty();
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.MODEL;
    }

    /** Clic derecho: el siguiente anuncio. Agachado: más grande. */
    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                if (p.isShiftKeyDown())
                    be.crecer();
                else
                    be.siguiente();
                p.displayClientMessage(Component.literal(be.nombre() + " (" + be.ancho() + " x " + be.alto() + ")"), true);
                level.playSound(null, pos, SoundEvents.UI_STONECUTTER_SELECT_RECIPE, SoundSource.BLOCKS, 0.6f, 1.6f);
            });
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult onWrenched(BlockState st, UseOnContext c) {
        if (!c.getLevel().isClientSide)
            withBlockEntityDo(c.getLevel(), c.getClickedPos(), AnuncioBlockEntity::crecer);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<AnuncioBlockEntity> getBlockEntityClass() {
        return AnuncioBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AnuncioBlockEntity> getBlockEntityType() {
        return CiudadBlocks.ANUNCIO_BE.get();
    }
}
