package com.voltaje.enjambre.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Una pieza que salta: rebota en el suelo y se deshace. */
public class NaniteParticle extends TextureSheetParticle {

    private final float gira;

    NaniteParticle(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, SpriteSet s) {
        super(l, x, y, z, vx, vy, vz);
        xd = vx;
        yd = vy + 0.12;
        zd = vz;
        gravity = 0.75f;
        friction = 0.96f;
        lifetime = 18 + random.nextInt(22);
        quadSize = 0.035f + random.nextFloat() * 0.045f;
        gira = (random.nextFloat() - 0.5f) * 0.6f;
        pickSprite(s);
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        if (!onGround)
            roll += gira;
        if (age > lifetime - 8)
            quadSize *= 0.82f;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public record Fabrica(SpriteSet s) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double vx, double vy, double vz) {
            return new NaniteParticle(l, x, y, z, vx, vy, vz, s);
        }
    }
}
