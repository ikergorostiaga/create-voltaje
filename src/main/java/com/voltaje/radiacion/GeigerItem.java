package com.voltaje.radiacion;

import java.util.List;

import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Contador Geiger: en la mano pita más rápido cuanto más radiación hay, y enseña la medida encima de la barra rápida.
 * No gasta energía.
 */
public class GeigerItem extends Item {

    /** La última medida (solo se usa en el juego del jugador, para los pitidos). */
    private static float ultima = 0;

    public GeigerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide || !(entity instanceof Player p))
            return;
        if (!selected && p.getOffhandItem() != stack)
            return;
        if (p.tickCount % 5 == 0)
            ultima = Radiacion.ambiente(p);
        float porSegundo = 0.3f + ultima * 14f;
        if (level.random.nextFloat() < porSegundo / 20f)
            level.playLocalSound(p.getX(), p.getY(), p.getZ(), VoltajeSonidos.GEIGER.get(), SoundSource.PLAYERS,
                    0.5f, 0.85f + level.random.nextFloat() * 0.3f, false);
        if (p.tickCount % 10 == 0)
            p.displayClientMessage(texto(ultima, Radiacion.piezasTraje(p)), true);
    }

    public static Component texto(float r, int piezas) {
        var c = Component.literal("Radiación: " + Radiacion.numero(r) + " · " + Radiacion.nivel(r)).withStyle(Radiacion.color(r));
        if (piezas >= 4 && r >= Radiacion.BAJA)
            c.append(Component.literal("  (el traje te protege)").withStyle(ChatFormatting.AQUA));
        return c;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            float r = Radiacion.ambiente(player);
            player.displayClientMessage(texto(r, Radiacion.piezasTraje(player)), false);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Llévalo en la mano: pita más rápido cuanta más radiación hay").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Clic derecho: escribe la medida en el chat").withStyle(ChatFormatting.DARK_GRAY));
    }
}
