package com.voltaje.planeta.item;

import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** El tornado embotellado: donde se rompe la botella sale uno pequeño. */
public class BotellaItem extends TextoItem {

    public BotellaItem(Properties p) {
        super(p, "Lánzalo: sale un tornado pequeño que persigue a los monstruos", "A ti y a tus animales no os hace nada, y no rompe bloques");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand m) {
        ItemStack s = p.getItemInHand(m);
        l.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.6f, 0.8f);
        p.getCooldowns().addCooldown(this, 30);
        if (!l.isClientSide) {
            BotellaEntity b = new BotellaEntity(PlanetaRegistro.BOTELLA.get(), p, l);
            b.shootFromRotation(p, p.getXRot(), p.getYRot(), -10, 1.1f, 0.5f);
            l.addFreshEntity(b);
        }
        s.consume(1, p);
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
}
