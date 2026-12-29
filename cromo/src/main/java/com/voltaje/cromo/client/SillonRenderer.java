package com.voltaje.cromo.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.client.Reloj;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/** Lo que se mueve en el sillón: los dos brazos (la pinza trae la pieza y el láser la suelda), la lámpara y el monitor con las constantes. */
public class SillonRenderer extends SafeBlockEntityRenderer<SillonBlockEntity> {

    /** Lo que miden los dos tramos de un brazo, y dónde están las torretas: a los lados, en alto y hacia la cabecera desde el centro de los pies. */
    static final double TRAMO = 13 / 16d, TORRETA_LADO = 9.5 / 16, TORRETA_ALTO = 20 / 16d, TORRETA_FONDO = 19 / 16d;

    public SillonRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** A qué altura del cuerpo está cada hueco: bloques desde los pies y hacia el lado. */
    static double[] donde(Hueco h) {
        return switch (h) {
            case OJO_DERECHO -> new double[] { 1.62, 0.12 };
            case OJO_IZQUIERDO -> new double[] { 1.62, -0.12 };
            case PULMONES -> new double[] { 1.25, 0.12 };
            case CORAZON -> new double[] { 1.2, 0 };
            case ESTOMAGO -> new double[] { 0.9, 0 };
            case SANGRE -> new double[] { 1.1, 0.34 };
            case PIEL_DENTRO -> new double[] { 1.15, -0.2 };
            case PIEL_FUERA -> new double[] { 1.28, 0.33 };
            case COLUMNA -> new double[] { 1.05, -0.24 };
            case PIERNAS -> new double[] { 0.4, 0.12 };
            case CEREBRO -> new double[] { 1.74, 0.06 };
            case NERVIOS -> new double[] { 1.5, -0.08 };
            case BRAZOS -> new double[] { 0.92, 0.36 };
            case ANTEBRAZO -> new double[] { 0.95, -0.36 };
        };
    }

