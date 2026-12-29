package com.voltaje.cromo.item;

import java.util.List;

import com.voltaje.cromo.gente.Calle;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Un encargo: al firmarlo aparece cerca un ciberpsicópata, y lo que lleve encima es tu paga. */
public class ContratoItem extends Item {

    public ContratoItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!(level instanceof ServerLevel server) || !(p instanceof ServerPlayer sp))
            return InteractionResultHolder.success(s);
        String pega = server.getDifficulty() == Difficulty.PEACEFUL ? "En pacífico no hay encargos" : !server.canSeeSky(p.blockPosition()) ? "Fírmalo al aire libre: aquí no va a venir" : null;
        if (pega == null && !Calle.psicopata(server, sp))
            pega = "Aquí no hay sitio. Prueba en otro lado";
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        s.consume(1, p);
        p.getCooldowns().addCooldown(this, 200);
        return InteractionResultHolder.consume(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("SE BUSCA: ciberpsicópata. Vivo no hace falta.").withStyle(ChatFormatting.LIGHT_PURPLE));
        t.add(Component.literal("Clic derecho al aire libre: aparece cerca y viene a por ti").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Te quedas con el cromo que lleve").withStyle(ChatFormatting.DARK_GRAY));
    }
}
