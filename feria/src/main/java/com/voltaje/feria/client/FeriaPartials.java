package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.feria.VoltajeFeria;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Los modelos sueltos que se dibujan aparte de su bloque: los vagones, las cabinas, la estación... */
public final class FeriaPartials {

    public static final PartialModel VAGON = parte("vagon"), MORRO = parte("vagon_morro"), BARRA = parte("vagon_barra"), ANDEN = parte("estacion_anden"), ARCO = parte("estacion_arco"), TEJADO = parte("estacion_tejado"), CARTEL = parte("estacion_cartel"),
            CABINA = parte("noria_cabina"), CUBO = parte("noria_cubo"), COCHE = parte("coche_choque"), VOLANTE = parte("coche_volante"), PERTIGA = parte("coche_pertiga"), TOLDO = parte("taquilla_toldo"),
            NUBE = parte("algodon_nube"), TORRE = parte("martillo_torre"), CABEZA = parte("martillo_cabeza"), PIEZA = parte("martillo_pieza"), MAZO = parte("martillo_mazo"), GLOBO = parte("globo_3d"),
            CHASIS = parte("bolido_chasis"), MORRO_BOLIDO = parte("bolido_morro"), ALERON = parte("bolido_aleron"), RUEDA = parte("bolido_rueda"), CASCO = parte("bolido_casco"), META_PILAR = parte("meta_pilar"),
            META_VIGA = parte("meta_viga"), META_PANTALLA = parte("meta_pantalla"), META_FOCO = parte("meta_foco"), META_FOCO_SI = parte("meta_foco_si"), TALLER_HOMBRO = parte("taller_hombro"), TALLER_BRAZO = parte("taller_brazo"),
            TALLER_ANTEBRAZO = parte("taller_antebrazo"), TALLER_PINZA = parte("taller_pinza");

    private FeriaPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeFeria.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }

    static void poner(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        dibujar(p, ms, b, Sheets.cutoutBlockSheet(), luz, 0xFFFFFF);
    }

    /** Teñido de ese color donde el modelo deja (las caras con tintindex). */
    static void tinte(PartialModel p, PoseStack ms, MultiBufferSource b, int luz, int color) {
        dibujar(p, ms, b, Sheets.cutoutBlockSheet(), luz, color);
    }

    static void dibujar(PartialModel p, PoseStack ms, MultiBufferSource b, RenderType tipo, int luz, int color) {
        ms.pushPose();
        ms.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(tipo), null, p.get(), (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, luz,
                OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    /** El color de un tinte, un poco más vivo que el de la lana. */
    static int tinte(int id) {
        return net.minecraft.world.item.DyeColor.byId(id).getTextureDiffuseColor() & 0xFFFFFF;
    }
}
