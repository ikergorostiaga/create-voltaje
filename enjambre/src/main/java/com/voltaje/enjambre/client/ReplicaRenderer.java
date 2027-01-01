package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.enjambre.ser.ReplicaEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

/** Un cuerpo de nanites que no es de ningún jugador. */
public class ReplicaRenderer extends LivingEntityRenderer<ReplicaEntity, PlayerModel<ReplicaEntity>> {

    public ReplicaRenderer(EntityRendererProvider.Context c) {
        super(c, new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false) {
            @Override
            public void setupAnim(ReplicaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
                super.setupAnim(e, paso, fuerza, edad, giro, inclina);
                Posturas.poner(this, e, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            }
        }, 0.5f);
        addLayer(new CuerpoCapa<>(this));
    }

    @Override
    public void render(ReplicaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        model.setAllVisible(false);
        super.render(e, yaw, pt, ms, b, luz);
        EfectosCliente.replica(ms, b, e, pt);
    }

    @Override
    protected void scale(ReplicaEntity e, PoseStack ms, float pt) {
        float t = 0.9375f * e.cuerpo.talla();
        ms.scale(t, t, t);
    }

    @Override
    protected boolean shouldShowName(ReplicaEntity e) {
        return super.shouldShowName(e) && (e.shouldShowName() || e == entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    public ResourceLocation getTextureLocation(ReplicaEntity e) {
        return Celulas.TEXTURA;
    }
}
