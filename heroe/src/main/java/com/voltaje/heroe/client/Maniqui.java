package com.voltaje.heroe.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Un cuerpo invisible para enseñar trajes vacíos: en la vitrina, en la estatua, en la plataforma y en su pantalla. */
final class Maniqui {

    /** Lo que encoge el juego a los jugadores. */
    static final float TALLA = 0.9375f;
    @Nullable
    private static HumanoidModel<LivingEntity> cuerpo;

    private Maniqui() {
    }

    static void olvidar() {
        cuerpo = null;
    }

    private static HumanoidModel<LivingEntity> cuerpo() {
        if (cuerpo == null)
            cuerpo = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER));
        return cuerpo;
    }

    /** Con los pies en el origen y de cara a -z. */
    static void dibujar(PoseStack ms, MultiBufferSource b, int luz, TrajeDibujo.Vista v, Poses.Postura p) {
        HumanoidModel<LivingEntity> m = cuerpo();
        m.head.resetPose();
        m.hat.resetPose();
        m.body.resetPose();
        m.rightArm.resetPose();
        m.leftArm.resetPose();
        m.rightLeg.resetPose();
        m.leftLeg.resetPose();
        m.rightArm.zRot = 0.07f;
        m.leftArm.zRot = -0.07f;
        Poses.poner(m, p);
        ms.pushPose();
        ms.translate(0, -Poses.baja(p), 0);
        ms.scale(-TALLA, -TALLA, TALLA);
        ms.translate(0, -1.501, 0);
        TrajeDibujo.dibujar(ms, b, luz, OverlayTexture.NO_OVERLAY, m, v);
        TrajeDibujo.luces(ms, b, m, v);
        ms.popPose();
    }

    static TrajeDibujo.Vista vista(ItemStack s, float tiempo) {
        TrajeDibujo.Vista v = TrajeDibujo.Vista.de(s);
        v.tiempo = tiempo;
        if (TrajeItem.chapa(s) <= 0)
            v.brillo = 0.05f;
        return v;
    }

    /** Dónde está una pieza de camino, con el cuerpo mirando hacia +z y los pies en el origen. */
    static Vec3 sitio(Pieza p, float k, Modelo m) {
        Vec3 raiz = switch (p.miembro) {
            case CABEZA, CUERPO -> Vec3.ZERO;
            case BRAZO_D -> new Vec3(-0.35, 0.125, 0);
            case BRAZO_I -> new Vec3(0.35, 0.125, 0);
            case PIERNA_D -> new Vec3(-0.12, 0.75, 0);
            case PIERNA_I -> new Vec3(0.12, 0.75, 0);
        };
        Vec3 x = raiz.add(TrajeDibujo.centro(p)).add(TrajeDibujo.desvio(p, k, Puesto.PLATAFORMA, Vec3.ZERO));
        float t = TALLA * m.talla;
        return new Vec3(x.x * t, (1.501 - x.y) * t, -x.z * t);
    }
}
