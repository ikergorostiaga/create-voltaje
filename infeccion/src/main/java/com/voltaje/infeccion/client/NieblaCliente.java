package com.voltaje.infeccion.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.red.Red;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** El aire dentro de un foco: niebla rojiza, esporas que flotan, y la cúpula de luz que lo limpia todo cuando muere el corazón. */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID, value = Dist.CLIENT)
public final class NieblaCliente {

    private static final DustParticleOptions ESPORA = new DustParticleOptions(new Vector3f(0.70f, 0.88f, 0.28f), 0.7f), ROJA = new DustParticleOptions(new Vector3f(0.75f, 0.2f, 0.24f), 0.9f);
    private static Red.Cerca foco = null;
    /** Lo metido que estás en la niebla, y por dónde va la onda. */
    private static float dentro = 0, dentroAntes = 0, onda = -1, ondaAntes = -1, sana = 0;

    private NieblaCliente() {
    }

    public static void saber(Red.Cerca m) {
        // la onda la cuenta el propio juego entre aviso y aviso: solo se corrige si se ha ido mucho
        if (m.onda() >= 0 && (onda < 0 || Math.abs(m.onda() - onda) > 5))
            onda = ondaAntes = m.onda();
        foco = m.radio() <= 0 ? null : m;
    }

    /** El centro del foco más cercano, o null. */
    static Red.Cerca foco() {
        return foco;
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        if (l == null || mc.player == null) {
            foco = null;
            dentro = dentroAntes = 0;
            onda = ondaAntes = -1;
            return;
        }
        if (mc.isPaused())
            return;
        dentroAntes = dentro;
        ondaAntes = onda;
        float quiere = 0;
        if (foco != null) {
            Vec3 o = mc.gameRenderer.getMainCamera().getPosition();
            double d = Math.sqrt(foco.centro().distToCenterSqr(o.x, o.y, o.z)), r = foco.radio();
            quiere = (float) Mth.clamp((r + 6 - d) / 12, 0, 1) * (foco.onda() >= 0 ? d < onda ? 0 : 0.6f : 0.45f + 0.14f * foco.etapa());
            if (foco.onda() >= 0) {
                onda += 0.32f;
                if (d < onda && d > onda - 3)
                    sana = 1;
            } else
                onda = -1;
        } else
            onda = -1;
        dentro += (Math.min(1, quiere) - dentro) * 0.05f;
        sana *= 0.94f;
        if (dentro > 0.05f)
            aire(l, mc.gameRenderer.getMainCamera().getPosition(), l.random, mc.options.particles().get().getId() != 0);
    }

    private static void aire(ClientLevel l, Vec3 o, RandomSource r, boolean pocas) {
        int n = Math.round((pocas ? 2 : 7) * dentro) + (r.nextInt(3) == 0 ? 1 : 0);
        for (int i = 0; i < n; i++) {
            double x = o.x + r.nextGaussian() * 8, y = o.y + r.nextGaussian() * 4, z = o.z + r.nextGaussian() * 8;
            BlockPos p = BlockPos.containing(x, y, z);
            if (!l.getBlockState(p).isAir())
                continue;
            int k = r.nextInt(8);
            if (k < 4)
                l.addParticle(ESPORA, x, y, z, 0, 0, 0);
            else if (k < 6)
                l.addParticle(ROJA, x, y, z, 0, 0, 0);
            else
                l.addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, 0, 0, 0);
        }
    }

    private static float dentro(double pt) {
        return (float) Mth.lerp(pt, dentroAntes, dentro);
    }

    @SubscribeEvent
    public static void niebla(ViewportEvent.RenderFog event) {
        float f = dentro(event.getPartialTick());
        if (f < 0.01f || event.getType() != FogType.NONE)
            return;
        boolean cielo = event.getMode() == FogRenderer.FogMode.FOG_SKY;
        float lejos = Mth.lerp(f, Math.min(event.getFarPlaneDistance(), 160), 46);
        event.setNearPlaneDistance(Mth.lerp(f, event.getNearPlaneDistance(), cielo ? 0 : 2));
        event.setFarPlaneDistance(Mth.lerp(Math.min(1, f * 1.5f), event.getFarPlaneDistance(), lejos));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor event) {
        float f = Math.min(1, dentro(event.getPartialTick()) * 1.3f);
        if (f < 0.01f || event.getCamera().getFluidInCamera() != FogType.NONE)
            return;
        // de noche sigue siendo de noche
        float v = Mth.clamp((event.getRed() + event.getGreen() + event.getBlue()) / 3 * 1.25f, 0.10f, 0.75f);
        event.setRed(Mth.lerp(f, event.getRed(), v * 0.74f + sana * 0.2f));
        event.setGreen(Mth.lerp(f, event.getGreen(), v * 0.36f + sana * 0.6f));
        event.setBlue(Mth.lerp(f, event.getBlue(), v * 0.32f + sana * 0.7f));
    }

    /** La cúpula de la cura: crece desde donde estaba el corazón. */
    @SubscribeEvent
    public static void cupula(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || foco == null || onda < 0 || onda > foco.radio() + 24)
            return;
        Minecraft mc = Minecraft.getInstance();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), r = Mth.lerp(pt, ondaAntes, onda), t = mc.level.getGameTime() % 24000 + pt;
        if (r < 0.2f)
            return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(foco.centro().getX() + 0.5 - cam.x, foco.centro().getY() + 0.5 - cam.y, foco.centro().getZ() + 0.5 - cam.z);
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        VertexConsumer v = b.getBuffer(Luz.ZONA);
        Matrix4f m = ms.last().pose();
        float k = 0.75f * Mth.clamp((foco.radio() + 24 - r) / 14, 0, 1);
        int lados = 40, pisos = 14;
        for (int i = 0; i < pisos; i++)
            for (int j = 0; j < lados; j++) {
                vertice(v, m, r, i, j, pisos, lados, k, t);
                vertice(v, m, r, i + 1, j, pisos, lados, k, t);
                vertice(v, m, r, i + 1, j + 1, pisos, lados, k, t);
                vertice(v, m, r, i, j + 1, pisos, lados, k, t);
            }
        b.endBatch(Luz.ZONA);
        VertexConsumer l = b.getBuffer(Luz.BRILLO);
        Luz.cruz(l, m, 2 + r * 0.25f, 0.4f, 0.95f, 1, k * Mth.clamp(1 - r / 30, 0, 1));
        b.endBatch(Luz.BRILLO);
        ms.popPose();
    }

    private static void vertice(VertexConsumer v, Matrix4f m, float r, int i, int j, int pisos, int lados, float k, float t) {
        float alto = -Mth.HALF_PI * 0.55f + i * Mth.HALF_PI * 1.55f / pisos, a = j * Mth.TWO_PI / lados, c = Mth.cos(alto) * r;
        float luz = k * (0.7f + 0.3f * Mth.sin(t * 0.3f + i * 0.9f));
        v.addVertex(m, Mth.cos(a) * c, Mth.sin(alto) * r, Mth.sin(a) * c).setUv(a * r / 4, alto * r / 4 - t * 0.02f).setColor(0.35f * luz, 0.95f * luz, luz, 1f);
    }
}
