package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.enjambre.llegada.CapsulaEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** La cápsula cayendo, envuelta en fuego. */
public class CapsulaCayendoRenderer extends EntityRenderer<CapsulaEntity> {

    public CapsulaCayendoRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    @Override
    public boolean shouldRender(CapsulaEntity e, Frustum f, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(CapsulaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        Minecraft mc = Minecraft.getInstance();
        // desde dentro solo se ve la ventanilla
        if (mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && mc.getCameraEntity().getVehicle() == e)
            return;
        float t = e.edad + pt, arde = Mth.clamp(t / 30, 0, 1);
        ms.pushPose();
        ms.translate(0, 1.3, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-e.rumbo()));
        ms.mulPose(Axis.XP.rotationDegrees(-22));
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(45 * i + t * 3));
            LuzEnjambre.chorro(b.getBuffer(LuzEnjambre.LLAMA), ms.last().pose(), 1.9f, (11 + Mth.sin(t * 0.9f + i)) * arde, 1, 0.45f, 0.14f, 0.9f);
            LuzEnjambre.chorro(b.getBuffer(LuzEnjambre.LLAMA), ms.last().pose(), 1.1f, (6.5f + Mth.sin(t * 1.3f + i)) * arde, 1, 0.85f, 0.5f, 0.9f);
            ms.popPose();
        }
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 3.4f + 0.2f * Mth.sin(t * 0.8f), 1, 0.45f, 0.15f, 0.7f * arde);
        ms.mulPose(Axis.YP.rotationDegrees(t * 7));
        ms.translate(0, -0.75, 0);
        EnjambrePartials.dibujar(EnjambrePartials.CASCO, ms, b, LightTexture.pack(11, 15), Celulas.entre(0xFFFFFF, 0xFFA070, arde * 0.6f));
        ms.pushPose();
        ms.translate(0, 0, -0.06);
        EnjambrePartials.dibujar(EnjambrePartials.TAPA, ms, b, LightTexture.pack(11, 15), 0xFFD0B0);
        ms.popPose();
        EnjambrePartials.dibujar(EnjambrePartials.LUCES, ms, b, LightTexture.FULL_BRIGHT, 0xFFFFFF);
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(CapsulaEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
