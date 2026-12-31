package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cocina.VoltajeCocina;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.NeoForgeMod;

/** Las alas de pollo que le salen en la espalda a quien se come las Alitas voladoras. Son las de la gallina, a lo grande. */
public class AlitasCapa extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation GALLINA = ResourceLocation.withDefaultNamespace("textures/entity/chicken.png"), ALITAS = VoltajeCocina.rl("alitas");
    private final ModelPart ala;

    public AlitasCapa(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> padre) {
        super(padre);
        MeshDefinition m = new MeshDefinition();
        m.getRoot().addOrReplaceChild("ala", CubeListBuilder.create().texOffs(24, 13).addBox(-0.5f, -1, 0, 1, 4, 6), PartPose.ZERO);
        ala = LayerDefinition.create(m, 64, 32).bakeRoot().getChild("ala");
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource b, int luz, AbstractClientPlayer p, float anda, float cuanto, float pt, float edad, float giro, float cabeceo) {
        // los efectos de los demás no se saben, pero lo que cambian sí
        var vuelo = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (vuelo == null || !vuelo.hasModifier(ALITAS) || p.isInvisible())
            return;
        boolean vuela = !p.onGround();
        float bate = vuela ? 8 + 42 * Mth.sin(edad * 1.35f) : 38 + 5 * Mth.sin(edad * 0.12f), atras = vuela ? 18 : 42;
        for (int l = -1; l <= 1; l += 2) {
            ms.pushPose();
            getParentModel().body.translateAndRotate(ms);
            ms.translate(l * 1.6 / 16, 3 / 16.0, 2.4 / 16);
            ms.mulPose(Axis.ZP.rotationDegrees(l * bate));
            ms.mulPose(Axis.YP.rotationDegrees(l * (90 - atras)));
            ms.scale(2.1f, 2.1f, 2.1f);
            ala.render(ms, b.getBuffer(RenderType.entityCutoutNoCull(GALLINA)), luz, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
    }
}
