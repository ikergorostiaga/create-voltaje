package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.heroe.villano.AvionEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** El avión de pasajeros, hecho de cinco trozos de tres bloques cada uno. */
public class AvionRenderer extends EntityRenderer<AvionEntity> {

    /** Lo que mide cada trozo. */
    private static final float T = 3;

    public AvionRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 2;
    }

    @Override
    public void render(AvionEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float t = e.tickCount + pt;
        boolean roto = e.estado() == AvionEntity.ROTO;
        ms.pushPose();
        ms.translate(0, 1.5, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.cabeceoAntes, e.cabeceo)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.alabeoAntes, e.alabeo)));
        int c = roto ? 0x55504C : 0xFFFFFF;
        // el morro mira hacia +z
        trozo(ms, b, luz, c, HeroePartials.MORRO, 0, 0, T);
        trozo(ms, b, luz, c, HeroePartials.MEDIO, 0, 0, 0);
        trozo(ms, b, luz, c, HeroePartials.COLA, 0, 0, -T);
        trozo(ms, b, luz, c, HeroePartials.ALA_D, -2.6f, -0.35f, -0.1f);
        trozo(ms, b, luz, c, HeroePartials.ALA_I, 2.6f, -0.35f, -0.1f);
        for (int i = -1; i <= 1; i += 2) {
            ms.pushPose();
            ms.translate(i * 3.1, -0.72, 0.95);
            if (e.estado() < AvionEntity.SALVADO)
                ms.mulPose(Axis.ZP.rotationDegrees(t * (i > 0 ? 40 : 9)));
            HeroePartials.centrado(HeroePartials.HELICE, ms, b, luz, c);
            ms.popPose();
        }
        // las luces de las puntas
        if (!roto && (int) t / 8 % 2 == 0)
            for (int i = -1; i <= 1; i += 2) {
                ms.pushPose();
                ms.translate(i * 4.1, -0.3, -0.5);
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), 0.4f, i < 0 ? 0.2f : 1, i < 0 ? 1 : 0.15f, 0.2f, 1);
                ms.popPose();
            }
        if (e.estado() < AvionEntity.SALVADO) {
            ms.pushPose();
            ms.translate(-3.1, -0.7, 0);
            LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), 1.1f + 0.2f * Mth.sin(t * 1.7f), 1, 0.45f, 0.12f, 1);
            ms.popPose();
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    private static void trozo(PoseStack ms, MultiBufferSource b, int luz, int c, dev.engine_room.flywheel.lib.model.baked.PartialModel p, float x, float y, float z) {
        ms.pushPose();
        ms.translate(x, y, z);
        HeroePartials.centrado(p, ms, b, luz == 0 ? LightTexture.pack(0, 4) : luz, c);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AvionEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
