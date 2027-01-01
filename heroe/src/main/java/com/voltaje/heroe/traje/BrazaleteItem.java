package com.voltaje.heroe.traje;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Llama al traje desde donde estés: sale de la Plataforma o de la Vitrina más cercana y llega volando por piezas. */
public class BrazaleteItem extends Item {

    public BrazaleteItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (p instanceof ServerPlayer sp && !p.getCooldowns().isOnCooldown(this)) {
            Ordenes.llamar(sp);
            p.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Llama al traje que tengas guardado en este mundo").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Llévalo encima y pulsa la tecla de llamar al traje (Y)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
