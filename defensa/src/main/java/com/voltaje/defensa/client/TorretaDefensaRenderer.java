package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;
import com.voltaje.defensa.torreta.CriogenicaBlockEntity;
import com.voltaje.defensa.torreta.FrancotiradoraBlockEntity;
import com.voltaje.defensa.torreta.LanzallamasBlockEntity;
import com.voltaje.defensa.torreta.MorteroBlockEntity;
import com.voltaje.defensa.torreta.ReparadoraBlockEntity;
import com.voltaje.defensa.torreta.SonicaBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.tren.TorretaTrenBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La parte que se mueve de las torretas: la horquilla gira y el arma sube y baja. Y el fogonazo o el rayo al disparar. */
public class TorretaDefensaRenderer<T extends TorretaBase> implements BlockEntityRenderer<T> {

    public TorretaDefensaRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static PartialModel cabeza(TorretaBase be) {
        if (be instanceof LanzallamasBlockEntity)
            return DefensaPartials.LANZALLAMAS;
        if (be instanceof MorteroBlockEntity)
            return DefensaPartials.MORTERO;
        if (be instanceof CriogenicaBlockEntity)
            return DefensaPartials.CRIOGENICA;
        if (be instanceof AntiaereaBlockEntity)
            return DefensaPartials.ANTIAEREA;
        if (be instanceof FrancotiradoraBlockEntity)
            return DefensaPartials.FRANCOTIRADORA;
        if (be instanceof SonicaBlockEntity)
            return DefensaPartials.SONICA;
        if (be instanceof ReparadoraBlockEntity)
            return DefensaPartials.REPARADORA;
        if (be instanceof TorretaTrenBlockEntity)
            return DefensaPartials.TREN_CABEZA;
        return DefensaPartials.AMETRALLADORA;
    }

    /** Hasta dónde llega el cañón desde el eje, en bloques. */
    private static double largo(TorretaBase be) {
        return be instanceof MorteroBlockEntity ? 0.75 : be instanceof AntiaereaBlockEntity ? 0.5 : be instanceof FrancotiradoraBlockEntity ? 1.35
                : be instanceof SonicaBlockEntity || be instanceof ReparadoraBlockEntity ? 0.6 : 0.8;
    }

    @Override
    public void render(T be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float giro = Mth.lerp(pt, be.giroAntes, be.giro);
        float incl = Mth.lerp(pt, be.inclinacionAntes, be.inclinacion);
        float edad = be.edadDisparo(pt);
        if (edad < 0)
            edad = 1000;
        float eje = (float) be.alturaPivote();

        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotation(giro));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(DefensaPartials.HORQUILLA, ms, buffer, light);

        ms.translate(0.5, eje, 0.5);
        ms.mulPose(Axis.XP.rotation(incl));
        // retroceso
        float golpe = be instanceof MorteroBlockEntity ? 0.22f : be instanceof FrancotiradoraBlockEntity ? 0.28f
                : be instanceof SonicaBlockEntity ? 0.12f : be instanceof AntiaereaBlockEntity ? 0.08f
                : be instanceof AmetralladoraBlockEntity ? 0.05f : 0;
        float dura = be instanceof MorteroBlockEntity || be instanceof FrancotiradoraBlockEntity ? 12 : be instanceof SonicaBlockEntity ? 6 : 3;
        if (edad < dura)
            ms.translate(0, 0, golpe * (1 - edad / dura));
        ms.translate(-0.5, -eje, -0.5);
        Dibujo.modelo(cabeza(be), ms, buffer, light);