    /**
     * La punta de un brazo, respecto al centro de abajo del bloque de los pies: x hacia la derecha mirando a la cabecera, y arriba, z hacia la
     * cabecera. Recogido, encima de la cabecera; operando, sobre su hueco y temblando un poco.
     */
    static Vec3 punta(SillonBlockEntity be, boolean laser, float t, float metido) {
        int l = laser ? 1 : -1;
        Vec3 recogido = new Vec3(l * (0.62 + 0.02 * Mth.sin(t * 0.05f + l)), 1.62 + 0.05 * Mth.sin(t * 0.07f + 2 * l), 0.72 + 0.04 * Mth.sin(t * 0.04f));
        Hueco h = be.hueco() == null ? Hueco.CORAZON : be.hueco();
        double[] d = donde(h);
        double largo = d[0] + (laser ? 0.05 * Mth.sin(t * 0.9f) : 0.03 * Mth.sin(t * 0.31f)), lado = d[1] + (laser ? 0.05 * Mth.cos(t * 0.7f) + 0.06 : -0.08),
                encima = 0.17 + (laser ? 0.03 * Mth.sin(t * 0.5f) : 0.08 * Math.max(0, Mth.sin(t * 0.21f)));
        double c = Math.cos(PacienteCliente.CUESTA), i = Math.sin(PacienteCliente.CUESTA);
        Vec3 dentro = new Vec3(lado, PacienteCliente.ALTO + largo * i + encima * c + (laser ? 0.34 : 0.3), PacienteCliente.PIES + largo * c - encima * i);
        float k = metido * metido * (3 - 2 * metido);
        // por el camino, sube: que no atraviese al paciente
        return recogido.lerp(dentro, k).add(0, 0.35 * Mth.sin(k * Mth.PI), 0);
    }

    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource b, int luz) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(Sheets.cutoutBlockSheet()), null, m.get(), 1f, 1f, 1f, luz,
                OverlayTexture.NO_OVERLAY);
    }

    @Override
    protected void renderSafe(SillonBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffers, int luz, int overlay) {
        float t = Reloj.de(be.getLevel()) % 72000 + pt, metido = Mth.lerp(pt, be.brazosAntes, be.brazos);
        Direction d = be.hacia();
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        // en estos ejes: z hacia la cabecera, x hacia su derecha
        ms.mulPose(Axis.YP.rotationDegrees(180 - d.toYRot()));
        brazo(be, ms, buffers, luz, t, metido, false, pt);
        brazo(be, ms, buffers, luz, t, metido, true, pt);
        lampara(be, ms, buffers, luz, t);
        monitor(be, ms, buffers, t);
        ms.popPose();
    }

    /**
     * Los ejes de aquí: tras girar, el norte del modelo (z negativa) es la cabecera. Un punto (lado, alto, fondo) está en (lado, alto, -fondo).
     */
    private void brazo(SillonBlockEntity be, PoseStack ms, MultiBufferSource buffers, int luz, float t, float metido, boolean laser, float pt) {
        int l = laser ? 1 : -1;
        Vec3 base = new Vec3(l * TORRETA_LADO, TORRETA_ALTO, -TORRETA_FONDO), p = punta(be, laser, t, metido), fin = new Vec3(p.x, p.y, -p.z);
        Vec3 v = fin.subtract(base);
        double largo = Math.min(v.length(), 2 * TRAMO - 0.01), plano = Math.sqrt(v.x * v.x + v.z * v.z);
        float yaw = (float) Mth.atan2(v.x, v.z);
        // dos tramos iguales: el codo, siempre hacia arriba
        double alza = Math.atan2(v.y, plano), codo = Math.acos(Mth.clamp(largo / 2 / TRAMO, -1, 1));
        float a = (float) (Math.PI / 2 - (alza + codo)), b = (float) (2 * codo);
        ms.pushPose();
        ms.translate(base.x, base.y, base.z);
        ms.mulPose(Axis.YP.rotation(yaw));
        poner(CromoPartials.TORRETA, ms, buffers, luz);
        ms.mulPose(Axis.XP.rotation(a));
        poner(CromoPartials.BRAZO_A, ms, buffers, luz);
        ms.translate(0, TRAMO, 0);
        ms.mulPose(Axis.XP.rotation(b));
        poner(CromoPartials.BRAZO_B, ms, buffers, luz);
        ms.translate(0, TRAMO, 0);
        // la herramienta, siempre hacia abajo
        ms.mulPose(Axis.XP.rotation((float) Math.PI - a - b));
        ms.mulPose(Axis.YP.rotation(laser ? t * 0.02f : 0));
        poner(laser ? CromoPartials.LASER : CromoPartials.PINZA, ms, buffers, luz);
        boolean opera = be.opera() > 0;
        if (!laser && opera && !be.pieza().isEmpty() && be.opera() > SillonBlockEntity.DURACION * 0.35f) {
            // la pinza trae la pieza nueva
            ms.pushPose();
            ms.translate(0, 0.27, 0);
            ms.scale(0.32f, 0.32f, 0.32f);
            Minecraft.getInstance().getItemRenderer().renderStatic(be.pieza(), ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, ms, buffers, be.getLevel(), 0);
            ms.popPose();
        }
        if (laser && opera && metido > 0.9f) {
            Matrix4f m = ms.last().pose();
            float f = 0.6f + 0.4f * Mth.sin(t * 2.3f);
            VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
            LuzCromo.caja(vc, m, new net.minecraft.world.phys.AABB(-0.008, 0.2, -0.008, 0.008, 0.36, 0.008), 1, 0.25f, 0.45f, f);
            ms.translate(0, 0.36, 0);
            LuzCromo.cruz(buffers.getBuffer(LuzCromo.BRILLO), ms.last().pose(), 0.16f + 0.1f * f, 1, 0.5f, 0.55f, 0.9f * f);
        }
        ms.popPose();
    }

    /** El aro de luz encima del pecho: sigue despacio al sitio donde se opera. */
    private void lampara(SillonBlockEntity be, PoseStack ms, MultiBufferSource buffers, int luz, float t) {
        ms.pushPose();
        ms.translate(0, 31 / 16d, -13 / 16d);
        ms.mulPose(Axis.XP.rotationDegrees(-14 + 2 * Mth.sin(t * 0.03f)));
        poner(CromoPartials.LAMPARA, ms, buffers, luz);
        boolean si = be.ocupado() || be.opera() > 0;
        poner(CromoPartials.LAMPARA_LUZ, ms, buffers, si ? 0xF000F0 : luz);
        if (si) {
            // el cono de luz
            ms.translate(0, -0.12, 0);
            VertexConsumer vc = buffers.getBuffer(LuzCromo.BRILLO);
            LuzCromo.cruz(vc, ms.last().pose(), 0.55f, 0.75f, 0.95f, 1, be.opera() > 0 ? 0.55f : 0.35f);
        }
        ms.popPose();
    }

    /** El monitor flota al lado de la cabecera: el pulso del paciente, o una línea plana si no hay nadie. */
    private void monitor(SillonBlockEntity be, PoseStack ms, MultiBufferSource buffers, float t) {
        ms.pushPose();
        ms.translate(-0.78, 1.55 + 0.015 * Mth.sin(t * 0.06f), -0.35);
        ms.mulPose(Axis.YP.rotationDegrees(35));
        VertexConsumer vc = buffers.getBuffer(LuzCromo.MONITOR);
        Matrix4f m = ms.last().pose();
        boolean vivo = be.ocupado();
        float f = 0.8f + 0.12f * Mth.sin(t * 0.8f);
        // la textura: arriba el marco con el cuerpo, y abajo dos tiras: el pulso y la línea plana
        cuadro(vc, m, -0.36f, -0.2f, 0.36f, 0.28f, 0, 0, 1, 0.625f, vivo ? 0.25f : 0.12f, f * (vivo ? 0.95f : 0.4f), f * (vivo ? 1 : 0.5f), 0.001f);
        float u = t * (be.opera() > 0 ? 0.02f : 0.011f) % 1, v = vivo ? 0.65625f : 0.828125f;
        cuadro(vc, m, -0.04f, -0.13f, 0.31f, 0.1f, u, v, u + 0.6f, v + 0.15f, be.opera() > 0 ? 1 : 0.3f, be.opera() > 0 ? 0.35f : 1, be.opera() > 0 ? 0.4f : 0.75f, -0.004f);
        ms.popPose();
    }

    private static void cuadro(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, float r, float g, float b, float z) {
        vc.addVertex(m, x0, y1, z).setUv(u0, v0).setColor(r, g, b, 1f);
        vc.addVertex(m, x0, y0, z).setUv(u0, v1).setColor(r, g, b, 1f);
        vc.addVertex(m, x1, y0, z).setUv(u1, v1).setColor(r, g, b, 1f);
        vc.addVertex(m, x1, y1, z).setUv(u1, v0).setColor(r, g, b, 1f);
    }

    @Override
    public boolean shouldRenderOffScreen(SillonBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 80;
    }
}
