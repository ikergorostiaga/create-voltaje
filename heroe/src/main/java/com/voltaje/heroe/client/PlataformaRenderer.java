package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.heroe.AparatoBlock;
import com.voltaje.heroe.base.PlataformaBlockEntity;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El traje de pie en el podio y los cuatro brazos, que llevan cada pieza a su sitio. */
public class PlataformaRenderer extends SafeBlockEntityRenderer<PlataformaBlockEntity> {

    private static final double L = 1.15, FUERA = 1.18;

    public PlataformaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(PlataformaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt;
        Player quien = be.encima();
        float monta = be.demo >= 0 ? Mth.clamp(be.demo + pt * be.demoPaso, 0, 1) : quien != null ? Puesto.si(quien).montaje(pt) : -1;
        Modelo m = quien != null ? Puesto.si(quien).modelo() : com.voltaje.heroe.traje.TrajeItem.modelo(be.traje());
        ms.pushPose();
        ms.translate(0.5, 0.25, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        // el traje elegido, de pie, mientras no haya nadie encima
        if (!be.traje().isEmpty() && quien == null && (be.demo >= 0 || !ocupada(be))) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180));
            ms.scale(m.talla, m.talla, m.talla);
            TrajeDibujo.Vista v = Maniqui.vista(be.traje(), t);
            Poses.Postura p = new Poses.Postura();
            p.edad = t;
            p.montando = 0.35f;
            if (be.demo >= 0) {
                v.montaje = monta;
                v.como = Puesto.PLATAFORMA;
                p.montando = Mth.clamp(Math.min(monta * 8, (1 - monta) * 9), 0, 1);
            }
            Maniqui.dibujar(ms, b, l, v, p);
            ms.popPose();
        }
        for (int i = 0; i < 4; i++) {
            int sx = i % 2 == 0 ? -1 : 1, sz = i < 2 ? 1 : -1;
            Vec3 h = new Vec3(sx * FUERA, 0.12, sz * FUERA), a = new Vec3(sx * 1.05, 0.95 + 0.03 * Mth.sin(t * 0.05f + i), sz * 0.95);
            boolean coge = false;
            if (monta >= 0 && monta < 1 && m != null) {
                for (Pieza p : Pieza.TODAS)
                    if (TrajeDibujo.brazo(p) == i) {
                        float k = p.avance(monta);
                        if (k > 0 && k < 1) {
                            Vec3 s = Maniqui.sitio(p, k, m);
                            a = a.lerp(s, Math.min(1, k * 7));
                            coge = true;
                            break;
                        }
                    }
            } else if (be.suelda && m != null) {
                // soldando, cada uno por un lado
                double q = t * 0.07 + i * 1.6;
                a = new Vec3(sx * 0.42 * m.talla, (0.9 + 0.6 * Math.sin(q)) * m.talla, sz * 0.4 * m.talla);
                coge = true;
                if ((int) (t * 0.5f + i) % 4 == 0) {
                    ms.pushPose();
                    ms.translate(a.x * 0.85, a.y, a.z * 0.85);
                    LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), 0.35f, 0.6f, 0.85f, 1, 1);
                    ms.popPose();
                }
            }
            brazo(ms, b, l, h, a, coge);
        }
        ms.popPose();
    }

    private static boolean ocupada(PlataformaBlockEntity be) {
        Vec3 c = be.arriba();
        for (Player p : be.getLevel().players())
            if (p.distanceToSqr(c) < 0.8)
                return true;
        return false;
    }

    /** Un brazo de dos tramos desde la esquina hasta ese punto, con el codo hacia arriba. */
    private static void brazo(PoseStack ms, MultiBufferSource b, int luz, Vec3 h, Vec3 a, boolean cerrada) {
        double dx = a.x - h.x, dy = a.y - h.y, dz = a.z - h.z, plano = Math.hypot(dx, dz), lejos = Math.clamp(Math.sqrt(plano * plano + dy * dy), 0.3, 2 * L - 0.02);
        double sube = Math.atan2(dy, plano), codo = Math.acos(Mth.clamp(lejos / (2 * L), -1, 1));
        ms.pushPose();
        ms.translate(h.x, h.y, h.z);
        ms.mulPose(Axis.YP.rotation((float) Math.atan2(dx, dz)));
        HeroePartials.centrado(HeroePartials.HOMBRO, ms, b, luz, 0xFFFFFF);
        ms.mulPose(Axis.XP.rotation((float) -(sube + codo)));
        ms.translate(0, 0, L / 2);
        HeroePartials.centrado(HeroePartials.BRAZO, ms, b, luz, 0xFFFFFF);
        ms.translate(0, 0, L / 2);
        ms.mulPose(Axis.XP.rotation((float) (2 * codo)));
        ms.translate(0, 0, L / 2);
        HeroePartials.centrado(HeroePartials.ANTEBRAZO, ms, b, luz, 0xFFFFFF);
        ms.translate(0, 0, L / 2);
        if (cerrada)
            ms.scale(0.8f, 0.8f, 1);
        HeroePartials.centrado(HeroePartials.PINZA, ms, b, luz, 0xFFFFFF);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(PlataformaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 3, 0);
    }
}
