package com.voltaje.espacio.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** Una nube de polvo de Marte: va adonde la lleva el viento, crece, gira y se deshace. */
public class PolvoParticle extends TextureSheetParticle {

    private final float vueltas, opaca;

    protected PolvoParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet dibujos) {
        super(level, x, y, z);
        xd = vx;
        yd = vy;
        zd = vz;
        // cuanto más rápida, menos dura: así todas recorren más o menos lo mismo
        lifetime = (int) (14 + random.nextInt(14) + 8 / Math.max(0.3, Math.sqrt(vx * vx + vz * vz) * 3));
        quadSize = 0.35f + random.nextFloat() * 0.75f;
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        vueltas = (random.nextFloat() - 0.5f) * 0.12f;
        opaca = 0.35f + random.nextFloat() * 0.4f;
        float t = 0.82f + random.nextFloat() * 0.3f;
        setColor(Math.min(1, 0.86f * t), 0.55f * t, 0.36f * t);
        hasPhysics = false;
        gravity = 0;
        alpha = 0;
        pickSprite(dibujos);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        oRoll = roll;
        roll += vueltas;
        move(xd, yd, zd);
        quadSize *= 1.012f;
        float f = age / (float) lifetime;
        alpha = opaca * Math.min(1, Math.min(f * 5, (1 - f) * 2.5f));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Fabrica(SpriteSet dibujos) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType tipo, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new PolvoParticle(level, x, y, z, vx, vy, vz, dibujos);
        }
    }
}
