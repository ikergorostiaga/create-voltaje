package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.ReplicaEntity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

/** El cuerpo de nanites, en el sitio del de siempre. */
public class CuerpoCapa<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public CuerpoCapa(RenderLayerParent<T, M> padre) {
        super(padre);
    }

    static Cuerpo cuerpo(LivingEntity e) {
        return e instanceof ReplicaEntity r ? r.cuerpo : Cuerpo.alien(e);
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource b, int luz, T e, float anda, float cuanto, float pt, float edad, float giro, float cabeceo) {
        Cuerpo c = cuerpo(e);
        if (c == null || e.isInvisible())
            return;
        CuerpoDibujo.Vista v = PosturaCapa.de == e ? PosturaCapa.vista : CuerpoDibujo.Vista.de(c, e, pt);
        // el rojo de los golpes ya lo ponen las piezas al saltar: solo un poco
        CuerpoDibujo.dibujar(ms, b, luz, LivingEntityRenderer.getOverlayCoords(e, 0), getParentModel(), v);
        CuerpoDibujo.luces(ms, b, getParentModel(), v);
    }
}
