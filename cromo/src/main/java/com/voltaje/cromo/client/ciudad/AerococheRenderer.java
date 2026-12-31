package com.voltaje.cromo.client.ciudad;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.cromo.ciudad.AerococheEntity;
import com.voltaje.cromo.client.CromoPartials;
import com.voltaje.cromo.client.LuzCromo;
import com.voltaje.cromo.moto.MotoEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.DyeColor;

/** El aerocoche: la carrocería del color que lleve, los neones, los cristales, las toberas, los faros y, si toca, el letrero del taxi o las luces de la policía. */
public class AerococheRenderer extends EntityRenderer<AerococheEntity> {

    /** Los modelos no pueden pasar de tres bloques: aquí crecen hasta su tamaño. */
    public static final float ESCALA = 1.4f;
    /** Dónde van las toberas, en bloques desde el centro. */
    private static final float[][] TOBERAS = { { -0.86f, 1.28f }, { 0.86f, 1.28f }, { -0.86f, -1.28f }, { 0.86f, -1.28f } };

    /** Los faros y los pilotos de cada modelo: { x, y } de unos y de otros. */
    private static final float[][] FAROS = { { 0.75f, 0.5f }, { 0.74f, 0.62f }, { 0.76f, 0.7f } }, PILOTOS = { { 0.72f, 0.75f }, { 0.72f, 0.7f }, { 0.91f, 0.79f } };
    /** Dónde se sienta el conductor de cada modelo, en píxeles del modelo desde el sitio de la berlina. */
    private static final float[][] VOLANTE = { { -1.6f, -3.1f }, { 0, 0 }, { 0, 3.3f } };

