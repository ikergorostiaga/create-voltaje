package com.voltaje.cromo.ciudad;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** El teléfono: el taxi volador, los encargos y cómo te llevas con cada banda. */
public class TelefonoItem extends Item {

    public TelefonoItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        if (level.isClientSide)
            com.voltaje.cromo.client.ciudad.PantallaTelefono.abrir(-1);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(mano), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Clic derecho al aire libre: llama al taxi que lleva a la Ciudad de Neón").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Allí también da encargos y paga las multas").withStyle(ChatFormatting.DARK_GRAY));
    }
}
