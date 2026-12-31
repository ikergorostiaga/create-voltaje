package com.voltaje.cromo.ciber;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.cromo.CromoBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El sillón de inmersión: los pies y la cabecera, con el casco. FACING va de los pies a la cabecera, y el que se sienta mira al revés. */
public class SillonRedBlock extends HorizontalDirectionalBlock implements IBE<SillonRedBlockEntity> {

    public enum Parte implements StringRepresentable {
        PIES("pies"), CABECERA("cabecera");

        private final String id;

        Parte(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);
    public static final MapCodec<SillonRedBlock> CODEC = simpleCodec(SillonRedBlock::new);
    private static final VoxelShape PIES = Block.box(1, 0, 1, 15, 10, 15), CABECERA = Block.box(1, 0, 1, 15, 16, 15);

    public SillonRedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PARTE, Parte.PIES));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PARTE);
    }

    /** Dónde está el otro bloque. */
    private static BlockPos otro(BlockPos pos, BlockState st) {
        return pos.relative(st.getValue(PARTE) == Parte.PIES ? st.getValue(FACING) : st.getValue(FACING).getOpposite());
    }

    /** El block entity, que está en los pies, desde cualquiera de los dos bloques. */
    @Nullable
    public static SillonRedBlockEntity sillon(BlockGetter level, BlockPos pos, BlockState st) {
        if (!(st.getBlock() instanceof SillonRedBlock))
            return null;
        return level.getBlockEntity(st.getValue(PARTE) == Parte.PIES ? pos : otro(pos, st)) instanceof SillonRedBlockEntity s ? s : null;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction d = ctx.getHorizontalDirection();
        BlockPos cabecera = ctx.getClickedPos().relative(d);
        return ctx.getLevel().getBlockState(cabecera).canBeReplaced(ctx) && ctx.getLevel().getWorldBorder().isWithinBounds(cabecera)
                ? defaultBlockState().setValue(FACING, d) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState st, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, st, quien, stack);
        if (!level.isClientSide) {
            level.setBlock(otro(pos, st), st.setValue(PARTE, Parte.CABECERA), Block.UPDATE_ALL);
            level.blockUpdated(pos, Blocks.AIR);
            st.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
        }
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction lado, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos posVecino) {
        Direction hacia = st.getValue(PARTE) == Parte.PIES ? st.getValue(FACING) : st.getValue(FACING).getOpposite();
        if (lado == hacia && !(vecino.is(this) && vecino.getValue(PARTE) != st.getValue(PARTE)))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(st, lado, vecino, level, pos, posVecino);
    }

    /** En creativo, que al romper la cabecera no salte un sillón de los pies. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState st, Player p) {
        if (!level.isClientSide && p.isCreative() && st.getValue(PARTE) == Parte.CABECERA) {
            BlockPos pies = otro(pos, st);
            BlockState x = level.getBlockState(pies);
            if (x.is(this) && x.getValue(PARTE) == Parte.PIES) {
                level.setBlock(pies, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(p, 2001, pies, Block.getId(x));
            }
        }
        return super.playerWillDestroy(level, pos, st, p);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        SillonRedBlockEntity s = sillon(level, pos, st);
        if (s == null || p.isPassenger() || p.isShiftKeyDown())
            return InteractionResult.PASS;
        if (p instanceof net.minecraft.server.level.ServerPlayer x)
            s.abrir(x);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState st, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        if (!st.is(nuevo.getBlock()) && level.getBlockEntity(pos) instanceof SillonRedBlockEntity s)
            s.alRomper();
        IBE.onRemove(st, level, pos, nuevo);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return st.getValue(PARTE) == Parte.PIES ? PIES : CABECERA;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState st) {
        return st.getValue(PARTE) == Parte.PIES ? IBE.super.newBlockEntity(pos, st) : null;
    }

    @Override
    public Class<SillonRedBlockEntity> getBlockEntityClass() {
        return SillonRedBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SillonRedBlockEntity> getBlockEntityType() {
        return CromoBlockEntities.SILLON_RED.get();
    }
}
