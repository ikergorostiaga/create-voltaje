package com.voltaje.espacio.carga;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.espacio.cohete.CoheteLunarEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La torre de carga: cuatro bloques de alto que se ponen de una vez, al lado de una plataforma. La de abajo es la que manda. */
public class TorreCargaBlock extends Block implements IBE<TorreCargaBlockEntity>, IWrenchable {

    public static final int ALTO = 4;
    /** Hacia dónde queda la plataforma. */
    public static final DirectionProperty FRENTE = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty PARTE = IntegerProperty.create("parte", 0, ALTO - 1);
    private static final VoxelShape BASE = Block.box(0, 0, 0, 16, 16, 16), MASTIL = Block.box(2, 0, 2, 14, 16, 14);

    private final Supplier<BlockEntityType<? extends TorreCargaBlockEntity>> tipo;

    public TorreCargaBlock(Properties properties, Supplier<BlockEntityType<? extends TorreCargaBlockEntity>> tipo) {
        super(properties);
        this.tipo = tipo;
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH).setValue(PARTE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FRENTE, PARTE);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext context) {
        return st.getValue(PARTE) == 0 ? BASE : MASTIL;
    }

    static BlockPos base(BlockState st, BlockPos pos) {
        return pos.below(st.getValue(PARTE));
    }

    // ------------------------------------------------------------------ ponerla y quitarla

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos p = ctx.getClickedPos();
        Level l = ctx.getLevel();
        if (p.getY() + ALTO > l.getMaxBuildHeight())
            return null;
        for (int i = 1; i < ALTO; i++)
            if (!l.getBlockState(p.above(i)).canBeReplaced(ctx)) {
                if (ctx.getPlayer() != null && !l.isClientSide)
                    ctx.getPlayer().displayClientMessage(Component.literal("La torre necesita cuatro bloques libres de alto"), true);
                return null;
            }
        // mira sola hacia la plataforma
        Direction d = ctx.getHorizontalDirection();
        for (Direction q : Direction.Plane.HORIZONTAL)
            if (junto(l, p, q) != null) {
                d = q;
                break;
            }
        return defaultBlockState().setValue(FRENTE, d);
    }

    /** El centro de la plataforma que hay hacia ese lado, a su altura o un bloque por debajo. */
    @Nullable
    static BlockPos junto(Level l, BlockPos p, Direction d) {
        BlockPos c = CoheteLunarEntity.plataforma(l, p.relative(d));
        return c != null ? c : CoheteLunarEntity.plataforma(l, p.relative(d).below());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState st, @Nullable LivingEntity quien, ItemStack stack) {
        for (int i = 1; i < ALTO; i++)
            level.setBlock(pos.above(i), st.setValue(PARTE, i), Block.UPDATE_ALL);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TorreCargaBlockEntity t)
            t.nombrePorDefecto(stack);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, LevelAccessor level, BlockPos pos, BlockPos otroPos) {
        int n = st.getValue(PARTE);
        boolean falta = d == Direction.UP && n < ALTO - 1 && !(otro.is(this) && otro.getValue(PARTE) == n + 1)
                || d == Direction.DOWN && n > 0 && !(otro.is(this) && otro.getValue(PARTE) == n - 1);
        return falta ? Blocks.AIR.defaultBlockState() : super.updateShape(st, d, otro, level, pos, otroPos);
    }

    /** En creativo no suelta nada; si no, suelta una sola torre se rompa por donde se rompa. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState st, Player p) {
        if (!level.isClientSide && st.getValue(PARTE) > 0) {
            BlockPos b = base(st, pos);
            if (level.getBlockState(b).is(this))
                level.destroyBlock(b, !p.isCreative() && p.hasCorrectToolForDrops(st), p);
        }
        return super.playerWillDestroy(level, pos, st, p);
    }

    @Override
    protected void onRemove(BlockState st, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        if (!st.is(nuevo.getBlock()) && level.getBlockEntity(pos) instanceof TorreCargaBlockEntity t)
            t.alRomper();
        IBE.onRemove(st, level, pos, nuevo);
    }

    @Override
    public InteractionResult onWrenched(BlockState st, UseOnContext ctx) {
        return InteractionResult.PASS;
    }

    // ------------------------------------------------------------------ usarla

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        return AllItems.WRENCH.isIn(s) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        BlockPos b = base(st, pos);
        if (p instanceof ServerPlayer sp && level.getBlockEntity(b) instanceof TorreCargaBlockEntity t)
            sp.openMenu(t, b);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState st, Level level, BlockPos pos, Block bloque, BlockPos otro, boolean movido) {
        super.neighborChanged(st, level, pos, bloque, otro, movido);
        if (!level.isClientSide && level.getBlockEntity(base(st, pos)) instanceof TorreCargaBlockEntity t)
            t.mirarSenal();
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType tipo) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, Mirror m) {
        return st.setValue(FRENTE, m.mirror(st.getValue(FRENTE)));
    }

    // ------------------------------------------------------------------ su block entity, solo abajo

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState st) {
        return st.getValue(PARTE) == 0 ? IBE.super.newBlockEntity(pos, st) : null;
    }

    @Override
    public Class<TorreCargaBlockEntity> getBlockEntityClass() {
        return TorreCargaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TorreCargaBlockEntity> getBlockEntityType() {
        return tipo.get();
    }
}
