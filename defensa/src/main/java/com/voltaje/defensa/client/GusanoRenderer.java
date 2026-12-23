package com.voltaje.defensa.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.nucleo.GusanoEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El Gusano de acero: la cabeza con sus mandíbulas de taladro, los anillos por el camino que ha hecho y la cola. */
public class GusanoRenderer extends EntityRenderer<GusanoEntity> {

    public GusanoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(GusanoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, esc = e.getEscala();
        int golpe = LivingEntityRenderer.getOverlayCoords(e, 0);
        // con xOld, y no getPosition(pt): en Ponder solo se guarda esa posición anterior
        Vec3 aqui = new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ())), antes = aqui;
        List<Vec3> l = e.cuerpo(GusanoEntity.ANILLOS, GusanoEntity.PASO * esc);
        // entre tick y tick, el cuerpo se mueve lo mismo que la cabeza le lleva de ventaja
        double avanza = e.position().distanceTo(aqui) / (GusanoEntity.PASO * esc);
        int n = l.size();
        for (int i = 0; i < n; i++) {
            // reventando: los anillos van desapareciendo desde la cabeza
            if (e.deathTime > 0 && i < e.deathTime * n / 20)
                continue;
            Vec3 p = l.get(i), sig = i + 1 < n ? l.get(i + 1) : p.add(p.subtract(antes));
            p = p.lerp(sig, Math.min(1, avanza));
            Vec3 d = antes.subtract(p);
            // en Ponder, lo que queda por debajo de la base no se ve
            if (esc != 1 && p.y < 0) {
                antes = p;
                continue;
            }
            float k = i == n - 1 ? 0.7f : 1 - 0.35f * Math.max(0, i - n * 0.5f) / (n * 0.5f);
            ms.pushPose();
            Vec3 r = p.subtract(aqui);
            ms.translate(r.x, r.y + esc, r.z);
            girar(ms, d);
            ms.mulPose(Axis.ZP.rotationDegrees(i * 22.5f));
            ms.scale(k * esc, k * esc, k * esc);
            PiezasRenderer.pieza(i == n - 1 ? DefensaPartials.GUSANO_COLA : DefensaPartials.GUSANO_ANILLO, ms, buffer, luzEn(e, p, luz), golpe);
            ms.popPose();
            antes = p;
        }
        if (e.deathTime < 3) {
            ms.pushPose();
            ms.translate(0, esc, 0);
            ms.scale(esc, esc, esc);
            ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
            ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
            int luzCabeza = luzEn(e, aqui, luz);
            PiezasRenderer.pieza(DefensaPartials.GUSANO_CABEZA, ms, buffer, luzCabeza, golpe);
            // cuatro mandíbulas que se abren y se cierran, y la broca del centro
            float abre = 24 + 16 * Mth.sin(t * 0.45f);
            for (int i = 0; i < 4; i++) {
                ms.pushPose();
                ms.mulPose(Axis.ZP.rotationDegrees(90 * i + 45));
                VehiculoRenderer.ir(ms, 0, 11, 13);
                ms.mulPose(Axis.XP.rotationDegrees(-abre));
                PiezasRenderer.pieza(DefensaPartials.GUSANO_MANDIBULA, ms, buffer, luzCabeza, golpe);
                ms.popPose();
            }
            ms.pushPose();
            VehiculoRenderer.ir(ms, 0, 0, 14);
            ms.mulPose(Axis.ZP.rotationDegrees(t * 38));
            PiezasRenderer.pieza(DefensaPartials.GUSANO_BROCA, ms, buffer, luzCabeza, golpe);
            ms.popPose();
            ms.translate(0, 0, 0.9);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.1f + 0.15f * Mth.sin(t * 0.8f), 1f, 0.35f, 0.08f, 0.8f);
            ms.popPose();
        }
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Pone el eje +z hacia ahí. */
    private static void girar(PoseStack ms, Vec3 d) {
        if (d.lengthSqr() < 1e-6)
            return;
        ms.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z)));
        ms.mulPose(Axis.XP.rotation((float) -Math.atan2(d.y, d.horizontalDistance())));
    }

    /** Cada anillo con la luz de su sitio (dentro de la tierra, la de la cabeza). */
    private static int luzEn(GusanoEntity e, Vec3 p, int luz) {
        BlockPos b = BlockPos.containing(p.x, p.y + 1, p.z);
        return e.level().getBlockState(b).isSolidRender(e.level(), b) ? luz : LevelRenderer.getLightColor(e.level(), b);
    }

    @Override
    public ResourceLocation getTextureLocation(GusanoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
