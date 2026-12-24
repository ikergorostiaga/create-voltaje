package com.voltaje.espacio.oxigeno;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Diez minutos de aire de repuesto: clic derecho para pasarlos al traje. Vacía, se vuelve a llenar donde llegue el aire de un generador. */
public class BombonaItem extends Item {

    public BombonaItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano), traje = p.getItemBySlot(EquipmentSlot.CHEST);
        String pega = !(traje.getItem() instanceof TrajeEspacialItem) ? "Ponte antes el traje espacial" : Oxigeno.aire(s) == 0 ? "La bombona está vacía: llénala donde haya aire de un generador"
                : Oxigeno.aire(traje) >= Oxigeno.TRAJE ? "El traje ya está lleno" : null;
        if (pega != null) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        if (!level.isClientSide) {
            int n = Math.min(Oxigeno.aire(s), Oxigeno.TRAJE - Oxigeno.aire(traje));
            Oxigeno.poner(traje, Oxigeno.aire(traje) + n);
            if (!p.isCreative())
                Oxigeno.poner(s, Oxigeno.aire(s) - n);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_AIRE.get(), SoundSource.PLAYERS, 0.9f, 1.2f);
            p.displayClientMessage(Component.literal("Aire del traje: " + Oxigeno.reloj(Oxigeno.aire(traje))).withStyle(ChatFormatting.AQUA), true);
            p.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return Math.round(13f * Oxigeno.aire(s) / Oxigeno.BOMBONA);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return 0x59D8FF;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Aire: " + Oxigeno.reloj(Oxigeno.aire(s)) + " / " + Oxigeno.reloj(Oxigeno.BOMBONA)).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Clic derecho para llenar el traje espacial").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Se llena sola donde llegue el aire de un Generador de oxígeno").withStyle(ChatFormatting.DARK_GRAY));
    }
}
