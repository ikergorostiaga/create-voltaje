package com.voltaje.enjambre.base;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Un edificio del nido. El bloque es solo el centro: lo demás lo dibuja el juego, creciendo. */
public class EdificioBlock<T extends EdificioBlockEntity> extends BloqueConBE<T> {

    private final Supplier<Edificio> que;

    public EdificioBlock(Properties p, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, Supplier<Edificio> que, int alto) {
        super(p, clase, tipo, Block.box(1, 0, 1, 15, alto, 15));
        this.que = que;
    }

    public Edificio que() {
        return que.get();
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader l, BlockPos q) {
        return l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP);
    }

    @Override
    public void setPlacedBy(Level l, BlockPos q, BlockState st, @Nullable LivingEntity quien, ItemStack s) {
        super.setPlacedBy(l, q, st, quien, s);
        if (quien instanceof ServerPlayer p && l.getBlockEntity(q) instanceof EdificioBlockEntity e)
            e.plantar(p);
    }

    @Override
    public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> t, TooltipFlag f) {
        super.appendHoverText(s, c, t, f);
        t.add(que().cuenta().copy().withStyle(ChatFormatting.GRAY));
        t.add(Component.translatable("edificio.voltaje_enjambre.sobre_manto").withStyle(ChatFormatting.DARK_AQUA));
    }
}
