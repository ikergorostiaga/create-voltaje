package com.voltaje.planeta.item;

import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** La sonda, en la mano: se deja en el suelo, en el camino del tornado. */
public class SondaItem extends TextoItem {

    public SondaItem(Properties p) {
        super(p, "Déjala en el camino de un tornado y apártate", "Si se la traga, te manda sus datos");
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (c.getClickedFace() != Direction.UP)
            return InteractionResult.PASS;
        Level l = c.getLevel();
        BlockPos p = c.getClickedPos().above();
        if (!l.getBlockState(p).getCollisionShape(l, p).isEmpty())
            return InteractionResult.FAIL;
        if (!l.isClientSide) {
            SondaEntity s = PlanetaRegistro.SONDA.get().create(l);
            s.moveTo(c.getClickLocation().x, p.getY(), c.getClickLocation().z, c.getRotation() + 180, 0);
            s.de(c.getPlayer());
            l.addFreshEntity(s);
            l.playSound(null, p, SoundEvents.COPPER_PLACE, SoundSource.PLAYERS, 1, 0.9f);
            c.getItemInHand().consume(1, c.getPlayer());
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
