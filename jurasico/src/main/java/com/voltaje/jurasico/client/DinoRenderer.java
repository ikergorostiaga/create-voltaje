package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.jurasico.VoltajeJurasico;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.dino.Especie;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Uno por especie: la piel de su color, los ojos que brillan y, dormido, tumbado de lado. */
public class DinoRenderer extends MobRenderer<DinoEntity, DinoModel> {

    private final Especie especie;
    private final ResourceLocation[] pieles = new ResourceLocation[3];

    public DinoRenderer(EntityRendererProvider.Context c, Especie e) {
        super(c, new DinoModel(c.bakeLayer(capa(e)), e), e.ancho * 0.5f);
        especie = e;
        for (int i = 0; i < 3; i++)
            pieles[i] = VoltajeJurasico.rl("textures/entity/" + e.id + "_" + i + ".png");
        RenderType brillo = RenderType.eyes(VoltajeJurasico.rl("textures/entity/" + e.id + "_brillo.png"));
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return brillo;
            }

            @Override
            public void render(PoseStack ms, MultiBufferSource b, int luz, DinoEntity d, float a, float q, float pt, float t, float y, float p) {
                if (!d.dormido() && !d.isInvisible())
                    super.render(ms, b, luz, d, a, q, pt, t, y, p);
            }
        });
    }

    public static ModelLayerLocation capa(Especie e) {
        return new ModelLayerLocation(VoltajeJurasico.rl(e.id), "main");
    }

    static LayerDefinition malla(Especie e) {
        return switch (e) {
            case TREX -> MallasDino.trex();
            case RAPTOR -> MallasDino.raptor();
            case DILOFOSAURIO -> MallasDino.dilofosaurio();
            case TRICERATOPS -> MallasDino.triceratops();
            case ESTEGOSAURIO -> MallasDino.estegosaurio();
            case ANQUILOSAURIO -> MallasDino.anquilosaurio();
            case BRAQUIOSAURIO -> MallasDino.braquiosaurio();
            case PTERANODON -> MallasDino.pteranodon();
            case MOSASAURIO -> MallasDino.mosasaurio();
        };
    }

    @Override
    public ResourceLocation getTextureLocation(DinoEntity d) {
        return pieles[Mth.clamp(d.tono(), 0, 2)];
    }

    @Override
    protected void scale(DinoEntity d, PoseStack ms, float pt) {
        float k = especie.escala * d.getAgeScale();
        ms.scale(k, k, k);
    }

    @Override
    protected float getShadowRadius(DinoEntity d) {
        return especie.ancho * 0.5f * d.getAgeScale();
    }

    @Override
    protected void setupRotations(DinoEntity d, PoseStack ms, float t, float yaw, float pt, float escala) {
        super.setupRotations(d, ms, t, yaw, pt, escala);
        float s = Mth.lerp(pt, d.sueloAntes, d.suelo), k = d.getAgeScale();
        if (s > 0) {
            s = s * s * (3 - 2 * s);
            ms.translate(0, especie.ancho * 0.36f * k * s, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(80 * s));
            ms.translate(0, -especie.alto * 0.25f * k * s, 0);
        }
        float x = d.inclinado(pt);
        if (x != 0) {
            float c = especie.alto * 0.5f * k;
            ms.translate(0, c, 0);
            ms.mulPose(Axis.XP.rotationDegrees(-x));
            ms.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(pt, d.giroAntes, d.giro) * 0.6f));
            ms.translate(0, -c, 0);
        }
    }

    @Override
    protected float getFlipDegrees(DinoEntity d) {
        return 90;
    }
}
