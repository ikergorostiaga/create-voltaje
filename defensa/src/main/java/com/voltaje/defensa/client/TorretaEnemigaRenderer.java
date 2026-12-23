package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.basenemiga.TorretaEnemigaBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La cabeza de la torreta enemiga, la línea fina con la que apunta y el fogonazo del láser. */
public class TorretaEnemigaRenderer implements BlockEntityRenderer<TorretaEnemigaBlockEntity> {

    public TorretaEnemigaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TorretaEnemigaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float giro = Mth.lerp(pt, be.giroAntes, be.giro), sube = Mth.lerp(pt, be.subeAntes, be.sube), edad = be.edadTiro(pt);
        boolean tuya = be.tuya();
        ms.pushPose();
        ms.translate(0.5, 0.95, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(giro));
        ms.mulPose(Axis.XP.rotationDegrees(-sube));
        VehiculoRenderer.ir(ms, 0, 0, edad < 5 ? -1.6 * (1 - edad / 5) : 0);
        VehiculoRenderer.poner(tuya ? DefensaPartials.TORRETA_ENEMIGA_CABEZA_TUYA : DefensaPartials.TORRETA_ENEMIGA_CABEZA, ms, buffer, light);
        VehiculoRenderer.ir(ms, 0, 0.5, 14);
        VehiculoRenderer.fogonazo(ms, buffer, edad, 4, 0.55f, 0);
        ms.popPose();

        Entity e = be.getObjetivo();
        if (e == null)
            return;
        Vec3 origen = Vec3.atLowerCornerOf(be.getBlockPos()), b = e.getPosition(pt).add(0, e.getBbHeight() * 0.5, 0).subtract(origen), a = new Vec3(0.5, 0.98, 0.5);
        a = a.add(b.subtract(a).normalize().scale(0.85));
        float r = tuya ? 0.2f : 1f, g = tuya ? 0.8f : 0.12f, bl = tuya ? 1f : 0.08f, carga = be.carga(pt);
        var vc = buffer.getBuffer(RenderType.lightning());
        if (edad < 5) {
            float f = 1 - edad / 5;
            Dibujo.rayo(vc, ms.last().pose(), a, b, 0.11f * f, r, g, bl, 0.45f * f);
            Dibujo.rayo(vc, ms.last().pose(), a, b, 0.045f * f, 1f, 0.95f, 0.9f, f);
        } else if (carga > 0)
            Dibujo.rayo(vc, ms.last().pose(), a, b, 0.012f, r, g, bl, 0.2f + 0.5f * carga);
    }

    @Override
    public boolean shouldRenderOffScreen(TorretaEnemigaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(TorretaEnemigaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(26);
    }
}
