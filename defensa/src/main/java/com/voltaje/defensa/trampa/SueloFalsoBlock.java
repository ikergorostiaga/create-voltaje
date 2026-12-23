package com.voltaje.defensa.trampa;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Suelo falso: se disfraza del bloque de al lado y se abre de golpe cuando lo pisa un enemigo. */
public class SueloFalsoBlock extends Block implements IBE<SueloFalsoBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ABIERTO = BlockStateProperties.OPEN;
    /** Si va disfrazado de otro bloque (entonces lo dibuja el block entity). */
    public static final BooleanProperty DISFRAZ = BooleanProperty.create("disfraz");

    private final Supplier<BlockEntityType<? extends SueloFalsoBlockEntity>> tipo;

    public SueloFalsoBlock(Properties p, Supplier<BlockEntityType<? extends SueloFalsoBlockEntity>> tipo) {
        super(p);
        this.tipo = tipo;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ABIERTO, false).setValue(DISFRAZ, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ABIERTO, DISFRAZ);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    /** Al ponerlo ya se disfraza solo del bloque que más se repita a su alrededor. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof SueloFalsoBlockEntity b))
            return;
        BlockState mejor = null;
        int votos = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState c = de(level, pos.relative(d));
            if (c == null)
                continue;
            int n = 0;
            for (Direction o : Direction.Plane.HORIZONTAL)
                if (c == de(level, pos.relative(o)))
                    n++;
            if (n > votos) {
                votos = n;
                mejor = c;
            }
        }
        if (mejor != null)
            b.disfrazar(mejor);
    }

    @Nullable
    private static BlockState de(Level level, BlockPos p) {
        if (level.getBlockEntity(p) instanceof SueloFalsoBlockEntity b)
            return b.disfraz();
        BlockState st = level.getBlockState(p);
        return vale(level, p, st) ? st : null;
    }

    private static boolean vale(Level level, BlockPos p, BlockState st) {
        return !st.isAir() && !st.hasBlockEntity() && st.getRenderShape() == RenderShape.MODEL && st.isCollisionShapeFullBlock(level, p);
    }

    /** Clic derecho con un bloque: se disfraza de él, sin gastarlo. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(asItem()) || !(stack.getItem() instanceof BlockItem bi) || !(level.getBlockEntity(pos) instanceof SueloFalsoBlockEntity b))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        BlockState st = bi.getBlock().getStateForPlacement(new BlockPlaceContext(player, hand, stack, hit));
        if (st == null || !vale(level, pos, st))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            b.disfrazar(st);
            level.playSound(null, pos, st.getSoundType(level, pos, player).getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
        super.stepOn(level, pos, state, e);
        if (!level.isClientSide && e instanceof Enemy && e.isAlive() && level.getBlockEntity(pos) instanceof SueloFalsoBlockEntity b)
            b.pisar();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos desde, boolean movido) {
        super.neighborChanged(state, level, pos, block, desde, movido);
        if (!level.isClientSide && level.hasNeighborSignal(pos) && level.getBlockEntity(pos) instanceof SueloFalsoBlockEntity b)
            b.abrir(0);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(ABIERTO) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(ABIERTO) || state.getValue(DISFRAZ) ? RenderShape.INVISIBLE : RenderShape.MODEL;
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
    public Class<SueloFalsoBlockEntity> getBlockEntityClass() {
        return SueloFalsoBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SueloFalsoBlockEntity> getBlockEntityType() {
        return tipo.get();
    }
}
