package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.ser.NubeEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** La nube: un enjambre que vuela con cola y que, cuando llega, cubre a su presa. */
public class NubeRenderer extends EntityRenderer<NubeEntity> {

    public NubeRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    @Override
    public boolean shouldRender(NubeEntity e, Frustum f, double x, double y, double z) {
        return e.shouldRender(x, y, z);
    }

    @Override
    public void render(NubeEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float t = e.tickCount + pt + e.getId() * 7;
        int color = e.color();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        LivingEntity v = e.fase() == NubeEntity.COMER ? e.presa() : null;
        if (v != null) {
            // encima de la presa, en su sitio exacto
            Vec3 d = v.getPosition(pt).subtract(e.getPosition(pt));
            ms.pushPose();
            ms.translate(d.x, d.y, d.z);
            EfectosCliente.remolino(vc, ms.last(), v.getBbWidth() * 0.62f + 0.12f, v.getBbHeight(), Mth.clamp((int) (170 * (v.getBbWidth() + v.getBbHeight() * 0.5f)), 120, 420), 1, t, color, luz);
            ms.translate(0, v.getBbHeight() * 0.55, 0);
            luz(ms, b, color, 0.6f * v.getBbWidth() + 0.35f + 0.1f * Mth.sin(t * 0.6f), 0.5f);
            ms.popPose();
            return;
        }
        if (e.fase() == NubeEntity.COMER && e.dueno() == null) {
            // en las escenas de ayuda: alrededor de alguien del tamaño de un zombi
            EfectosCliente.remolino(vc, ms.last(), 0.5f, 1.95f, 260, 1, t, color, luz);
            return;
        }
        Vec3 va = new Vec3(e.getX() - e.xo, e.getY() - e.yo, e.getZ() - e.zo);
        int n = 150 + Math.min(60, Math.round(e.carga() * 2));
        float gordo = 0.34f + Math.min(0.3f, e.carga() * 0.006f);
        PoseStack.Pose p = ms.last();
        for (int i = 0; i < n; i++) {
            // las de atrás siguen el camino que traía
            float q = Celulas.azar(i, 1), cola = q * q * 3.2f, a = Celulas.azar(i, 2) * Mth.TWO_PI + t * (0.25f + 0.3f * Celulas.azar(i, 3)), r = gordo * (1 - 0.55f * q) * (0.35f + 0.65f * Celulas.azar(i, 4)), c = (Celulas.azar(i, 5) - 0.5f) * 2;
            float x = (float) (-va.x * cola) + Mth.cos(a) * r * Mth.sqrt(1 - c * c), y = (float) (-va.y * cola) + c * r + 0.06f * Mth.sin(t * 0.3f + i) + 0.4f, z = (float) (-va.z * cola) + Mth.sin(a) * r * Mth.sqrt(1 - c * c);
            boolean luce = i % 8 == 0, suyo = e.fase() == NubeEntity.VOLVER && i % 3 == 1;
            float s = (0.025f + 0.022f * Celulas.azar(i, 6)) * (suyo ? 1.35f : 1) * Celulas.fina(p, x, y, z);
            Celulas.caja(vc, p, x, y, z, s, s, s, a * 2, t * 0.2f + i, (luce ? Celulas.LUZ : suyo ? Celulas.CLARO : Celulas.METAL) + i % (luce ? 4 : 8), luce ? Celulas.mezcla(color, 1) : suyo ? Celulas.mezcla(0xB04438, 0.7f + 0.3f * q) : Celulas.mezcla(0xFFFFFF, 0.7f + 0.3f * q),
                    luce ? LightTexture.FULL_BRIGHT : luz, OverlayTexture.NO_OVERLAY);
        }
        ms.pushPose();
        ms.translate(0, 0.4, 0);
        luz(ms, b, color, 0.6f + 0.06f * Mth.sin(t * 0.7f), 0.5f);
        ms.popPose();
    }

    private static void luz(PoseStack ms, MultiBufferSource b, int color, float talla, float a) {
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), talla, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a);
    }

    @Override
    public ResourceLocation getTextureLocation(NubeEntity e) {
        return Celulas.TEXTURA;
    }
}
