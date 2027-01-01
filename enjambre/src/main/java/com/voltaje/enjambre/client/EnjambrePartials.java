package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.enjambre.VoltajeEnjambre;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Los modelos sueltos de la cápsula: el casco, la tapa arrancada y las luces. */
public final class EnjambrePartials {

    public static final PartialModel CASCO = parte("capsula_casco"), TAPA = parte("capsula_tapa"), LUCES = parte("capsula_luces");

    private EnjambrePartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeEnjambre.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }

    static void dibujar(PartialModel p, PoseStack ms, MultiBufferSource b, int luz, int color) {
        dibujar(p, ms, b, Sheets.cutoutBlockSheet(), luz, color);
    }

    static void dibujar(PartialModel p, PoseStack ms, MultiBufferSource b, RenderType tipo, int luz, int color) {
        ms.pushPose();
        ms.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(tipo), null, p.get(), (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, luz,
                OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }
}
