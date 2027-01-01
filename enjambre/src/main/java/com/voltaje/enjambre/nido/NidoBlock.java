package com.voltaje.enjambre.nido;

import java.util.List;

import com.voltaje.enjambre.EnjambreBlockEntities;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** El corazón del nido. Lo que crece alrededor lo dibuja el juego: el bloque es solo el de en medio. */
public class NidoBlock extends BloqueConBE<NidoBlockEntity> {

    public NidoBlock(Properties p) {
        super(p, NidoBlockEntity.class, () -> EnjambreBlockEntities.NIDO.get(), Block.box(1, 0, 1, 15, 14, 15));
    }

    @Override
    public void setPlacedBy(Level l, BlockPos q, BlockState st, LivingEntity quien, ItemStack s) {
        super.setPlacedBy(l, q, st, quien, s);
        if (quien instanceof ServerPlayer p && l.getBlockEntity(q) instanceof NidoBlockEntity n)
            n.plantar(p);
    }

    /** Se lleva puesto lo que ha crecido. */
    @Override
    protected List<ItemStack> getDrops(BlockState st, LootParams.Builder b) {
        ItemStack s = new ItemStack(this);
        if (b.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof NidoBlockEntity n && n.getLevel() != null)
            n.saveToItem(s, n.getLevel().registryAccess());
        return List.of(s);
    }

    @Override
    public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> t, TooltipFlag f) {
        super.appendHoverText(s, c, t, f);
        CustomData d = s.get(DataComponents.BLOCK_ENTITY_DATA);
        if (d != null && !d.isEmpty())
            t.add(Component.translatable("tooltip.voltaje_enjambre.nido", Math.max(1, d.copyTag().getInt("Nivel"))).withStyle(ChatFormatting.AQUA));
    }
}
