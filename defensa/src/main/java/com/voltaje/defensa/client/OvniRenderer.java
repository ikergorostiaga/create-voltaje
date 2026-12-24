package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.ovni.OvniEntity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/** El caza y el abductor: el casco se inclina hacia donde va, el aro gira aparte y dentro de la cúpula va el piloto. */
public class OvniRenderer extends EntityRenderer<OvniEntity> {

    public OvniRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.4f;
    }

    @Override
    public void render(OvniEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        boolean caza = e.getTipo() == OvniEntity.CAZA;
        // al caer no se pone roja como los bichos: se queda chamuscada
        boolean cae = e.isDeadOrDying();
        int golpe = cae ? OverlayTexture.NO_OVERLAY : LivingEntityRenderer.getOverlayCoords(e, 0);
        float claro = cae ? 0.65f : 1;
        float t = e.tickCount + pt, giro = Mth.lerp(pt, e.giroAntes, e.giro);
        // averiado, las luces parpadean
        float vivo = e.isDeadOrDying() ? (int) (t / 2) % 3 == 0 ? 0.8f : 0.1f : 1;
        luz = conAlgo(luz);
        ms.pushPose();
        ms.translate(0, 0.35 + 0.08 * Mth.sin(t * 0.12f + e.getId()), 0);
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.inclinaXAntes, e.inclinaX)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.inclinaZAntes, e.inclinaZ)));
        if (e.isDeadOrDying()) {
            float f = Math.min(1, (e.deathTime + pt) / 12);
            ms.mulPose(Axis.XP.rotationDegrees(24 * f * Mth.sin(t * 0.31f)));
            ms.mulPose(Axis.ZP.rotationDegrees(24 * f * Mth.cos(t * 0.31f)));
        }
        ms.translate(0, -0.35, 0);
        if (!caza)
            // el rayo sale recto hacia abajo aunque la nave se incline
            tractor(e, t, Mth.lerp(pt, e.luzRayoAntes, e.luzRayo), ms, buffer);

        Torno casco = caza ? Naves.CAZA : Naves.ABDUCTOR, aro = caza ? Naves.CAZA_ARO : Naves.ABDUCTOR_ARO;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-giro * 0.12f));
        casco.dibujar(ms, buffer, luz, golpe, claro);
        casco.brillar(ms, buffer, vivo * (0.8f + 0.2f * Mth.sin(t * 0.3f)));
        ms.popPose();

        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(giro));
        aro.dibujar(ms, buffer, luz, golpe, claro);
        aro.brillar(ms, buffer, vivo);
        // las bombillas del borde, que se persiguen
        int n = caza ? 8 : 12;
        float r = caza ? 1.6f : 2.16f, y = caza ? 0.46f : 0.59f;
        for (int i = 0; i < n; i++) {
            ms.pushPose();
            float a = Mth.TWO_PI * i / n;
            ms.translate(Mth.cos(a) * r, y, Mth.sin(a) * r);
            float f = vivo * (0.55f + 0.45f * Mth.sin(t * 0.5f - i * Mth.TWO_PI * 2 / n));
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.2f + 0.1f * f, 0.25f, 1f, 0.35f, f);
            ms.popPose();
        }
        ms.popPose();

        // el piloto mira a donde mira la nave
        ms.pushPose();
        ms.translate(0, caza ? 0.94 : 1.46, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot)));
        float cabeza = caza ? 0.58f : 0.66f; // que quepa en la cúpula
        ms.scale(cabeza, cabeza, cabeza);
        VehiculoRenderer.ir(ms, 0, 1.2, 0);
        PiezasRenderer.pieza(DefensaPartials.MARCIANO_CABEZA, ms, buffer, luz, golpe);
        ms.popPose();

        // el motor de abajo y el fogonazo del cañón
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        var m = ms.last().pose();
        RayoOrbitalRenderer.suelo(vc, m, caza ? 0.02f : -0.08f, caza ? 1.0f : 1.7f, 0, 0.2f, 1f, 0.35f, 0.75f * vivo);
        RayoOrbitalRenderer.suelo(vc, m, caza ? 0.0f : -0.1f, caza ? 0.45f : 0.8f, 0, 0.8f, 1f, 0.8f, 0.8f * vivo);
        float tiro = e.edadTiro(pt);
        if (tiro >= 0 && tiro < 4) {
            ms.pushPose();
            ms.translate(0, 0.05, 0);
            Luz.cruz(vc, ms.last().pose(), 1.3f * (1 - tiro / 4), 0.35f, 1f, 0.4f, 1 - tiro / 4);
            ms.popPose();
        }
        (caza ? Naves.CAZA_CUPULA : Naves.ABDUCTOR_CUPULA).cristal(ms, buffer, luz);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void tractor(OvniEntity e, float t, float fuerza, PoseStack ms, MultiBufferSource buffer) {
        if (fuerza <= 0.01f)
            return;
        float r = (float) OvniEntity.RADIO_RAYO;
        ms.pushPose();
        ms.translate(0, 0.05, 0);
        Torno.tractor(ms, buffer, 0.8f, r, hastaElSuelo(e, 14), t, fuerza, 0.25f, 1f, 0.4f);
        ms.popPose();
    }

    /** Bloques que hay por debajo hasta el suelo. */
    static float hastaElSuelo(net.minecraft.world.entity.Entity e, float maximo) {
        // en Ponder el suelo está siempre a un bloque
        double suelo = e.level() instanceof ClientLevel l ? l.getHeight(Heightmap.Types.MOTION_BLOCKING, e.getBlockX(), e.getBlockZ()) : 1;
        return (float) Mth.clamp(e.getY() - suelo, 1, maximo);
    }

    /** Que de noche no sean una mancha negra: un mínimo de luz, como si las alumbraran sus bombillas. */
    static int conAlgo(int luz) {
        return LightTexture.pack(Math.max(10, LightTexture.block(luz)), LightTexture.sky(luz));
    }

    @Override
    public ResourceLocation getTextureLocation(OvniEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