    public AerococheRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 1.3f;
    }

    /** El color de la pintura: el del tinte, pero más de coche. */
    public static int pintura(DyeColor c) {
        return switch (c) {
            case BLACK -> 0x22242C;
            case WHITE -> 0xECEFF4;
            case GRAY -> 0x4C535E;
            case LIGHT_GRAY -> 0xA6AEB8;
            default -> c.getTextureDiffuseColor() & 0xFFFFFF;
        };
    }

    @Override
    public void render(AerococheEntity c, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        float t = c.tickCount + pt;
        int modo = c.modo();
        boolean vivo = c.encendido();
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-c.getViewYRot(pt)));
        // parado en el aire, se mece un poco
        if (vivo)
            ms.translate(0, 0.04 * Mth.sin(t * 0.09f + c.getId()), 0);
        if (c.sacude > 0)
            ms.translate(0.05 * Mth.sin(t * 2.7f), 0, 0.05 * Mth.sin(t * 3.1f));
        ms.translate(0, 0.6, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(c.ladeo(pt)));
        ms.mulPose(Axis.XP.rotationDegrees(c.morro(pt)));
        ms.translate(0, -0.6, 0);
        ms.pushPose();
        ms.scale(ESCALA, ESCALA, ESCALA);
        int n = c.modelo();
        int p = modo == AerococheEntity.TAXI ? 0xFFC21A : pintura(c.color()), neon = modo == AerococheEntity.TAXI ? 0xFFE060 : modo == AerococheEntity.POLICIA ? 0x3C8CFF : MotoEntity.neon(c.color());
        float r = (neon >> 16 & 255) / 255f, g = (neon >> 8 & 255) / 255f, b = (neon & 255) / 255f, k = vivo ? 1 : 0.22f;
        modelo(CromoPartials.COCHE[n], ms, buffers, Sheets.cutoutBlockSheet(), luz, 1, 1, 1);
        modelo(CromoPartials.COCHE_PINTADO[n], ms, buffers, Sheets.cutoutBlockSheet(), luz, (p >> 16 & 255) / 255f, (p >> 8 & 255) / 255f, (p & 255) / 255f);
        modelo(CromoPartials.COCHE_NEON[n], ms, buffers, Sheets.cutoutBlockSheet(), vivo ? LightTexture.FULL_BRIGHT : luz, r * k, g * k, b * k);
        if (modo == AerococheEntity.TRAFICO || modo == AerococheEntity.TAXI || modo == AerococheEntity.POLICIA) {
            ms.pushPose();
            ms.translate(0, VOLANTE[n][0] / 16, VOLANTE[n][1] / 16);
            modelo(CromoPartials.COCHE_CONDUCTOR, ms, buffers, Sheets.cutoutBlockSheet(), luz, 1, 1, 1);
            ms.popPose();
        }
        if (modo == AerococheEntity.TAXI)
            modelo(CromoPartials.COCHE_TAXI, ms, buffers, Sheets.cutoutBlockSheet(), LightTexture.FULL_BRIGHT, 1, 1, 1);
        if (modo == AerococheEntity.POLICIA)
            modelo(CromoPartials.COCHE_POLICIA, ms, buffers, Sheets.cutoutBlockSheet(), LightTexture.FULL_BRIGHT, 1, 1, 1);
        modelo(CromoPartials.COCHE_CRISTAL[n], ms, buffers, Sheets.translucentCullBlockSheet(), luz, 1, 1, 1);
        ms.popPose();
        if (vivo)
            luces(c, ms, buffers.getBuffer(LuzCromo.BRILLO), t, r, g, b, modo);
        ms.popPose();
        super.render(c, yaw, pt, ms, buffers, luz);
    }

    private static void luces(AerococheEntity c, PoseStack ms, VertexConsumer vc, float t, float r, float g, float b, int modo) {
        float v = Mth.clamp(c.rapidez(), 0, 1.4f);
        // las toberas de debajo, y su resplandor en el aire
        for (int i = 0; i < 4; i++) {
            ms.pushPose();
            ms.translate(TOBERAS[i][0], 0.16, TOBERAS[i][1]);
            float f = 0.36f + 0.05f * Mth.sin(t * 1.9f + i) + v * 0.12f;
            LuzCromo.cruz(vc, ms.last().pose(), f, 0.35f + r * 0.4f, 0.45f + g * 0.4f, 0.6f + b * 0.4f, 0.75f);
            ms.popPose();
        }
        Matrix4f m = ms.last().pose();
        plano(vc, m, 1.5f, 2.5f, 0.02f, r * 0.30f, g * 0.30f, b * 0.30f);
        // los pilotos de atrás y los faros
        for (int i = -1; i <= 1; i += 2) {
            ms.pushPose();
            ms.translate(PILOTOS[c.modelo()][0] * i, PILOTOS[c.modelo()][1], -2.1);
            LuzCromo.cruz(vc, ms.last().pose(), 0.32f, 1, 0.12f, 0.16f, 0.8f);
            ms.popPose();
            ms.pushPose();
            ms.translate(FAROS[c.modelo()][0] * i, FAROS[c.modelo()][1], 2.1);
            LuzCromo.cruz(vc, ms.last().pose(), 0.42f, 0.85f, 0.93f, 1, 0.75f);
            faro(vc, ms.last().pose());
            ms.popPose();
        }
        // detrás, la estela del motor
        if (v > 0.15f) {
            ms.pushPose();
            ms.translate(0, 0.5, -2.35 - v * 0.5);
            ms.scale(1.6f, 0.6f, 1 + v * 2);
            LuzCromo.cruz(vc, ms.last().pose(), 0.42f, r, g, b, 0.35f + v * 0.3f);
            ms.popPose();
        }
        if (modo == AerococheEntity.POLICIA) {
            boolean izq = (int) (t / 4) % 2 == 0;
            for (int i = -1; i <= 1; i += 2) {
                boolean luce = izq == (i < 0);
                ms.pushPose();
                ms.translate(0.36 * i, 1.97, 0.04);
                LuzCromo.cruz(vc, ms.last().pose(), luce ? 1.1f : 0.25f, i < 0 ? 1 : 0.15f, 0.2f, i < 0 ? 0.2f : 1, luce ? 0.95f : 0.4f);
                ms.popPose();
            }
        }
    }

    private static void plano(VertexConsumer vc, Matrix4f m, float x, float z, float y, float r, float g, float b) {
        for (int k = 0; k < 4; k++) {
            float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
            vc.addVertex(m, u * x, y, v * z).setUv((u + 1) / 2, (v + 1) / 2).setColor(r, g, b, 1f);
        }
    }

    private static void faro(VertexConsumer vc, Matrix4f m) {
        for (int i = 1; i <= 7; i++) {
            float z = i * 0.8f, t = 0.2f + i * 0.17f, a = 0.11f * (1 - i / 8f);
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, u * t * 1.3f, v * t - i * 0.06f, z).setUv((u + 1) / 2, (v + 1) / 2).setColor(a * 0.9f, a * 0.97f, a, 1);
            }
        }
    }

    private static void modelo(PartialModel p, PoseStack ms, MultiBufferSource buffers, RenderType como, int luz, float r, float g, float b) {
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffers.getBuffer(como), null, p.get(), r, g, b, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    @Override
    protected int getBlockLightLevel(AerococheEntity c, BlockPos pos) {
        return c.encendido() ? Math.max(9, super.getBlockLightLevel(c, pos)) : super.getBlockLightLevel(c, pos);
    }

    @Override
    public ResourceLocation getTextureLocation(AerococheEntity c) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
