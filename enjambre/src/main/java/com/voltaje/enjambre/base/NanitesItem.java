package com.voltaje.enjambre.base;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/** Un puñado de nanites: con él se alarga el manto hacia donde haga falta. */
public class NanitesItem extends Item {

    public NanitesItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        BlockState st = c.getLevel().getBlockState(c.getClickedPos());
        boolean encima = st.is(EnjambreBlocks.MANTO.get());
        if (!encima && c.getClickedFace() != Direction.UP)
            return InteractionResult.PASS;
        BlockPos q = encima ? c.getClickedPos() : c.getClickedPos().above();
        if (!Colonia.manto(c.getLevel(), q))
            return InteractionResult.PASS;
        if (!(c.getLevel() instanceof ServerLevel l))
            return InteractionResult.SUCCESS;
        Player p = c.getPlayer();
        NidoBlockEntity n = NidoBlockEntity.de(l, q);
        if (n == null) {
            if (p != null)
                Cuerpo.decir(p, "Este manto no llega a ningún nido, o el nido ya no da para más lejos");
            return InteractionResult.FAIL;
        }
        int puestas = 0;
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++)
                if (Math.abs(x) + Math.abs(z) < 4)
                    for (int y = 1; y >= -1; y--)
                        if (n.colonia.cabe(q.offset(x, y, z)) && Colonia.pon(l, q.offset(x, y, z))) {
                            puestas++;
                            break;
                        }
        if (puestas == 0)
            return InteractionResult.FAIL;
        n.colonia.pronto();
        l.playSound(null, q, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 0.5f, 1.5f);
        if (p != null) {
            Red.efecto(l, Red.SALPICA, p, q.getCenter(), 0.5f, n.color);
            if (!p.hasInfiniteMaterials())
                c.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