        if (be instanceof AmetralladoraBlockEntity) {
            // los cañones dan vueltas mientras dispara y se van parando
            float vuelta = edad < 30 ? be.tiempo(pt) % 3600 * 40f : 0;
            ms.pushPose();
            ms.translate(0.5, eje, 0.5);
            ms.mulPose(Axis.ZP.rotationDegrees(vuelta));
            ms.translate(-0.5, -eje, -0.5);
            Dibujo.modelo(DefensaPartials.AMETRALLADORA_CANONES, ms, buffer, light);
            ms.popPose();
        }
        // fogonazo en la punta del cañón
        if (edad < 2 && !(be instanceof CriogenicaBlockEntity || be instanceof SonicaBlockEntity || be instanceof ReparadoraBlockEntity)) {
            float a = 1 - edad / 2;
            Vec3 p = new Vec3(0.5, eje, 0.5 - largo(be));
            VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
            Dibujo.rayo(vc, ms.last().pose(), p, p.add(0, 0, -0.3), 0.09f, 1f, 0.55f, 0.1f, 0.7f * a);
            Dibujo.rayo(vc, ms.last().pose(), p, p.add(0, 0, -0.18), 0.05f, 1f, 0.95f, 0.6f, 0.9f * a);
        }
        ms.popPose();

        dibujarTiro(be, edad, pt, ms.last().pose(), buffer);
    }

    /** Lo que se ve entre el cañón y el enemigo: balas, rayos, ondas... */
    private void dibujarTiro(T be, float edad, float pt, Matrix4f m, MultiBufferSource buffer) {
        Vec3 fin = be.puntoObjetivo(pt);
        if (be instanceof LanzallamasBlockEntity || be instanceof MorteroBlockEntity || be instanceof AntiaereaBlockEntity)
            return;
        Vec3 origen = Vec3.atLowerCornerOf(be.getBlockPos());
        Vec3 piv = be.pivote();
        // sin objetivo (el que tenía acaba de morir) la onda sale igual, hacia donde mira
        Vec3 dir = fin != null ? fin.subtract(piv).normalize()
                : new Vec3(-Math.sin(be.giro) * Math.cos(be.inclinacion), Math.sin(be.inclinacion), -Math.cos(be.giro) * Math.cos(be.inclinacion));
        Vec3 a = piv.add(dir.scale(largo(be))).subtract(origen);

        if (be instanceof SonicaBlockEntity) {
            // anillos que salen y se van abriendo
            for (int i = 0; i < 4; i++) {
                float t = (edad - i * 1.5f) / 9;
                if (t <= 0 || t >= 1)
                    continue;
                double lejos = t * be.getAlcance();
                Dibujo.anillo(buffer.getBuffer(RenderType.lightning()), m, a.add(dir.scale(lejos)), dir, 0.25 + lejos * 0.55, 0.045f,
                        0.7f, 0.5f, 1f, 0.7f * (1 - t));
            }
            return;
        }
        if (fin == null)
            return;
        Vec3 b = fin.subtract(origen);
        if (be instanceof FrancotiradoraBlockEntity) {
            // la mira láser, y el rastro de la bala
            VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
            if (be.getEstado() == TorretaBase.DISPARANDO)
                Dibujo.rayo(vc, m, a, b, 0.008f, 1f, 0.1f, 0.08f, 0.55f);
            if (edad < 9) {
                float al = 1 - edad / 9;
                Dibujo.rayo(vc, m, a, b, 0.05f, 1f, 0.8f, 0.5f, 0.35f * al);
                Dibujo.rayo(vc, m, a, b, 0.018f, 1f, 1f, 0.9f, 0.9f * al);
            }
            return;
        }
        boolean hielo = be instanceof CriogenicaBlockEntity, cura = be instanceof ReparadoraBlockEntity;
        float vida = hielo ? 7 : cura ? 14 : 2;
        if (edad > vida)
            return;
        float al = 1 - edad / vida;
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        if (hielo || cura) {
            Dibujo.rayo(vc, m, a, b, 0.09f, cura ? 0.25f : 0.35f, cura ? 1f : 0.75f, cura ? 0.45f : 1f, 0.45f * al);
            Dibujo.rayo(vc, m, a, b, 0.03f, 0.9f, 1f, cura ? 0.9f : 1f, 0.9f * al);
        } else {
            // la bala trazadora: un trocito que corre hacia el enemigo
            Vec3 d = b.subtract(a);
            Dibujo.rayo(vc, m, a.add(d.scale(edad / vida * 0.7)), a.add(d.scale(Math.min(1, edad / vida * 0.7 + 0.35))),
                    0.02f, 1f, 0.85f, 0.35f, 0.9f);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(T be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(T be) {
        return new AABB(be.getBlockPos()).inflate(be.getAlcance() + 2);
    }
}
