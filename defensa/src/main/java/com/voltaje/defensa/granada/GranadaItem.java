package com.voltaje.defensa.granada;

import com.voltaje.defensa.ItemConTexto;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Se lanza con clic derecho. */
public class GranadaItem extends ItemConTexto {

    private final TipoGranada tipo;

    public GranadaItem(Properties p, TipoGranada tipo, String... lineas) {
        super(p.stacksTo(16), lineas);
        this.tipo = tipo;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6f, 0.6f);
        p.getCooldowns().addCooldown(this, 12);
        if (!level.isClientSide) {
            GranadaEntity g = new GranadaEntity(level, p, tipo);
            g.shootFromRotation(p, p.getXRot(), p.getYRot(), -12f, 0.95f, 0.5f);
            level.addFreshEntity(g);
        }
        p.awardStat(Stats.ITEM_USED.get(this));
        s.consume(1, p);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
