package com.voltaje.defensa.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * Un personaje de dos piernas hecho con modelos de bloque: las piernas andan, la cabeza mira y los brazos (con lo que
 * lleven en ellos) suben al apuntar. Las medidas están en píxeles y son las de herramientas/texturas/arte_defensa_v3.py
 */
public class PiezasRenderer<T extends Mob> extends EntityRenderer<T> {

    /** Las piezas de un personaje. */
    public record Piezas(PartialModel cuerpo, PartialModel cabeza, PartialModel pierna, PartialModel brazos) {
    }

    /** Lo que cambia de uno a otro. */
    public interface Postura<T> {
        /** De 0 (brazos bajados) a 1 (apuntando). */
        float apunta(T e, float pt);
    }

    protected static final float CADERA = 13, CUELLO = 25, HOMBRO = 22;

    protected final Piezas piezas;
    private final Postura<T> postura;

    public PiezasRenderer(EntityRendererProvider.Context context, Piezas piezas, Postura<T> postura) {
        super(context);
        this.piezas = piezas;
        this.postura = postura;
        shadowRadius = 0.45f;
    }

    /** Las suyas, si no todos los de su clase van iguales. */
    protected Piezas piezas(T e) {
        return piezas;
    }

    @Override
    public void render(T e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        Piezas piezas = piezas(e);
        int golpe = LivingEntityRenderer.getOverlayCoords(e, 0);
        float cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        float cabeza = Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - cuerpo), -75, 75), mira = Mth.lerp(pt, e.xRotO, e.getXRot());
        float fuerza = Math.min(1, e.walkAnimation.speed(pt)), paso = Mth.cos(e.walkAnimation.position(pt) * 0.6662f) * fuerza;
        float t = e.tickCount + pt, alza = postura.apunta(e, pt);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
        if (e.deathTime > 0)
            ms.mulPose(Axis.XP.rotationDegrees(-90 * Mth.sqrt(Math.min(1, (e.deathTime + pt - 1) / 20 * 1.6f))));
        // bota un poco al andar
        VehiculoRenderer.ir(ms, 0, Math.abs(paso) * 0.8, 0);

        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            VehiculoRenderer.ir(ms, 2.6 * lado, CADERA, 0);
            ms.mulPose(Axis.XP.rotationDegrees(-42 * paso * lado));
            pieza(piezas.pierna, ms, buffer, luz, golpe);
            ms.popPose();
        }
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, CADERA, 0);
        ms.mulPose(Axis.YP.rotationDegrees(5 * paso));
        ms.mulPose(Axis.XP.rotationDegrees(4 + 5 * fuerza));
        VehiculoRenderer.ir(ms, 0, -CADERA, 0);
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, CADERA, 0);
        pieza(piezas.cuerpo, ms, buffer, luz, golpe);
        ms.popPose();
        adornos(e, t, pt, ms, buffer, luz, golpe);

        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, CUELLO, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-cabeza));
        ms.mulPose(Axis.XP.rotationDegrees(mira - 4));
        pieza(piezas.cabeza, ms, buffer, luz, golpe);
        ms.popPose();

        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, HOMBRO, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-cabeza * Mth.clamp(alza, 0, 1)));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(alza, 38 + 6 * paso + 1.5f * Mth.sin(t * 0.07f), mira - 4)));
        pieza(piezas.brazos, ms, buffer, luz, golpe);
        arma(e, pt, ms, buffer);
        ms.popPose();
        ms.popPose();
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Lo que se dibuja además en el cuerpo (con el origen en el suelo, entre los pies). */
    protected void adornos(T e, float t, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
    }

    /** El fogonazo o el rayo del arma, con el origen en los hombros y mirando a +z. */
    protected void arma(T e, float pt, PoseStack ms, MultiBufferSource buffer) {
    }

    /** Una pieza con su articulación en el origen. Se pone roja al recibir un golpe. */
    static void pieza(@Nullable PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
        if (modelo == null)
            return;
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()),
                null, modelo.get(), 1f, 1f, 1f, luz, golpe);
        ms.popPose();
    }

    @Override
    protected boolean shouldShowName(T e) {
        return super.shouldShowName(e) && e.hasCustomName();
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
