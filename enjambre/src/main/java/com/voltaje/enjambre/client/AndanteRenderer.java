package com.voltaje.enjambre.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.client.Temblor;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.nido.AndanteEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** La base andante: cada pata pisa donde pisa de verdad, y encima van el nido y sus edificios. */
public class AndanteRenderer extends EntityRenderer<AndanteEntity> {

    public AndanteRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 0;
    }

    /** Lo que se oye, lo que salta y lo que tiembla cuando una pata se clava. */
    public static void cae(AndanteEntity b, Vec3 v, boolean fuerte) {
        Level l = b.level();
        Player p = Minecraft.getInstance().player;
        if (p == null)
            return;
        boolean encima = p.getVehicle() == b, ayuda = !(l instanceof net.minecraft.client.multiplayer.ClientLevel);
        if (!ayuda)
            l.playLocalSound(v.x, v.y, v.z, EnjambreRegistro.SON_MARTILLO.get(), SoundSource.NEUTRAL, fuerte ? 1 : 0.35f, (fuerte ? 0.6f : 0.75f) + l.random.nextFloat() * 0.15f, false);
        if (!ayuda)
            Temblor.sumar(v, (fuerte ? 2.6f : 0.7f) * (encima ? 0.35f : 1), fuerte ? 14 : 7, fuerte ? 30 : 16);
        BlockPos q = BlockPos.containing(v.x, v.y - 0.2, v.z);
        BlockState st = l.getBlockState(q);
        if (st.isAir())
            return;
        for (int i = 0; i < (fuerte ? 40 : 14); i++) {
            double a = l.random.nextDouble() * Math.PI * 2, r = 0.5 + l.random.nextDouble() * (fuerte ? 1.4 : 0.6);
            l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), v.x + Math.cos(a) * r, v.y + 0.15, v.z + Math.sin(a) * r, Math.cos(a) * 0.15, 0.2, Math.sin(a) * 0.15);
        }
    }

    @Override
    public void render(AndanteEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        Vec3 o = e.getPosition(pt);
        float alto = e.alto(pt), t = e.tickCount + pt, gira = -Mth.rotLerp(pt, e.yRotO, e.getYRot());
        int l = e.level() instanceof net.minecraft.client.multiplayer.ClientLevel c ? LevelRenderer.getLightColor(c, BlockPos.containing(o.x, o.y + alto + 1.5, o.z)) : LightTexture.FULL_BRIGHT;
        ms.pushPose();
        Obras.Obra w = EdificioRenderer.obra(t, 1, e.color());
        Anatomia.cielo(null);
        Matrix4f m = new Matrix4f().translation(0, alto, 0).rotateY(gira * Mth.DEG_TO_RAD).rotateX(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo)).rotateZ(Mth.lerp(pt, e.ladeoAntes, e.ladeo));
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        Anatomia.mira(ms.last());
        Vector3f h = new Vector3f();
        for (int i = 0; i < AndanteEntity.PATAS; i++) {
            float a = AndanteEntity.ANGULO[i];
            m.transformPosition(Mth.sin(a) * AndanteEntity.CADERA, -0.45f, Mth.cos(a) * AndanteEntity.CADERA, h);
            Vec3 f = e.pie[i] == null ? new Vec3(Mth.sin(a + gira * Mth.DEG_TO_RAD) * AndanteEntity.PISA, 0, Mth.cos(a + gira * Mth.DEG_TO_RAD) * AndanteEntity.PISA) : e.pieAntes[i].lerp(e.pie[i], pt).subtract(o);
            Marcha.pata(vc, ms.last(), l, w, h.x, h.y, h.z, (float) f.x, (float) f.y, (float) f.z, i);
        }
        EdificioRenderer.luces(ms, b, w);
        ms.translate(0, alto, 0);
        ms.mulPose(Axis.YP.rotationDegrees(gira));
        ms.mulPose(Axis.XP.rotation(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo)));
        ms.mulPose(Axis.ZP.rotation(Mth.lerp(pt, e.ladeoAntes, e.ladeo)));
        w = EdificioRenderer.obra(t, 1, e.color());
        // la cabeza mira hacia donde mira el que va en la proa
        if (e.getFirstPassenger() instanceof Player p)
            w.gira = Mth.clamp(-Mth.wrapDegrees(p.getViewYRot(pt) + gira) * Mth.DEG_TO_RAD, -0.6f, 0.6f);
        Marcha.cuerpo(b.getBuffer(Celulas.tipo()), ms, l, w);
        EdificioRenderer.luces(ms, b, w);
        ms.pushPose();
        ms.scale(0.5f, 0.5f, 0.5f);
        ms.translate(-0.5, 0.05, -0.5);
        NidoRenderer.dibuja(e.muestra(), pt, ms, b, l);
        ms.popPose();
        int[] que = e.edificios();
        int cuantos = Math.min(9, que.length);
        for (int i = 0; i < cuantos; i++) {
            float[] s = Marcha.sitio(i, cuantos);
            float k = cuantos > 6 ? 0.5f : 0.62f;
            Edificio x = Edificio.TODOS[Math.floorMod(que[i], Edificio.TODOS.length)];
            ms.pushPose();
            ms.translate(s[0], 0.03, s[1]);
            ms.mulPose(Axis.YP.rotation(s[2]));
            ms.scale(k, k, k);
            Obras.Obra z = EdificioRenderer.obra(t + i * 31, 1, e.color());
            EdificioObjeto.tinte(x, z);
            z.trabaja = 0.6f;
            z.semilla = i * 13;
            EdificioRenderer.cuerpo(x, b.getBuffer(Celulas.tipo()), ms, l, z);
            EdificioRenderer.luces(ms, b, z);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AndanteEntity e) {
        return Celulas.TEXTURA;
    }
}
