package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.VoltajeBlocks;
import com.voltaje.fundicion.Metales;
import com.voltaje.fundicion.MesaColadaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Dibuja el metal líquido en el molde (se va oscureciendo al enfriarse) y el lingote ya hecho. */
public class MesaColadaRenderer implements BlockEntityRenderer<MesaColadaBlockEntity> {

    public MesaColadaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MesaColadaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        ItemStack lingote = be.getLingote();
        if (!lingote.isEmpty()) {
            ms.pushPose();
            ms.translate(0.5, 8.6 / 16, 0.5);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.scale(0.55f, 0.55f, 0.55f);
            Minecraft.getInstance().getItemRenderer().renderStatic(lingote, ItemDisplayContext.FIXED, light, overlay, ms, buffer,
                    be.getLevel(), 0);
            ms.popPose();
        }
        // la boquilla de la fundición que tenga pegada, y el chorro de metal mientras echa
        Direction lado = boquilla(be);
        if (lado != null) {
            float giro = (lado.toYRot() + 180f) % 360f;
            ms.pushPose();
            ms.translate(0.5, 0.5, 0.5);
            ms.mulPose(Axis.YP.rotationDegrees(-giro));
            ms.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(),
                    buffer.getBuffer(RenderType.cutout()), be.getBlockState(), VoltajePartials.BOQUILLA.get(), 1f, 1f, 1f, light, overlay);
            FluidStack fc = be.getFluido();
            if (be.echando(pt) && !fc.isEmpty())
                chorro(be, fc, ms, buffer);
            ms.popPose();
        }
        FluidStack f = be.getFluido();
        if (f.isEmpty())
            return;
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(f.getFluid());
        TextureAtlasSprite spr = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(f));
        int color = ext.getTintColor(f);
        float lleno = Math.min(1f, f.getAmount() / (float) Metales.LINGOTE);
        float frio = Math.min(1f, be.progreso());
        float osc = 1f - 0.55f * frio;
        float r = ((color >> 16) & 255) / 255f * osc, g = ((color >> 8) & 255) / 255f * osc, b = (color & 255) / 255f * osc;
        float y = (8.1f + 1.5f * lleno) / 16f;
        float x0 = 4.2f / 16, x1 = 11.8f / 16, z0 = 3.2f / 16, z1 = 12.8f / 16;
        int luz = frio < 0.7f ? LightTexture.FULL_BRIGHT : light;
        VertexConsumer vc = buffer.getBuffer(RenderType.translucent());
        PoseStack.Pose pose = ms.last();
        float u0 = spr.getU(x0), u1 = spr.getU(x1), v0 = spr.getV(z0), v1 = spr.getV(z1);
        vertice(vc, pose, x0, y, z0, u0, v0, r, g, b, luz);
        vertice(vc, pose, x0, y, z1, u0, v1, r, g, b, luz);
        vertice(vc, pose, x1, y, z1, u1, v1, r, g, b, luz);
        vertice(vc, pose, x1, y, z0, u1, v0, r, g, b, luz);
    }

    /** Hacia qué lado está la fundición pegada (o null si no hay). */
    private static Direction boquilla(MesaColadaBlockEntity be) {
        Level level = be.getLevel();
        if (level == null)
            return null;
        Direction d = be.desde();
        if (d != null && esFundicion(level, be, d))
            return d;
        for (Direction h : Direction.Plane.HORIZONTAL)
            if (esFundicion(level, be, h))
                return h;
        return null;
    }

    private static boolean esFundicion(Level level, MesaColadaBlockEntity be, Direction d) {
        var st = level.getBlockState(be.getBlockPos().relative(d));
        return st.is(VoltajeBlocks.CARCASA_FUNDICION.get()) || st.is(VoltajeBlocks.FUNDICION.get());
    }

    /** Un hilo de metal que cae de la boquilla al molde (en el espacio de la boquilla mirando al norte). */
    private static void chorro(MesaColadaBlockEntity be, FluidStack f, PoseStack ms, MultiBufferSource buffer) {
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(f.getFluid());
        TextureAtlasSprite spr = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getFlowingTexture(f));
        int color = ext.getTintColor(f);
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        float lleno = Math.min(1f, f.getAmount() / (float) Metales.LINGOTE);
        float y0 = (8.1f + 1.5f * lleno) / 16f, y1 = 11.2f / 16f;
        float x0 = 7.3f / 16, x1 = 8.7f / 16, z0 = 3.7f / 16, z1 = 4.9f / 16;
        VertexConsumer vc = buffer.getBuffer(RenderType.translucent());
        PoseStack.Pose pose = ms.last();
        float u0 = spr.getU(0.4f), u1 = spr.getU(0.5f), v0 = spr.getV(0f), v1 = spr.getV(y1 - y0);
        int luz = LightTexture.FULL_BRIGHT;
        // cuatro caras verticales
        cara(vc, pose, x0, z0, x1, z0, y0, y1, u0, u1, v0, v1, r, g, b, luz, 0, 0, -1);
        cara(vc, pose, x1, z1, x0, z1, y0, y1, u0, u1, v0, v1, r, g, b, luz, 0, 0, 1);
        cara(vc, pose, x0, z1, x0, z0, y0, y1, u0, u1, v0, v1, r, g, b, luz, -1, 0, 0);
        cara(vc, pose, x1, z0, x1, z1, y0, y1, u0, u1, v0, v1, r, g, b, luz, 1, 0, 0);
    }

    private static void cara(VertexConsumer vc, PoseStack.Pose pose, float ax, float az, float bx, float bz, float y0, float y1,
            float u0, float u1, float v0, float v1, float r, float g, float b, int luz, float nx, float ny, float nz) {
        vc.addVertex(pose, ax, y1, az).setColor(r, g, b, 1f).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, ax, y0, az).setColor(r, g, b, 1f).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, bx, y0, bz).setColor(r, g, b, 1f).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, bx, y1, bz).setColor(r, g, b, 1f).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(pose, nx, ny, nz);
    }

    private static void vertice(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, float r,
            float g, float b, int luz) {
        vc.addVertex(pose, x, y, z).setColor(r, g, b, 1f).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz)
                .setNormal(pose, 0, 1, 0);
    }
}
