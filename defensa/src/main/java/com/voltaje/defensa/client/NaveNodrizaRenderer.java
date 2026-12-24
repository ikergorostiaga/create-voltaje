package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.ovni.NaveNodrizaEntity;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * La nave nodriza: el casco, el borde con sus luces y torretas, los cuatro generadores del escudo colgando de la panza y la
 * compuerta por la que asoma el cañón.
 */
public class NaveNodrizaRenderer extends EntityRenderer<NaveNodrizaEntity> {

    private static final int HOJAS = 8;

    public NaveNodrizaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 9;
    }

    @Override
    public void render(NaveNodrizaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        boolean muere = e.isDeadOrDying();
        int golpe = muere ? OverlayTexture.NO_OVERLAY : LivingEntityRenderer.getOverlayCoords(e, 0), estado = e.getEstado();
        float t = e.tickCount + pt, tiempo = e.tiempo(pt), esc = e.getEscala();
        float abre = Mth.lerp(pt, e.abreAntes, e.abre), tuerce = Mth.lerp(pt, e.tuerceAntes, e.tuerce), escudo = Mth.lerp(pt, e.escudoAntes, e.escudo);
        // aturdida o cayendo, se le va la luz
        float vivo = muere ? (int) (t / 2) % 4 == 0 ? 0.7f : 0.08f : estado == NaveNodrizaEntity.ATURDIDA ? 0.35f + 0.25f * Mth.sin(t * 0.9f) * Mth.sin(t * 0.37f) : 1;
        luz = OvniRenderer.conAlgo(luz);
        ms.pushPose();
        ms.scale(esc, esc, esc);
        ms.mulPose(Axis.XP.rotationDegrees(tuerce * (13 + 3 * Mth.sin(t * 0.06f))));
        ms.mulPose(Axis.ZP.rotationDegrees(tuerce * 9 * Mth.cos(t * 0.05f)));
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)));

        Naves.NODRIZA.dibujar(ms, buffer, luz, golpe, muere ? 0.65f : 1);
        Naves.NODRIZA.brillar(ms, buffer, vivo * (0.85f + 0.15f * Mth.sin(t * 0.12f)));
        Naves.NODRIZA.petalos(ms, buffer, luz, golpe, 2.4f, -0.8f, HOJAS, abre);
        if (abre > 0.02f) {
            Naves.NODRIZA_DENTRO.dibujar(ms, buffer, luz, golpe);
            Naves.NODRIZA_DENTRO.brillar(ms, buffer, Math.max(vivo, 0.5f));
            ms.pushPose();
            // la punta acaba 1,6 bloques por debajo
            ms.translate(0, Mth.lerp(abre, 0.4f, -1.6f), 0);
            ms.mulPose(Axis.YP.rotationDegrees(t * 3));
            Naves.NODRIZA_CANON.dibujar(ms, buffer, luz, golpe);
            Naves.NODRIZA_CANON.brillar(ms, buffer, Math.max(vivo, 0.6f));
            ms.popPose();
        }
        borde(t, estado, tiempo, vivo, ms, buffer, luz, golpe);
        for (int i = 0; i < 4; i++)
            generador(e, i, t, vivo, ms, buffer, luz, golpe);
        if (abre > 0.02f) {
            // lo que brilla dentro: el punto débil
            ms.pushPose();
            ms.translate(0, -1.6 * abre, 0);
            float late = 1 + 0.14f * Mth.sin(t * 0.5f), carga = estado == NaveNodrizaEntity.RAYO ? Math.min(1, tiempo / NaveNodrizaEntity.CARGA) : 0;
            VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
            Luz.cruz(vc, ms.last().pose(), (1.7f + 3.2f * carga) * late * abre, 0.2f, 1f, 0.35f, 0.8f * abre);
            Luz.cruz(vc, ms.last().pose(), (0.7f + 1.6f * carga) * late * abre, 0.85f, 1f, 0.85f, 0.9f * abre);
            ms.popPose();
            if (estado == NaveNodrizaEntity.TROPA && !muere) {
                ms.pushPose();
                ms.translate(0, -1.2, 0);
                float f = Mth.clamp(Math.min((tiempo - 20) / 12, (118 - tiempo) / 10), 0, 1);
                Torno.tractor(ms, buffer, 1.4f, 2.6f, esc < 1 ? 7 : OvniRenderer.hastaElSuelo(e, 44) - 1.2f, t, f, 0.25f, 1f, 0.4f);
                ms.popPose();
            }
        }
        escudo(e, t, pt, escudo, ms, buffer);
        ms.popPose();

        if (estado == NaveNodrizaEntity.RAYO && !muere)
            rayo(e, tiempo, t, pt, ms, buffer);
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Las luces que corren por el borde y las ocho torretas. */
    private static void borde(float t, int estado, float tiempo, float vivo, PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
        for (int i = 0; i < 8; i++) {
            float a = Mth.PI / 8 + i * Mth.PI / 4;
            ms.pushPose();
            ms.translate(Mth.cos(a) * NaveNodrizaEntity.CANON_R, 1.4, Mth.sin(a) * NaveNodrizaEntity.CANON_R);
            ms.scale(1.5f, 1.5f, 1.5f);
            Naves.NODRIZA_TORRETA.dibujar(ms, buffer, luz, golpe);
            boolean dispara = estado == NaveNodrizaEntity.CANONES && tiempo > 4;
            Naves.NODRIZA_TORRETA.brillar(ms, buffer, dispara ? 1 : 0.5f * vivo);
            if (dispara) {
                ms.translate(0, 0.45, 0);
                float f = 0.5f + 0.5f * Mth.sin(t * 1.4f + i * 2.4f);
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.5f + 0.6f * f, 0.3f, 1f, 0.4f, 0.5f + 0.5f * f);
            }
            ms.popPose();
        }
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        for (int i = 0; i < 32; i++) {
            float a = Mth.TWO_PI * (i + 0.5f) / 32, f = 0.25f + 0.75f * Math.max(0, Mth.sin(t * 0.18f - i * Mth.TWO_PI * 4 / 32));
            ms.pushPose();
            ms.translate(Mth.cos(a) * 11.02, 0.7, Mth.sin(a) * 11.02);
            Luz.cruz(vc, ms.last().pose(), 0.35f + 0.35f * f, 0.25f, 1f, 0.4f, f * vivo);
            ms.popPose();
        }
    }

    private static void generador(NaveNodrizaEntity e, int i, float t, float vivo, PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
        double a = Math.PI / 4 + i * Math.PI / 2;
        boolean entero = e.tieneGenerador(i);
        ms.pushPose();
        ms.translate(Math.cos(a) * NaveNodrizaEntity.GENERADOR_R, -1.45, Math.sin(a) * NaveNodrizaEntity.GENERADOR_R);
        if (!entero) {
            // reventado: negro, torcido y con alguna chispa
            ms.translate(0, 0.25, 0);
            ms.mulPose(Axis.of(new Vector3f((float) -Math.sin(a), 0, (float) Math.cos(a))).rotationDegrees(17));
            Naves.GENERADOR.dibujar(ms, buffer, luz, golpe, 0.32f);
            ms.popPose();
            return;
        }
        Naves.GENERADOR.dibujar(ms, buffer, luz, golpe);
        Naves.GENERADOR.brillar(ms, buffer, 1);
        ms.translate(0, 0.93, 0);
        float late = 1 + 0.12f * Mth.sin(t * 0.35f + i * 1.7f);
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        Luz.cruz(vc, ms.last().pose(), 1.9f * late, 0.2f, 0.55f, 1f, 0.8f);
        Luz.cruz(vc, ms.last().pose(), 0.9f * late, 0.75f, 0.92f, 1f, 0.8f);
        // un aro que da vueltas a su alrededor y un chispazo hacia el casco
        ms.mulPose(Axis.YP.rotationDegrees(t * 6));
        ms.mulPose(Axis.XP.rotationDegrees(22));
        Dibujo.anillo(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), Vec3.ZERO, new Vec3(0, 1, 0), 1.35, 0.035f, 0.4f, 0.8f, 1f, 0.8f);
        ms.popPose();
        RandomSource azar = RandomSource.create((long) (t / 2) * 31 + i * 977L);
        if (azar.nextInt(3) != 0)
            return;
        Vec3 p = new Vec3(Math.cos(a) * 7.2, -0.5, Math.sin(a) * 7.2), fin = new Vec3(Math.cos(a) * 3, -0.75, Math.sin(a) * 3);
        for (int k = 1; k <= 6; k++) {
            Vec3 q = new Vec3(Math.cos(a) * 7.2, -0.5, Math.sin(a) * 7.2).lerp(fin, k / 6.0);
            if (k < 6)
                q = q.add((azar.nextFloat() - 0.5) * 0.7, -0.15 - azar.nextFloat() * 0.5, (azar.nextFloat() - 0.5) * 0.7);
            Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), p, q, 0.035f, 0.55f, 0.85f, 1f, 0.8f * vivo);
            p = q;
        }
    }

    /** Casi no se ve hasta que le das: entonces se enciende la burbuja entera. */
    private static void escudo(NaveNodrizaEntity e, float t, float pt, float escudo, PoseStack ms, MultiBufferSource buffer) {
        if (escudo <= 0.01f)
            return;
        float da = e.edadParada(pt), golpe = da >= 0 && da < 14 ? 1 - da / 14 : 0;
        // al quedarse sin escudo se apaga parpadeando
        float a = escudo * (0.13f + 0.03f * Mth.sin(t * 0.1f) + 0.7f * golpe) * (escudo < 1 && (int) t % 3 == 0 ? 0.3f : 1);
        ms.pushPose();
        ms.translate(0, 1.9, 0);
        Torno.burbuja(buffer.getBuffer(Luz.PLASMA), ms.last().pose(), 12.6f, 6.4f, t, 0.3f, 0.7f, 1f, a);
        ms.popPose();
    }

    /** Mientras carga, una línea que avisa de dónde va a dar; luego, la columna de plasma. */
    private void rayo(NaveNodrizaEntity e, float tiempo, float t, float pt, PoseStack ms, MultiBufferSource buffer) {
        Vec3 aqui = new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ()));
        Vec3 a = e.boca().subtract(e.position()), b = e.getDiana().subtract(aqui);
        float esc = e.getEscala();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Matrix4f m = ms.last().pose();
        if (tiempo < NaveNodrizaEntity.CARGA) {
            float f = tiempo / NaveNodrizaEntity.CARGA;
            Dibujo.rayo(vc, m, a, b, (0.03f + 0.05f * f) * esc, 0.3f, 1f, 0.4f, 0.3f + 0.6f * f * (0.5f + 0.5f * Mth.sin(t * (1 + 2 * f))));
            ms.pushPose();
            ms.translate(b.x, b.y, b.z);
            RayoOrbitalRenderer.suelo(buffer.getBuffer(Luz.DIANA), ms.last().pose(), 0.1f, (5.5f - 2.5f * f) * esc, t * 0.05f + f * f * 4, 0.3f, 1f, 0.4f, 0.95f);
            ms.popPose();
            return;
        }
        float sale = Math.min(1, (tiempo - NaveNodrizaEntity.CARGA) / 4), acaba = Mth.clamp((NaveNodrizaEntity.FIN_RAYO - tiempo) / 6, 0, 1);
        float g = (1 + 0.1f * Mth.sin(t * 2.1f)) * sale * acaba * esc;
        Vec3 d = b.subtract(a);
        float largo = (float) d.length();
        Dibujo.rayo(vc, m, a, b, 1.25f * g, 0.1f, 1f, 0.25f, 0.16f);
        Dibujo.rayo(vc, m, a, b, 0.8f * g, 0.25f, 1f, 0.35f, 0.32f);
        Dibujo.rayo(vc, m, a, b, 0.42f * g, 0.85f, 1f, 0.8f, 0.95f);
        ms.pushPose();
        ms.translate(a.x, a.y, a.z);
        ms.mulPose(new Quaternionf().rotationTo(new Vector3f(0, -1, 0), d.normalize().toVector3f()));
        Matrix4f n = ms.last().pose();
        Torno.tubo(buffer.getBuffer(Luz.PLASMA), n, 1.5f * g, 0, 1, 1.9f * g, -largo, 1, t * 0.05f, t * 0.22f, 0.3f, 1f, 0.45f);
        Torno.tubo(buffer.getBuffer(Luz.PLASMA), n, 2.3f * g, 0, 0.5f, 2.9f * g, -largo, 0.6f, -t * 0.03f, t * 0.14f, 0.2f, 0.9f, 0.4f);
        VertexConsumer onda = buffer.getBuffer(Luz.ONDA);
        for (int i = 0; i < 5; i++) {
            float f = (t / 11 + i / 5f) % 1;
            RayoOrbitalRenderer.suelo(onda, n, -largo * f, (2.6f + f) * g, 0, 0.4f, 1f, 0.5f, 0.8f * (1 - f * 0.5f));
        }
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), n, 5 * g, 0.25f, 1f, 0.35f, 0.9f);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), n, 2.2f * g, 0.9f, 1f, 0.9f, 1f);
        ms.popPose();
        ms.pushPose();
        ms.translate(b.x, b.y + 0.15, b.z);
        n = ms.last().pose();
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), n, 6 * g, 0.25f, 1f, 0.35f, 0.9f);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), n, 2.6f * g, 0.95f, 1f, 0.85f, 1f);
        RayoOrbitalRenderer.suelo(buffer.getBuffer(Luz.BRILLO), n, 0.05f, 9 * g, 0, 0.2f, 1f, 0.35f, 0.8f);
        for (int i = 0; i < 3; i++) {
            float f = (t / 16 + i / 3f) % 1;
            RayoOrbitalRenderer.suelo(buffer.getBuffer(Luz.ONDA), n, 0.1f, (1.5f + f * 7) * g, 0, 0.4f, 1f, 0.5f, 0.9f * (1 - f));
        }
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(NaveNodrizaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
