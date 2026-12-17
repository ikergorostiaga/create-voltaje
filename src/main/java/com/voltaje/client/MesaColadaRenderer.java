package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
import net.minecraft.world.inventory.InventoryMenu;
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

    private static void vertice(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, float r,
            float g, float b, int luz) {
        vc.addVertex(pose, x, y, z).setColor(r, g, b, 1f).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz)
                .setNormal(pose, 0, 1, 0);
    }
}
