package com.voltaje.cromo.client.ciber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;

/** Lo común a todo lo que vive en la red: se gira hacia donde mira, parpadea al recibir y se deshace en cubos al morir. */
public class BichoRenderer<T extends LivingEntity> extends EntityRenderer<T> {

    /** El dibujo de cada uno: ya girado (mira hacia +z) y con el origen en los pies. */
    public interface Dibujo<T> {
        void dibujar(T e, Forma f, float t, float pt);
    }

    private final Dibujo<T> dibujo;
    private final java.util.function.ToIntFunction<T> color;

    public BichoRenderer(EntityRendererProvider.Context ctx, Dibujo<T> dibujo, java.util.function.ToIntFunction<T> color, float sombra) {
        super(ctx);
        this.dibujo = dibujo;
        this.color = color;
        shadowRadius = sombra;
    }

    @Override
    public void render(T e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        float t = e.tickCount + pt, muere = e.deathTime > 0 ? Math.min(1, (e.deathTime + pt) / 12f) : 0;
        ms.pushPose();
        float k = e.getScale();
        ms.scale(k, k, k);
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)));
        Forma f = new Forma(ms, buffers, color.applyAsInt(e), e.hurtTime > 0 ? e.hurtTime / 10f : 0);
        if (e.tickCount < 8) {
            // aparece creciendo desde una línea
            float n = Mth.clamp((e.tickCount + pt) / 8, 0.02f, 1);
            ms.scale(n, 1 + (1 - n) * 0.8f, n);
        }
        if (muere > 0 && e.deathTime <= 14) {
            // se rompe en rodajas que se van a los lados
            float a = e.getBbHeight() / k;
            var r = net.minecraft.util.RandomSource.create(e.getId());
            for (int i = 0; i < 14; i++) {
                double x = (r.nextDouble() - 0.5) * (0.8 + muere * 2.4), y = r.nextDouble() * a + muere * r.nextDouble(), z = (r.nextDouble() - 0.5) * (0.8 + muere * 2.4), l = (0.28 - 0.26 * muere) * (0.5 + r.nextDouble());
                f.cubo(Forma.en(x, y, z, l, l, l), 0.012f);
            }
        } else
            dibujo.dibujar(e, f, t, pt);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffers, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
