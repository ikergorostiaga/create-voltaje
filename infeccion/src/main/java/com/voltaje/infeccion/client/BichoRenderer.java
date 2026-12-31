package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Un infectado: su textura (una por color, si tiene varios) y, encima, lo que le brilla en la oscuridad. */
public class BichoRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {

    private final ResourceLocation[] texturas;
    private final RenderType[] brillos;
    private final float talla;

    public BichoRenderer(EntityRendererProvider.Context context, M modelo, float sombra, float talla, String... nombres) {
        super(context, modelo, sombra);
        this.talla = talla;
        texturas = new ResourceLocation[nombres.length];
        brillos = new RenderType[nombres.length];
        for (int i = 0; i < nombres.length; i++) {
            texturas[i] = VoltajeInfeccion.rl("textures/entity/" + nombres[i] + ".png");
            brillos[i] = RenderType.eyes(VoltajeInfeccion.rl("textures/entity/" + nombres[i] + "_brillo.png"));
        }
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack ms, MultiBufferSource b, int luz, T e, float paso, float fuerza, float pt, float edad, float giro, float inclina) {
                if (e.isInvisible())
                    return;
                VertexConsumer vc = b.getBuffer(brillos[cual(e)]);
                getParentModel().renderToBuffer(ms, vc, 0xF000F0, OverlayTexture.NO_OVERLAY);
            }
        });
    }

    /** Los más grandes están dibujados a escala: así sus píxeles no se ven enanos. */
    @Override
    protected void scale(T e, PoseStack ms, float pt) {
        ms.scale(talla, talla, talla);
    }

    protected int cual(T e) {
        return 0;
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return texturas[cual(e)];
    }
}
