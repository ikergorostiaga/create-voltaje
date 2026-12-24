package com.voltaje.espacio.bandera;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.espacio.EspacioBlockEntities;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.luna.Luna;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una bandera en su mástil. Con un tinte cambia de color. En la Luna, sin viento, la aguanta un palo por arriba. */
public class BanderaBlock extends Block implements IBE<BanderaBlockEntity> {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape FORMA = Block.box(6, 0, 6, 10, 16, 10);

    public BanderaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos otroPos) {
        return d == Direction.DOWN && !canSurvive(st, level, pos) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : super.updateShape(st, d, otro, level, pos, otroPos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState st, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, st, quien, stack);
        if (Luna.es(level) && quien instanceof ServerPlayer p)
            Logro.dar(p, "bandera");
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState st, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (!(stack.getItem() instanceof DyeItem tinte))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                if (be.pintar(tinte.getDyeColor())) {
                    level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
                    if (!p.isCreative())
                        stack.shrink(1);
                }
            });
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FACING, r.rotate(st.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState st, Mirror m) {
        return st.rotate(m.getRotation(st.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMA;
    }

    @Override
    public Class<BanderaBlockEntity> getBlockEntityClass() {
        return BanderaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BanderaBlockEntity> getBlockEntityType() {
        return EspacioBlockEntities.BANDERA.get();
    }
}
