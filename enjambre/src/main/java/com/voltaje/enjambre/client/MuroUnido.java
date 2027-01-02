package com.voltaje.enjambre.client;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.voltaje.enjambre.VoltajeEnjambre;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/** Los muros vivos pegados se dibujan como una sola pared: la viga va solo por fuera, y la luz corre de uno a otro. */
public final class MuroUnido extends ConnectedTextureBehaviour.Base {

    private static final CTSpriteShiftEntry PIEL = entre("muro_vivo", "muro_vivo_unido"), LUZ = entre("muro_vivo_luz", "muro_vivo_luz_unido"), MEMBRANA = entre("membrana_viva", "membrana_viva_unida"),
            MEMBRANA_LUZ = entre("membrana_viva_luz", "membrana_viva_luz_unida");

    private MuroUnido() {
    }

    public static ConnectedTextureBehaviour crear() {
        return new MuroUnido();
    }

    private static CTSpriteShiftEntry entre(String a, String b) {
        return CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL, VoltajeEnjambre.rl("block/" + a), VoltajeEnjambre.rl("block/" + b));
    }

    @Nullable
    @Override
    public CTSpriteShiftEntry getShift(BlockState st, Direction d, @Nullable TextureAtlasSprite s) {
        // sin textura, Create pregunta de qué tipo es la unión: todas son iguales
        if (s == null)
            return PIEL;
        for (CTSpriteShiftEntry e : new CTSpriteShiftEntry[] { PIEL, LUZ, MEMBRANA, MEMBRANA_LUZ })
            if (s == e.getOriginal())
                return e;
        return null;
    }

    @Override
    public boolean connectsTo(BlockState st, BlockState otro, BlockAndTintGetter l, BlockPos q, BlockPos x, Direction cara) {
        return otro.is(st.getBlock()) && !isBeingBlocked(st, l, q, x, cara);
    }
}
