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

/** Un huevo de dinosaurio. Hay que incubarlo. */
public class HuevoItem extends Item {

    public HuevoItem(Properties p) {
        super(p.stacksTo(1));
    }

    public static ItemStack de(Especie e, int tono) {
        ItemStack s = new ItemStack(JurasicoItems.HUEVO.get());
        s.set(JurasicoRegistro.ESPECIE.get(), e);
        s.set(JurasicoRegistro.TONO.get(), Math.floorMod(tono, 3));
        return s;
    }

    @Nullable
    public static Especie especie(ItemStack s) {
        return s.getItem() instanceof HuevoItem ? s.get(JurasicoRegistro.ESPECIE.get()) : null;
    }

    public static int tono(ItemStack s) {
        return s.getOrDefault(JurasicoRegistro.TONO.get(), 0);
    }

    @Override
    public Component getName(ItemStack s) {
        Especie e = especie(s);
        return e == null ? super.getName(s) : Component.translatable("item.voltaje_jurasico.huevo_dino.de", e.nombre());
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Ponlo en la Incubadora").withStyle(ChatFormatting.GRAY));
    }
}
