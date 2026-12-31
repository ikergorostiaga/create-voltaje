package com.voltaje.infeccion.item;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Carne infectada: se puede comer, pero mala idea. */
public class BolaItem extends TextoItem {

    public BolaItem(Properties p, String... texto) {
        super(p, texto);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity e) {
        if (!l.isClientSide)
            com.voltaje.infeccion.mal.Contagio.sumar(e, 25);
        return super.finishUsingItem(s, l, e);
    }
}
