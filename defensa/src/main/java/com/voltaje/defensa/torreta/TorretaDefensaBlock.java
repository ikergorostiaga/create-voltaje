package com.voltaje.defensa.torreta;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.gui.DefensaMenu;
import com.voltaje.defensa.gui.TipoDefensa;
import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/** El bloque de las torretas: clic derecho abre su pantalla; con munición, mejoras o un cubo de combustible, se los pone. */
public class TorretaDefensaBlock<T extends TorretaBase> extends MaquinaGranjaBlock<T> {

    private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 10, 15);

    private final TipoDefensa gui;

    public TorretaDefensaBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, TipoDefensa gui) {
        super(properties, clase, tipo, null);
        this.gui = gui;
    }

    public TipoDefensa getGui() {
        return gui;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (!level.isClientSide && quien instanceof Player p && level.getBlockEntity(pos) instanceof TorretaBase t)
            t.setDueno(p);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TorretaBase t))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (stack.is(DefensaItems.MEJORA_DANO.get())) {
            if (!level.isClientSide && t.instalarDano(player) && !player.isCreative())
                stack.shrink(1);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (t.getItemsGui().getSlots() > 0 && t.getItemsGui().isItemValid(0, stack) && !player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                ItemStack resto = t.meterMunicion(stack.copy());
                if (!player.isCreative())
                    player.setItemInHand(hand, resto);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()
                && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            DefensaMenu.abrir(player, level.getBlockEntity(pos), gui);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lleva al block entity el aviso de disparo (para dibujar el fogonazo). */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }
}
