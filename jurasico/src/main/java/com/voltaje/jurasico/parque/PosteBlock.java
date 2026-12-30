package com.voltaje.jurasico.parque;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.jurasico.JurasicoBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Poste de contención: cinco bloques de alto. Entre dos que se vean de frente, a nueve bloques como mucho, se tienden los cables solos. */
public class PosteBlock extends Block implements IBE<PosteBlockEntity>, IWrenchable {

    public static final int ALTO = 5;
    public static final IntegerProperty PARTE = IntegerProperty.create("parte", 0, ALTO - 1);
    public static final BooleanProperty VIVA = BooleanProperty.create("viva");
    private static final VoxelShape FORMA = Block.box(4, 0, 4, 12, 16, 12);

    public PosteBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PARTE, 0).setValue(VIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(PARTE, VIVA);
    }

    public static int luz(BlockState st) {
        return st.getValue(PARTE) == ALTO - 1 ? 9 : 0;
    }

    static BlockPos base(BlockState st, BlockPos p) {
        return p.below(st.getValue(PARTE));
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        for (int i = 0; i < ALTO; i++) {
            BlockPos q = c.getClickedPos().above(i);
            if (c.getLevel().isOutsideBuildHeight(q) || !c.getLevel().getBlockState(q).canBeReplaced(c)) {
                if (c.getPlayer() != null && !c.getLevel().isClientSide)
                    c.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.literal("El poste necesita " + ALTO + " bloques libres de alto"), true);
                return null;
            }
        }
        return defaultBlockState();
    }

    @Override
    protected void onPlace(BlockState st, Level l, BlockPos p, BlockState antes, boolean movido) {
        super.onPlace(st, l, p, antes, movido);
        if (!l.isClientSide && !antes.is(this) && st.getValue(PARTE) == 0)
            for (int i = 1; i < ALTO; i++)
                l.setBlock(p.above(i), defaultBlockState().setValue(PARTE, i), Block.UPDATE_ALL);
    }

    /** Se rompe entero, y con él los cables que salen de él. */
    @Override
    protected void onRemove(BlockState st, Level l, BlockPos p, BlockState nuevo, boolean movido) {
        if (!st.is(nuevo.getBlock())) {
            BlockPos b = base(st, p);
            if (!l.isClientSide) {
                if (st.getValue(PARTE) == 0 && l.getBlockEntity(p) instanceof PosteBlockEntity e)
                    e.quitarTodo();
                if (st.getValue(PARTE) != 0 && l.getBlockState(b).is(this))
                    l.destroyBlock(b, true);
                for (int i = 1; i < ALTO; i++)
                    if (l.getBlockState(b.above(i)).is(this) && !b.above(i).equals(p) && !l.getBlockState(b).is(this))
                        l.removeBlock(b.above(i), false);
            }
        }
        super.onRemove(st, l, p, nuevo, movido);
    }

    /** En creativo no suelta nada. */
    @Override
    public BlockState playerWillDestroy(Level l, BlockPos p, BlockState st, Player j) {
        BlockPos b = base(st, p);
        if (!l.isClientSide && j.isCreative() && st.getValue(PARTE) != 0 && l.getBlockState(b).is(this))
            l.destroyBlock(b, false);
        return super.playerWillDestroy(l, p, st, j);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos p, Player j, InteractionHand mano, BlockHitResult hit) {
        if (l.getBlockEntity(base(st, p)) instanceof PosteBlockEntity e && PosteBlockEntity.arregla(s) && e.algoRoto()) {
            if (!l.isClientSide)
                e.arreglar(s, j);
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult hit) {
        if (!l.isClientSide && l.getBlockEntity(base(st, p)) instanceof PosteBlockEntity e)
            j.displayClientMessage(e.estado(), true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    public InteractionResult onWrenched(BlockState st, UseOnContext c) {
        return InteractionResult.PASS;
    }

    @Override
    public Class<PosteBlockEntity> getBlockEntityClass() {
        return PosteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PosteBlockEntity> getBlockEntityType() {
        return JurasicoBlockEntities.POSTE.get();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos p, BlockState st) {
        return st.getValue(PARTE) == 0 ? IBE.super.newBlockEntity(p, st) : null;
    }
}
