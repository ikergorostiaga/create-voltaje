package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.obra.DronConstructorEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/** El dron constructor: cuerpo amarillo, cuatro hélices, el bloque que lleva colgando y el rayo con el que lo pone. */
public class DronConstructorRenderer extends EntityRenderer<DronConstructorEntity> {

    /** El modelo mide un bloque; el dron, la mitad. */
    static final float ESCALA = 0.5f;
    private static final float[][] ROTORES = { { 3f, 3f }, { 13f, 3f }, { 3f, 13f }, { 13f, 13f } };

    public DronConstructorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.2f;
    }

    /** También lo usa la base para los que están durmiendo en su techo. Con t negativo, las hélices no giran. */
    static void dron(PoseStack ms, MultiBufferSource buffer, float t, int light) {
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        ms.pushPose();
        ms.scale(ESCALA, ESCALA, ESCALA);
        ms.translate(-0.5, 0, -0.5);
        mr.renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, VoltajePartials.DRON_CONSTRUCTOR.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
        for (int i = 0; i < ROTORES.length; i++) {
            ms.pushPose();
            ms.translate(ROTORES[i][0] / 16f, 0, ROTORES[i][1] / 16f);
            ms.mulPose(Axis.YP.rotationDegrees(t < 0 ? 20 + i * 37 : (i % 2 == 0 ? 1 : -1) * t * 47f));
            ms.translate(-0.5, 0, -0.5);
            mr.renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, VoltajePartials.DRON_HELICE.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public void render(DronConstructorEntity d, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        float t = d.tickCount + pt;
        Vec3 v = d.getDeltaMovement();
        ms.pushPose();
        ms.translate(0, Mth.sin(t * 0.2f) * 0.03, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        // se inclina hacia donde va
        ms.mulPose(Axis.XP.rotationDegrees((float) Math.min(22, v.horizontalDistance() * 40)));
        dron(ms, buffer, t, light);
        if (!d.carga().isEmpty()) {
            ms.translate(0, -0.2, 0);
            ms.scale(0.75f, 0.75f, 0.75f);
            Minecraft.getInstance().getItemRenderer().renderStatic(d.carga(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ms, buffer, d.level(), d.getId());
        }
        ms.popPose();
        BlockPos p = d.rayo().orElse(null);
        if (p != null) {
            // con xOld y no con getPosition: en Ponder solo se guarda esa
            Vec3 yo = new Vec3(Mth.lerp(pt, d.xOld, d.getX()), Mth.lerp(pt, d.yOld, d.getY()), Mth.lerp(pt, d.zOld, d.getZ()));
            rayo(ms, buffer, new Vec3(p.getX() + 0.5 - yo.x, p.getY() + 0.5 - yo.y, p.getZ() + 0.5 - yo.z), d.quita() ? 0xFF9A3C : 0x66E0FF, 0.75f + 0.25f * Mth.sin(t * 2.3f));
        }
        super.render(d, yaw, pt, ms, buffer, light);
    }

    /** Un cono de luz desde el dron hasta las cuatro esquinas del bloque. */
    private static void rayo(PoseStack ms, MultiBufferSource buffer, Vec3 a, int color, float fuerza) {
        VertexConsumer v = buffer.getBuffer(RenderType.lightning());
        Matrix4f m = ms.last().pose();
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        float k = 0.5f;
        float[][] e = { { -k, -k }, { k, -k }, { k, k }, { -k, k } };
        for (int i = 0; i < 4; i++) {
            float[] p = e[i], q = e[(i + 1) % 4];
            float x0 = (float) a.x + p[0], z0 = (float) a.z + p[1], x1 = (float) a.x + q[0], z1 = (float) a.z + q[1], y = (float) a.y + 0.5f;
            for (int lado = 0; lado < 2; lado++) {
                if (lado == 1) {
                    float h = x0, j = z0;
                    x0 = x1;
                    z0 = z1;
                    x1 = h;
                    z1 = j;
                }
                v.addVertex(m, 0, 0.05f, 0).setColor(r, g, b, (int) (170 * fuerza));
                v.addVertex(m, 0, 0.05f, 0).setColor(r, g, b, (int) (170 * fuerza));
                v.addVertex(m, x1, y, z1).setColor(r, g, b, (int) (40 * fuerza));
                v.addVertex(m, x0, y, z0).setColor(r, g, b, (int) (40 * fuerza));
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(DronConstructorEntity d) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

}
