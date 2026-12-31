package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.infeccion.VoltajeInfeccion;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Los modelos sueltos que se dibujan a mano: las piezas que se mueven en las máquinas de la cura. Todos tienen el centro de su base en (8, 0, 8). */
public final class InfeccionPartials {

    public static final PartialModel VIRUS = parte("virus"), ROTOR = parte("centrifugadora_rotor"), TAPA = parte("centrifugadora_tapa"), LIQUIDO = parte("biorreactor_liquido"), ASPAS = parte("biorreactor_aspas"),
            VASO = parte("biorreactor_cristal"), CABEZAL = parte("difusor_cabezal"), DINTEL = parte("arco_dintel");

    private InfeccionPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeInfeccion.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }

    static void poner(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        dibujar(p, ms, b, Sheets.cutoutBlockSheet(), luz, 1, 1, 1);
    }

    /** Los cristales: se ve lo que hay detrás. */
    static void cristal(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        dibujar(p, ms, b, Luz.CRISTAL, luz, 1, 1, 1);
    }

    /** Con ese tipo de dibujo, y teñido donde el modelo deja (las caras con tintindex). */
    static void dibujar(PartialModel p, PoseStack ms, MultiBufferSource b, RenderType tipo, int luz, float r, float g, float a) {
        ms.pushPose();
        ms.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(tipo), null, p.get(), r, g, a, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    /** Un virus de ese color, con su centro en el origen. */
    static void virus(PoseStack ms, MultiBufferSource b, int color, float talla) {
        ms.pushPose();
        ms.scale(talla, talla, talla);
        dibujar(VIRUS, ms, b, Sheets.cutoutBlockSheet(), 0xF000F0, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f);
        ms.popPose();
    }
}
