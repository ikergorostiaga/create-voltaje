package com.voltaje.jurasico.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.dino.Especie;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un trozo del ADN de un dinosaurio: de quién es y cuánto se ha salvado. */
public class AdnDinoItem extends Item {

    public AdnDinoItem(Properties p) {
        super(p.stacksTo(16));
    }

    public static ItemStack de(Especie e, int genoma) {
        ItemStack s = new ItemStack(JurasicoItems.ADN.get());
        s.set(JurasicoRegistro.ESPECIE.get(), e);
        s.set(JurasicoRegistro.GENOMA.get(), Math.max(1, Math.min(100, genoma)));
        return s;
    }

    @Nullable
    public static Especie especie(ItemStack s) {
        return s.get(JurasicoRegistro.ESPECIE.get());
    }

    public static int genoma(ItemStack s) {
        return s.getOrDefault(JurasicoRegistro.GENOMA.get(), 10);
    }

    /** El color de cada especie, para la muestra y para el huevo. */
    public static int color(ItemStack s, int capa) {
        Especie e = especie(s);
        return capa == 1 ? 0xFF000000 | (e == null ? 0x8A94A0 : e.color) : -1;
    }

    @Override
    public Component getName(ItemStack s) {
        Especie e = especie(s);
        return e == null ? super.getName(s) : Component.translatable("item.voltaje_jurasico.adn_dino.de", e.nombre());
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Genoma: " + genoma(s) + " %").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Junta varias muestras del mismo en el Secuenciador").withStyle(ChatFormatting.GRAY));
    }
}
