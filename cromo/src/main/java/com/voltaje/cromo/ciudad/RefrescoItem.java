package com.voltaje.cromo.ciudad;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** Una lata: se bebe, no se come. */
public class RefrescoItem extends Item {

    public RefrescoItem(Properties p) {
        super(p);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return getDrinkingSound();
    }
}
