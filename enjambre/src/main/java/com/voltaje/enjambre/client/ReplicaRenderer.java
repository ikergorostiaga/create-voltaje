package com.voltaje.enjambre.client;

import com.voltaje.enjambre.ser.Forma;
import com.voltaje.enjambre.ser.Cuerpo;
import net.minecraft.util.Mth;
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
        Cuerpo c = e.cuerpo;
        Forma f = c.forma(e.level());
        float k = Mth.lerp(pt, c.charcoAntes, c.charco);
        if (k > 0.02f)
            JugadorCliente.charco(e, c, ms, b, luz, pt, k);
        if (c.nucleo > 0)
            CuerpoDibujo.nucleo(ms, b, luz, CuerpoDibujo.Vista.de(c, e, pt), (e.tickCount + pt) * 0.04f, 0);
        else if (k < 0.98f && (f == null || !Disfraz.dibujar(e, c, f, ms, b, luz, pt))) {
            ms.pushPose();
            if (k > 0.02f)
                ms.scale(1 + 0.35f * k, 1 - 0.97f * k, 1 + 0.35f * k);
            super.render(e, yaw, pt, ms, b, luz);
            ms.popPose();
        }
        EfectosCliente.replica(ms, b, e, pt);
    }

    @Override
    protected void scale(ReplicaEntity e, PoseStack ms, float pt) {
        float g = net.minecraft.util.Mth.lerp(pt, e.cuerpo.giganteAntes, e.cuerpo.gigante), t = 0.9375f * (e.cuerpo.titan || g > 0 ? net.minecraft.util.Mth.lerp(g * g * (3 - 2 * g), 1, com.voltaje.enjambre.ser.Titan.TALLA) : e.cuerpo.talla());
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
