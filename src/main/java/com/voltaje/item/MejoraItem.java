package com.voltaje.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Mejora para las máquinas: clic derecho con ella en la máquina para ponerla. Al romper la máquina, se recupera. */
public class MejoraItem extends Item {

    public enum Tipo {
        VELOCIDAD("velocidad", "Trabaja una vez más por tick (el doble de rápido con una, el triple con dos...)"),
        AREA("área", "Amplía el área de trabajo"),
        EFICIENCIA("eficiencia", "Gasta menos energía");

        public final String nombre;
        public final String descripcion;

        Tipo(String nombre, String descripcion) {
            this.nombre = nombre;
            this.descripcion = descripcion;
        }

        public Item item() {
            return switch (this) {
                case VELOCIDAD -> com.voltaje.VoltajeItems.MEJORA_VELOCIDAD.get();
                case AREA -> com.voltaje.VoltajeItems.MEJORA_AREA.get();
                case EFICIENCIA -> com.voltaje.VoltajeItems.MEJORA_EFICIENCIA.get();
            };
        }
    }

    public final Tipo tipo;

    public MejoraItem(Properties properties, Tipo tipo) {
        super(properties);
        this.tipo = tipo;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(tipo.descripcion).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Clic derecho en una máquina para ponerla").withStyle(ChatFormatting.DARK_GRAY));
    }
}
