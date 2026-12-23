package com.voltaje.defensa.capsula;

import com.voltaje.defensa.ItemConTexto;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Se lanza, y donde se para se despliega un búnker con la puerta mirando hacia el que la lanzó. */
public class CapsulaItem extends ItemConTexto {

    public CapsulaItem(Properties p, String... lineas) {
        super(p.stacksTo(1), lineas);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.8f, 0.45f);
        if (!level.isClientSide) {
            CapsulaEntity c = new CapsulaEntity(level, p);
            c.shootFromRotation(p, p.getXRot(), p.getYRot(), -8f, 0.8f, 0.2f);
            level.addFreshEntity(c);
        }
        p.awardStat(Stats.ITEM_USED.get(this));
        p.getCooldowns().addCooldown(this, 20);
        s.consume(1, p);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
