package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.bicho.Cepa;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un tubo con una muestra del virus: sabe de qué cepa es. */
public class MuestraItem extends Item {

    public MuestraItem(Properties p) {
        super(p);
    }

    public static ItemStack de(Cepa c, int n) {
        ItemStack s = InfeccionItems.MUESTRA.asStack(n);
        s.set(InfeccionRegistro.CEPA.get(), c);
        return s;
    }

    public static Cepa cepa(ItemStack s) {
        return s.getOrDefault(InfeccionRegistro.CEPA.get(), Cepa.INFECTADO);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal(cepa(s).nombre).withColor(cepa(s).color));
        t.add(Component.literal("Al Microscopio, para aislar el virus,").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("o a la Centrifugadora, para sacar anticuerpos").withStyle(ChatFormatting.GRAY));
    }
}
