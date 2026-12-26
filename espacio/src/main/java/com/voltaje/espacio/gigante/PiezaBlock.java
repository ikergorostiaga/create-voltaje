package com.voltaje.espacio.gigante;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.voltaje.espacio.EspacioBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Un hueco de una máquina gigante: invisible, y todo lo que le hacen se lo hace a la máquina. */
public class PiezaBlock extends Block implements EntityBlock, IWrenchable, IProxyHoveringInformation {

    public PiezaBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState st) {
        return EspacioBlockEntities.PIEZA.create(pos, st);
    }

    @Nullable
    private static BlockPos base(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PiezaBlockEntity e ? e.base() : null;
    }

    /** Las gafas enseñan lo de la máquina. */
    @Override
    public BlockPos getInformationSource(Level level, BlockPos pos, BlockState st) {
        BlockPos b = base(level, pos);
        return b == null ? pos : b;
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType tipo) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        BlockPos b = base(level, pos);
        return GiganteBlock.en(level, b) == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : level.getBlockState(b).useItemOn(s, level, p, mano, hit.withPosition(b));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        BlockPos b = base(level, pos);
        return GiganteBlock.en(level, b) == null ? InteractionResult.PASS : level.getBlockState(b).useWithoutItem(level, p, hit.withPosition(b));
    }

    @Override
    public InteractionResult onWrenched(BlockState st, UseOnContext ctx) {
        return InteractionResult.PASS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState st, Player p) {
        if (!level.isClientSide)
            GiganteBlock.romper(level, base(level, pos), p);
        return super.playerWillDestroy(level, pos, st, p);
    }

    /** También si la revienta una explosión. */
    @Override
    protected void onRemove(BlockState st, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        BlockPos b = st.is(nuevo.getBlock()) || level.isClientSide ? null : base(level, pos);
        super.onRemove(st, level, pos, nuevo, movido);
        GiganteBlock.romper(level, b, null);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState st, HitResult hit, LevelReader level, BlockPos pos, Player p) {
        BlockPos b = base(level, pos);
        return b != null && level.getBlockState(b).getBlock() instanceof GiganteBlock<?> g ? new ItemStack(g) : ItemStack.EMPTY;
    }
}
