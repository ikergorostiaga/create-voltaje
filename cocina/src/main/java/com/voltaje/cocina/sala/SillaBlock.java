package com.voltaje.cocina.sala;

import com.voltaje.cocina.CocinaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una silla: se sientan los clientes y también tú. Al ponerla junto a una mesa mira hacia ella. */
public class SillaBlock extends Block {

    public static final DirectionProperty MIRA = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
    private static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 9, 14);

    public SillaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(MIRA, Direction.NORTH).setValue(COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(MIRA, COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction mira = c.getHorizontalDirection();
        if (!(c.getLevel().getBlockState(c.getClickedPos().relative(mira)).getBlock() instanceof MesaBlock))
            for (Direction d : Direction.Plane.HORIZONTAL)
                if (c.getLevel().getBlockState(c.getClickedPos().relative(d)).getBlock() instanceof MesaBlock)
                    mira = d;
        return defaultBlockState().setValue(MIRA, mira);
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(MIRA, r.rotate(st.getValue(MIRA)));
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (!(s.getItem() instanceof DyeItem t) || st.getValue(COLOR) == t.getDyeColor())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) {
            l.setBlockAndUpdate(pos, st.setValue(COLOR, t.getDyeColor()));
            s.consume(1, p);
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (p.isShiftKeyDown() || p.isPassenger())
            return InteractionResult.PASS;
        if (!l.isClientSide && !ocupada(l, pos))
            sentar(l, pos, p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    public static boolean ocupada(Level l, BlockPos pos) {
        return !l.getEntitiesOfClass(AsientoEntity.class, new AABB(pos), a -> !a.getPassengers().isEmpty()).isEmpty();
    }

    public static boolean sentar(Level l, BlockPos pos, Entity e) {
        BlockState st = l.getBlockState(pos);
        if (!(st.getBlock() instanceof SillaBlock) || ocupada(l, pos))
            return false;
        AsientoEntity a = CocinaRegistro.ASIENTO.get().create(l);
        a.moveTo(pos.getX() + 0.5, pos.getY() + 0.28, pos.getZ() + 0.5, st.getValue(MIRA).toYRot(), 0);
        l.addFreshEntity(a);
        e.setYRot(a.getYRot());
        e.setYHeadRot(a.getYRot());
        return e.startRiding(a, true);
    }
}
