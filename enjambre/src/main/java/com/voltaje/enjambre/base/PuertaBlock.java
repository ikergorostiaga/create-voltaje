package com.voltaje.enjambre.base;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.enjambre.EnjambreBlockEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La puerta viva: las que se tocan hacen una sola, que se aparta sola cuando llega su dueño y se cierra detrás. */
public class PuertaBlock extends Block implements IBE<PuertaBlockEntity> {

    /** Hacia dónde se cruza, y si ahora mismo está apartada. */
    public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty ABIERTA = BlockStateProperties.OPEN;
    private static final VoxelShape Z = Block.box(0, 0, 5, 16, 16, 11), X = Block.box(5, 0, 0, 11, 16, 16);

    public PuertaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(EJE, Direction.Axis.Z).setValue(ABIERTA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(EJE, ABIERTA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        // si toca a otra, sigue su misma dirección
        for (Direction d : Direction.values()) {
            BlockState st = c.getLevel().getBlockState(c.getClickedPos().relative(d));
            if (st.is(this) && d.getAxis() != st.getValue(EJE))
                return defaultBlockState().setValue(EJE, st.getValue(EJE));
        }
        return defaultBlockState().setValue(EJE, c.getHorizontalDirection().getAxis());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return st.getValue(EJE) == Direction.Axis.Z ? Z : X;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return st.getValue(ABIERTA) ? Shapes.empty() : getShape(st, l, q, c);
    }

    @Override
    protected VoxelShape getVisualShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return Shapes.empty();
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType t) {
        return false;
    }

    @Override
    public void setPlacedBy(Level l, BlockPos q, BlockState st, @Nullable LivingEntity quien, ItemStack s) {
        super.setPlacedBy(l, q, st, quien, s);
        if (quien instanceof ServerPlayer p) {
            if (l.getBlockEntity(q) instanceof PuertaBlockEntity e)
                e.plantar(p);
            MuroBlock.recordar(l, q, st, p);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos q, Player p, BlockHitResult hit) {
        if (!l.isClientSide && l.getBlockEntity(q) instanceof PuertaBlockEntity e)
            e.cambiar(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    public BlockState playerWillDestroy(Level l, BlockPos q, BlockState st, Player p) {
        if (!l.isClientSide && p.isCreative())
            MuroBlock.quitar(l, q, p);
        return super.playerWillDestroy(l, q, st, p);
    }

    @Override
    public void playerDestroy(Level l, Player p, BlockPos q, BlockState st, @Nullable BlockEntity be, ItemStack con) {
        if (l.isClientSide || MuroBlock.quitar(l, q, p))
            super.playerDestroy(l, p, q, st, be, con);
    }

    @Override
    public boolean dropFromExplosion(Explosion e) {
        return false;
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos q, BlockState nuevo, boolean mueve) {
        IBE.onRemove(st, l, q, nuevo);
    }

    @Override
    public Class<PuertaBlockEntity> getBlockEntityClass() {
        return PuertaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PuertaBlockEntity> getBlockEntityType() {
        return EnjambreBlockEntities.PUERTA.get();
    }

    @Override
    public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> t, TooltipFlag f) {
        super.appendHoverText(s, c, t, f);
        t.add(Component.translatable("edificio.voltaje_enjambre.puerta").withStyle(ChatFormatting.GRAY));
    }
}
