package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.jurasico.VoltajeJurasico;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Los modelos sueltos que se dibujan a mano: las piezas que se mueven en las máquinas y la puerta entera. */
public final class JurasicoPartials {

    public static final PartialModel CARRO = parte("limpiadora_carro"), BRAZO = parte("limpiadora_brazo"), HELICE = parte("secuenciador_helice"), TUBO = parte("secuenciador_tubo"),
            INCUBADORA = parte("incubadora_base"), INCUBADORA_ALTA = parte("incubadora_alta"), CALOR = parte("incubadora_calor"), CRISTAL = parte("incubadora_cristal"), PIE = parte("incubadora_pie"),
            BRAZO_INC = parte("incubadora_brazo"), MANO = parte("incubadora_mano"), TORRE = parte("puerta_torre"), ANTORCHA = parte("puerta_antorcha"), TORRE_ALTA = parte("puerta_torre_alta"),
            FUEGO = parte("puerta_fuego"), HOJA_0 = parte("puerta_hoja_0"), HOJA_1 = parte("puerta_hoja_1"), HOJA_2 = parte("puerta_hoja_2"), TIRADOR = parte("puerta_tirador"), DINTEL = parte("puerta_dintel"),
            CARTEL = parte("puerta_cartel"), CARTEL_FIN = parte("puerta_cartel_fin"), CALAVERA = parte("puerta_calavera"), DARDO = parte("dardo_vuelo");

    private JurasicoPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeJurasico.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }

    /** Una pieza con el centro de su base en ese punto, en píxeles. */
    static void poner(PartialModel p, float x, float y, float z, PoseStack ms, MultiBufferSource b, int luz) {
        poner(p, x, y, z, ms, b, Sheets.cutoutBlockSheet(), luz, 0xFFFFFF);
    }

    static void poner(PartialModel p, float x, float y, float z, PoseStack ms, MultiBufferSource b, RenderType tipo, int luz, int color) {
        ms.pushPose();
        ms.translate(x / 16 - 0.5, y / 16 + 0.5, z / 16 - 0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(tipo), null, p.get(), (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f,
                luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }
}
