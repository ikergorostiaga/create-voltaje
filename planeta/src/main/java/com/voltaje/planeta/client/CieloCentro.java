package com.voltaje.planeta.client;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** El Centro de la Tierra no tiene cielo: solo una niebla lejana del color de cada caverna. */
public class CieloCentro extends DimensionSpecialEffects {

    public CieloCentro() {
        super(Float.NaN, true, SkyType.NONE, false, true);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        return color;
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float hora, float pt) {
        return null;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }
}
