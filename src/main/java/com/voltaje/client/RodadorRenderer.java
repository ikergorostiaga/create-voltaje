package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.central.RodadorEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El rodador: una bola de chapa que rueda; al abrirse, la media de arriba se levanta con el cañón y salen tres patas. */
public class RodadorRenderer extends EntityRenderer<RodadorEntity> {

    private static final PartialModel ARRIBA = parte("arriba"), ABAJO = parte("abajo"), CANON = parte("canon"), PATA = parte("pata");

    public RodadorRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    static void preparar() {
    }

    private static PartialModel parte(String n) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/rodador_" + n));
    }

    @Override
    public void render(RodadorEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        int golpe = LivingEntityRenderer.getOverlayCoords(e, 0);
        float t = e.tickCount + pt, abre = Mth.lerp(pt, e.abreAntes, e.abre), cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        float gira = Mth.lerp(pt, e.ruedaAntes, e.rueda) * (1 - Mth.clamp(abre * 1.6f, 0, 1)), k = e.getEscala();
        float retro = e.disparo < 5 ? 1 - (e.disparo + pt) / 5 : 0;
        ms.pushPose();
        ms.scale(k, k, k);
        ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
        if (e.deathTime > 0) {
            ms.translate(0, 0.45, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(Math.min(1, (e.deathTime + pt) / 12) * 80));
            ms.translate(0, -0.45, 0);
        }
        // abierto, sube un poco sobre las patas
        ArgosRenderer.ir(ms, 0, 7.4 + 3 * abre, 0);
        for (int i = 0; i < 3 && abre > 0.05f; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(60 + 120 * i));
            ArgosRenderer.ir(ms, 0, -2, 3);
            ms.mulPose(Axis.XP.rotationDegrees(80 * (1 - abre)));
            ms.scale(1, 1, 0.3f + 0.7f * abre);
            ArgosRenderer.poner(PATA, ms, buffer, luz, golpe);
            ms.popPose();
        }
        ms.mulPose(Axis.XP.rotation(gira));
        ArgosRenderer.poner(ABAJO, ms, buffer, luz, golpe);
        ms.pushPose();
        ArgosRenderer.ir(ms, 0, 6.5 * abre, -1.5 * abre);
        ms.mulPose(Axis.XP.rotationDegrees(-16 * abre));
        ArgosRenderer.poner(ARRIBA, ms, buffer, luz, golpe);
        ms.popPose();
        if (abre > 0.05f) {
            ms.pushPose();
            ArgosRenderer.ir(ms, 0, 3.4 * abre, 1 - 2.5 * retro);
            // el cañón mira a donde apunta
            Vec3 d = e.getDiana().subtract(e.boca());
            float pica = e.getEstado() == RodadorEntity.ABIERTO && e.getEscala() == 1 ? (float) Math.toDegrees(Math.atan2(-d.y, d.horizontalDistance())) : 0;
            ms.mulPose(Axis.XP.rotationDegrees(Mth.clamp(pica, -50, 50)));
            ms.scale(1, 1, 0.4f + 0.6f * abre);
            ArgosRenderer.poner(CANON, ms, buffer, luz, golpe);
            float carga = e.getEstado() == RodadorEntity.ABIERTO ? 0.5f + 0.5f * Mth.sin(t * 0.8f) : 0;
            Brillo.cruz(buffer.getBuffer(Brillo.TIPO), ms.last().pose(), new Vec3(0, 0, 0.62), 0.16f + 0.1f * carga + 0.45f * retro, 1f, 0.25f, 0.1f, 0.9f * abre);
            ms.popPose();
        }
        ms.popPose();
        if (e.isAlive())
            rayos(e, pt, t, ms, buffer);
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Con lo que apunta (fino y parpadeando) y el disparo. */
    private static void rayos(RodadorEntity e, float pt, float t, PoseStack ms, MultiBufferSource buffer) {
        Vec3 aqui = new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ()));
        Vec3 a = e.boca().subtract(e.position()), b = e.getDiana().subtract(aqui);
        float tiempo = e.tiempo(pt);
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        var m = ms.last().pose();
        if (e.disparo < 4) {
            float f = 1 - (e.disparo + pt) / 4;
            Efectos.rayo(vc, m, a, b, 0.09f * f, 1f, 0.2f, 0.08f, 0.45f);
            Efectos.rayo(vc, m, a, b, 0.035f * f, 1f, 0.85f, 0.7f, 0.95f);
            Brillo.cruz(buffer.getBuffer(Brillo.TIPO), m, b, 0.6f * f, 1f, 0.35f, 0.12f, 0.9f);
        } else if (e.getEstado() == RodadorEntity.ABIERTO && tiempo > 6 && tiempo < RodadorEntity.PRIMERO + 2 * RodadorEntity.CADA) {
            float n = Mth.positiveModulo(tiempo - RodadorEntity.PRIMERO, RodadorEntity.CADA);
            boolean fijo = n >= RodadorEntity.CADA - RodadorEntity.FIJA;
            Efectos.rayo(vc, m, a, b, 0.012f, 1f, 0.15f, 0.08f, fijo ? 0.9f : 0.3f + 0.15f * Mth.sin(t * 2));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RodadorEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
