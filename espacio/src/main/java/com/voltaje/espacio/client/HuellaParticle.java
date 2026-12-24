package com.voltaje.espacio.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** Una pisada o una rodada en el polvo de la Luna: se queda marcada en el suelo un rato y se borra poco a poco. */
public class HuellaParticle extends TextureSheetParticle {

    private final float rumbo;

    /** La velocidad no hace falta, así que lleva el rumbo (vx) y el pie, 1 o -1 (vz). */
    protected HuellaParticle(ClientLevel level, double x, double y, double z, double rumbo, double pie, float mitad, int dura, SpriteSet dibujos) {
        super(level, x, y, z);
        this.rumbo = (float) rumbo;
        lifetime = dura;
        quadSize = mitad * (pie < 0 ? -1 : 1);
        hasPhysics = false;
        gravity = 0;
        pickSprite(dibujos);
        alpha = 0.62f;
    }

    @Override
    public void tick() {
        if (age++ >= lifetime || age % 20 == 0 && level.getBlockState(BlockPos.containing(x, y - 0.1, z)).isAir())
            remove();
        alpha = 0.62f * Mth.clamp((lifetime - age) / 300f, 0, 1);
    }

    /** Tumbada en el suelo, mirando hacia donde iba. */
    @Override
    public void render(VertexConsumer vc, Camera camara, float pt) {
        renderRotatedQuad(vc, camara, new Quaternionf().rotateY(-rumbo).rotateX(-Mth.HALF_PI), pt);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** Hace las partículas: la mitad de su tamaño, en bloques, y los ticks que duran. */
    public record Fabrica(float mitad, int dura, SpriteSet dibujos) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType tipo, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new HuellaParticle(level, x, y, z, vx, vz, mitad, dura, dibujos);
        }
    }
}
