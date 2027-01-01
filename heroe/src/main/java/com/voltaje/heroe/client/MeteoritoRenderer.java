package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.heroe.villano.MeteoritoEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** La roca, con las grietas al rojo, que se abren según se le va dando, y la cola de fuego. */
public class MeteoritoRenderer extends EntityRenderer<MeteoritoEntity> {

    public MeteoritoRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    @Override
    public void render(MeteoritoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float t = e.tickCount + pt, mal = 1 - e.queda();
        ms.pushPose();
        ms.translate(0, e.getBbHeight() / 2, 0);
        if (e.tocado > 0)
            ms.translate(Mth.sin(t * 9) * 0.02 * e.tocado, Mth.cos(t * 7) * 0.02 * e.tocado, 0);
        // la cola sale hacia arriba
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.ZP.rotationDegrees(180 + 3 * Mth.sin(t * 0.3f)));
            ms.mulPose(Axis.YP.rotationDegrees(45 * i + t));
            LuzHeroe.chorro(b.getBuffer(LuzHeroe.LLAMA), ms.last().pose(), 3.1f, 15 + 1.5f * Mth.sin(t * 0.9f + i), 1, 0.45f, 0.12f, 0.9f);
            LuzHeroe.chorro(b.getBuffer(LuzHeroe.LLAMA), ms.last().pose(), 1.9f, 9 + Mth.sin(t * 1.3f + i), 1, 0.85f, 0.45f, 0.9f);
            ms.popPose();
        }
        LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), 5.4f + 0.3f * Mth.sin(t * 0.7f), 1, 0.42f, 0.12f, 0.75f);
        ms.mulPose(Axis.YP.rotationDegrees(t * 2));
        ms.mulPose(Axis.XP.rotationDegrees(t * 1.3f));
        ms.scale(2.15f, 2.15f, 2.15f);
        HeroePartials.centrado(HeroePartials.METEORITO, ms, b, LightTexture.pack(9, 15), e.tocado > 5 ? 0xFFB090 : 0xFFFFFF);
        float k = 1.01f + 0.05f * mal;
        ms.scale(k, k, k);
        HeroePartials.centrado(HeroePartials.GRIETAS, ms, b, LightTexture.FULL_BRIGHT, TrajeDibujo.mezcla(0xFFFFFF, 0.55f + 0.3f * mal + 0.15f * Mth.sin(t * 0.25f)));
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(MeteoritoEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
