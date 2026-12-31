package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.planeta.VoltajePlaneta;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Los modelos sueltos que se dibujan a mano: las piezas que se mueven en las máquinas y la sonda. */
public final class PlanetaPartials {

    public static final PartialModel ANTENA = parte("estacion_antena"), VELETA = parte("estacion_veleta"), BALIZA = parte("estacion_baliza"), TAMBOR = parte("sismografo_tambor"), AGUJA = parte("sismografo_aguja"),
            ARO_GRANDE = parte("estabilizador_aro_grande"), ARO_MEDIO = parte("estabilizador_aro_medio"), ARO_CHICO = parte("estabilizador_aro_chico"), NUCLEO = parte("estabilizador_nucleo"),
            CORONA = parte("generador_corona"), PUNTA = parte("generador_punta"), SONDA = parte("sonda_tornados");
    /** El Centro de la Tierra: la Tuneladora por piezas, y las púas que salen del suelo. */
    public static final PartialModel TUNELADORA = parte("tuneladora"), TUNELADORA_CRISTAL = parte("tuneladora_cristal"), BROCA = parte("tuneladora_broca"), BROCA_CARBONADO = parte("tuneladora_broca_carbonado"),
            ESLABON = parte("tuneladora_eslabon"), RUEDA = parte("tuneladora_rueda");
    public static final PartialModel[] PUAS = { parte("pua_rosa"), parte("pua_azul"), parte("pua_verde"), parte("pua_ambar"), parte("pua_roca") };

    private PlanetaPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajePlaneta.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }

    /** Una pieza con el centro de su base (8, 0, 8) en el origen. */
    static void poner(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        poner(p, ms, b, luz, 8, 0, 8);
    }

    /** Una pieza con el centro de su bloque en el origen. */
    static void centrada(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        poner(p, ms, b, luz, 8, 8, 8);
    }

    /** Lo mismo para los cristales: se ve lo que hay detrás. */
    static void cristal(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(Luz.CRISTAL), null, p.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    /** Una pieza con ese punto suyo, en píxeles, en el origen. */
    static void poner(PartialModel p, PoseStack ms, MultiBufferSource b, int luz, float x, float y, float z) {
        ms.pushPose();
        ms.translate(-x / 16, -y / 16, -z / 16);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(Sheets.cutoutBlockSheet()), null, p.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }
}
