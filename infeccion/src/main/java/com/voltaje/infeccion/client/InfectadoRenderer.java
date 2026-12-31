package com.voltaje.infeccion.client;

import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.InfectadoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El infectado: gente corriente medio podrida, o tú mismo si te has convertido. Todos llevan el brazo mutado. */
public class InfectadoRenderer extends HumanoidMobRenderer<InfectadoEntity, PlayerModel<InfectadoEntity>> {

    private static final ResourceLocation[] PIELES = new ResourceLocation[5];
    private static final ResourceLocation OJO = VoltajeInfeccion.rl("textures/entity/infectado_brillo.png");

    static {
        for (int i = 0; i < 5; i++)
            PIELES[i] = VoltajeInfeccion.rl("textures/entity/infectado_" + i + ".png");
    }

    private final PlayerModel<InfectadoEntity> ancho, fino;

    public InfectadoRenderer(EntityRendererProvider.Context c) {
        super(c, new Modelo(c.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        ancho = model;
        fino = new Modelo(c.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new BroteCapa<>(this) {
            /** Los que eran jugadores llevan también las venas. A los que ya se están curando se les va quitando. */
            @Override
            protected float nivel(InfectadoEntity e) {
                return 92 * (1 - e.cura() / 130);
            }
        });
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack ms, MultiBufferSource b, int luz, InfectadoEntity e, float paso, float fuerza, float pt, float edad, float giro, float inclina) {
                if (!e.isInvisible() && e.jugador().isEmpty())
                    getParentModel().renderToBuffer(ms, b.getBuffer(RenderType.eyes(OJO)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
        });
    }

    private static PlayerSkin piel(UUID u) {
        var red = Minecraft.getInstance().getConnection();
        PlayerInfo i = red == null ? null : red.getPlayerInfo(u);
        return i == null ? DefaultPlayerSkin.get(u) : i.getSkin();
    }

    @Override
    public void render(InfectadoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        model = e.jugador().map(u -> piel(u).model() == PlayerSkin.Model.SLIM).orElse(false) ? fino : ancho;
        super.render(e, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(InfectadoEntity e) {
        return e.jugador().map(u -> piel(u).texture()).orElse(PIELES[Mth.clamp(e.variante(), 0, 4)]);
    }

    @Override
    protected void scale(InfectadoEntity e, PoseStack ms, float pt) {
        ms.scale(0.9375f, 0.9375f, 0.9375f);
    }

    /** Anda encorvado, a tirones, con el brazo malo colgando; al gritar se dobla hacia atrás. */
    private static class Modelo extends PlayerModel<InfectadoEntity> {

        Modelo(ModelPart raiz, boolean fino) {
            super(raiz, fino);
        }

        @Override
        public void setupAnim(InfectadoEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
            super.setupAnim(e, paso, fuerza, edad, giro, inclina);
            float pega = Mth.sin(attackTime * Mth.PI), s = e.getId() * 1.7f;
            body.xRot = 0.14f;
            head.z = -1.5f;
            head.y += 0.6f;
            head.zRot = Mth.sin(edad * 0.07f + s) * 0.16f;
            // un espasmo de vez en cuando
            float tic = Math.max(0, Mth.sin(edad * 0.21f + s) - 0.93f) * 9;
            head.zRot += Mth.sin(edad * 2.3f) * 0.25f * tic;
            boolean ataca = e.isAggressive();
            rightArm.xRot = ataca ? -1.35f - pega * 0.9f + Mth.sin(edad * 0.11f) * 0.08f : -0.15f + Mth.cos(paso * 0.66f + Mth.PI) * fuerza * 0.5f;
            leftArm.xRot = ataca ? -1.15f + Mth.sin(edad * 0.13f + 1) * 0.1f : -0.25f + Mth.cos(paso * 0.66f) * fuerza * 0.6f;
            rightArm.zRot = 0.12f + Mth.sin(edad * 0.09f + s) * 0.05f;
            leftArm.zRot = -0.08f;
            rightArm.yRot = ataca ? -0.1f : 0;
            leftArm.yRot = ataca ? 0.1f : 0;
            float g = e.grito() > 0 ? Mth.sin((InfectadoEntity.GRITA - e.grito() + edad - e.tickCount) / InfectadoEntity.GRITA * Mth.PI) : 0;
            if (g > 0) {
                body.xRot -= 0.35f * g;
                head.xRot = Mth.lerp(g, head.xRot, -0.75f);
                head.zRot += Mth.sin(edad * 2.6f) * 0.08f * g;
                rightArm.zRot += 1.0f * g;
                leftArm.zRot -= 1.0f * g;
                rightArm.xRot = Mth.lerp(g, rightArm.xRot, 0.35f);
                leftArm.xRot = Mth.lerp(g, leftArm.xRot, 0.35f);
            }
            hat.copyFrom(head);
            jacket.copyFrom(body);
            rightSleeve.copyFrom(rightArm);
            leftSleeve.copyFrom(leftArm);
        }
    }
}
