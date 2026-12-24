package com.voltaje.espacio.oxigeno;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.propulsores.Propulsores;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Las cuatro piezas del traje espacial. El aire va en la mochila, que es la pieza del pecho. */
public class TrajeEspacialItem extends ArmorItem {

    public TrajeEspacialItem(ArmorItem.Type tipo, Properties p) {
        super(EspacioRegistro.TRAJE, tipo, p.durability(tipo.getDurability(24)));
    }

    private boolean mochila() {
        return getType() == ArmorItem.Type.CHESTPLATE;
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return mochila() || super.isBarVisible(s);
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return mochila() ? Math.round(13f * Oxigeno.aire(s) / Oxigeno.TRAJE) : super.getBarWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return mochila() ? Oxigeno.aire(s) > 120 ? 0x59D8FF : 0xFF5A4A : super.getBarColor(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        if (mochila())
            t.add(Component.literal("Aire: " + Oxigeno.reloj(Oxigeno.aire(s)) + " / " + Oxigeno.reloj(Oxigeno.TRAJE)).withStyle(ChatFormatting.AQUA));
        if (Propulsores.tiene(s))
            t.add(Component.literal("Propulsores: " + ObjetoConEnergia.energia(s) + " / " + Propulsores.CAPACIDAD + " FE").withStyle(ChatFormatting.GOLD));
        t.add(Component.literal("Con las cuatro piezas respiras en la Luna y debajo del agua").withStyle(ChatFormatting.GRAY));
        if (mochila())
            t.add(Component.literal("Se llena con el aire de un Generador de oxígeno o con una Bombona").withStyle(ChatFormatting.DARK_GRAY));
    }
}
