package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.vehiculo.AvionetaEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * La avioneta: se inclina al girar, mueve los alerones, el timón y los elevadores, y guarda las ruedas al coger altura. Con el
 * motor en marcha, la hélice es un disco borroso.
 */
public class AvionetaRenderer extends EntityRenderer<AvionetaEntity> {

    private static final ResourceLocation DISCO = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/entity/avioneta_disco.png");
    private static final float DIEDRO = 4;

    public AvionetaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.6f;
    }

    @Override
    public void render(AvionetaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        inclinar(e, pt, ms);
        poner(VoltajePartials.AVIONETA_CABINA, ms, vc, luz, 8, -4, 8);

        ms.pushPose();
        ir(ms, 0, 17, 14);
        poner(VoltajePartials.AVIONETA_MORRO, ms, vc, luz, 8, 8, 0);
        ms.popPose();
        ms.pushPose();
        ir(ms, 0, 17, -22);
        poner(VoltajePartials.AVIONETA_COLA, ms, vc, luz, 8, 8, 32);
        ms.popPose();

        // el timón y los elevadores
        ms.pushPose();
        ir(ms, 0, 28, -62.8);
        ms.mulPose(Axis.XP.rotationDegrees(-22.5f));
        ms.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, e.timonAntes, e.timon)));
        poner(VoltajePartials.AVIONETA_TIMON, ms, vc, luz, 8, 8, 8);
        ms.popPose();
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ir(ms, lado * 10.6, 20.4, -59);
            ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.elevadorAntes, e.elevador)));
            poner(VoltajePartials.AVIONETA_ELEVADOR, ms, vc, luz, 0, 8, 8);
            ms.popPose();
        }
        float tren = Mth.lerp(pt, e.trenAntes, e.tren);
        tren = tren * tren * (3 - 2 * tren);
        float alerones = Mth.clamp((e.alabeo - e.alabeoAntes) * 7, -22, 22), ruedas = Mth.lerp(pt, e.ruedaAntes, e.rueda);
        for (int lado = -1; lado <= 1; lado += 2)
            ala(e, ms, vc, luz, lado, tren, alerones, ruedas);
        // la rueda de delante se guarda hacia atrás
        ms.pushPose();
        ir(ms, 0, 9.6, 29);
        ms.mulPose(Axis.XP.rotationDegrees(90 * (1 - tren)));
        pata(ms, vc, luz, 1, 0, -6.2, ruedas);
        ms.popPose();

        helice(e, pt, ms, buffer, vc, luz);
        if (faros(e)) {
            VertexConsumer l = buffer.getBuffer(RenderType.lightning());
            Vec3 a = new Vec3(0, 23 / 16.0, 37 / 16.0);
            Efectos.rayo(l, ms.last().pose(), a, a.add(0, -1.2, 9), 0.4f, 1f, 0.97f, 0.8f, 0.09f);
            Efectos.rayo(l, ms.last().pose(), a, a.add(0, -0.3, 2.4), 0.12f, 1f, 1f, 0.9f, 0.22f);
        }
        poner(VoltajePartials.AVIONETA_CRISTAL, ms, buffer.getBuffer(Vidrio.CRISTAL), luz, 8, -4, 8);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Lo que cabecea y se ladea, alrededor de los asientos. */
    static void inclinar(AvionetaEntity e, float pt, PoseStack ms) {
        ms.translate(0, AvionetaEntity.PIVOTE, 0);
        ms.mulPose(Axis.XP.rotationDegrees(e.getViewXRot(pt)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.alabeoAntes, e.alabeo)));
        ms.translate(0, -AvionetaEntity.PIVOTE, 0);
    }

    private static void ala(AvionetaEntity e, PoseStack ms, VertexConsumer vc, int luz, int lado, float tren, float alerones, float ruedas) {
        ms.pushPose();
        ir(ms, 8 * lado, 13, -6);
        ms.mulPose(Axis.ZP.rotationDegrees(DIEDRO * lado));
        poner(lado > 0 ? VoltajePartials.AVIONETA_ALA_I : VoltajePartials.AVIONETA_ALA_D, ms, vc, luz, lado > 0 ? -12 : 28, 8, 8);
        // los flaps, junto al cuerpo, bajan para aterrizar; los alerones, en la punta, van al revés uno de otro
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ir(ms, lado * (i == 0 ? 9 : 27), 0, i == 0 ? -9 : -7.8);
            ms.mulPose(Axis.XP.rotationDegrees(i == 0 ? -24 * tren : -alerones * lado));
            poner(VoltajePartials.AVIONETA_ALERON, ms, vc, luz, 8, 8, 8);
            ms.popPose();
        }
        ir(ms, 14 * lado, -1.4, 2);
        ms.mulPose(Axis.ZP.rotationDegrees(-DIEDRO * lado * tren - 90 * lado * (1 - tren)));
        pata(ms, vc, luz, lado, 0, -9.2, ruedas);
        ms.popPose();
    }

    /** Una pata que cuelga del origen, con su rueda por el lado de fuera. */
    private static void pata(PoseStack ms, VertexConsumer vc, int luz, int lado, double x, double y, float giro) {
        poner(VoltajePartials.AVIONETA_PATA, ms, vc, luz, 8, 6.8 - y, 8);
        ir(ms, x + 2.4 * lado, y, 0);
        ms.mulPose(Axis.XP.rotationDegrees(giro));
        poner(VoltajePartials.AVIONETA_RUEDA, ms, vc, luz, 8, 8, 8);
    }

    private static void helice(AvionetaEntity e, float pt, PoseStack ms, MultiBufferSource buffer, VertexConsumer vc, int luz) {
        float gas = e.getGas();
        ms.pushPose();
        ir(ms, 0, 16.6, 41);
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.heliceAntes, e.helice)));
        poner(VoltajePartials.AVIONETA_BUJE, ms, vc, luz, 8, 8, 8);
        for (int i = 0; i < 3; i++) {
            ms.pushPose();
            ms.mulPose(Axis.ZP.rotationDegrees(120 * i));
            poner(VoltajePartials.AVIONETA_HELICE, ms, vc, luz, 8, 8, 8);
            ms.popPose();
        }
        ms.popPose();
        if (gas > 0.2f) {
            VertexConsumer d = buffer.getBuffer(RenderType.entityTranslucent(DISCO));
            ms.mulPose(Axis.ZP.rotationDegrees((e.tickCount + pt) * 23));
            Matrix4f m = ms.last().pose();
            float r = 0.98f, a = Math.min(1, (gas - 0.2f) / 0.5f);
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                d.addVertex(m, u * r, v * r, 0.03f).setColor(1f, 1f, 1f, a).setUv((u + 1) / 2, (v + 1) / 2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(ms.last(), 0, 1, 0);
            }
        }
        ms.popPose();
    }

    /** El foco del morro: cuando está oscuro y hay alguien dentro. */
    private static boolean faros(AvionetaEntity e) {
        return e.isVehicle() && e.getEnergia() > 0 && e.level().getMaxLocalRawBrightness(e.blockPosition().above()) < 9;
    }

    private static void ir(PoseStack ms, double x, double y, double z) {
        ms.translate(x / 16, y / 16, z / 16);
    }

    /** Dibuja un modelo con su punto (px, py, pz), en píxeles, en el origen. */
    private static void poner(PartialModel modelo, PoseStack ms, VertexConsumer vc, int luz, double px, double py, double pz) {
        ms.pushPose();
        ms.translate(-px / 16, -py / 16, -pz / 16);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), vc, null, modelo.get(), 1f, 1f, 1f, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AvionetaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    protected int getBlockLightLevel(AvionetaEntity e, net.minecraft.core.BlockPos pos) {
        return faros(e) ? LightTexture.block(LightTexture.FULL_BRIGHT) : super.getBlockLightLevel(e, pos);
    }
}
