package com.voltaje.cocina.client;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.carta.Plato;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Los modelos sueltos que se dibujan aparte de su bloque: la sartén, la olla, la comida sin plato, los brazos y los robots. */
public final class CocinaPartials {

    public static final PartialModel SARTEN = parte("util_sarten"), OLLA = parte("util_olla"), CESTA = parte("freidora_cesta"), CALDO = parte("caldo"), MESA_NUMERO = parte("mesa_numero"),
            HOMBRO = parte("chef_hombro"), BRAZO = parte("chef_brazo"), ANTEBRAZO = parte("chef_antebrazo"), CUCHILLO = parte("chef_cuchillo"), ESPATULA = parte("chef_espatula"), CABEZA = parte("chef_cabeza"),
            CAMARERO = parte("camarero_cuerpo"), CAMARERO_CABEZA = parte("camarero_cabeza"), CAMARERO_RUEDA = parte("camarero_rueda");
    public static final PartialModel[] CARAS = { parte("camarero_cara_0"), parte("camarero_cara_1"), parte("camarero_cara_2"), parte("camarero_cara_3"), parte("camarero_cara_4") };
    /** La comida de cada plato, sin el plato debajo. */
    public static final Map<Plato, PartialModel> COMIDA = new EnumMap<>(Plato.class);

    static {
        for (Plato p : Plato.TODOS)
            COMIDA.put(p, parte("comida_" + p.id));
    }

    private CocinaPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeCocina.rl("block/" + nombre));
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

    static int tinte(int id) {
        return net.minecraft.world.item.DyeColor.byId(id).getTextureDiffuseColor() & 0xFFFFFF;
    }

    /** Un plato hecho (o uno vacío), apoyado en el origen. */
    static void plato(ItemStack s, PoseStack ms, MultiBufferSource b, int luz, float k) {
        if (s.isEmpty())
            return;
        ms.pushPose();
        ms.scale(k, k, k);
        ms.translate(0, 0.5, 0);
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(s, ItemDisplayContext.NONE, luz, OverlayTexture.NO_OVERLAY, ms, b, mc.level, 0);
        ms.popPose();
    }

    /** Un objeto cualquiera tumbado en el origen. */
    static void tumbado(ItemStack s, PoseStack ms, MultiBufferSource b, int luz, float k, float giro) {
        if (s.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        ms.pushPose();
        ms.mulPose(com.mojang.math.Axis.YP.rotationDegrees(giro));
        if (!mc.getItemRenderer().getModel(s, mc.level, null, 0).isGui3d())
            ms.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
        else
            ms.translate(0, k * 0.25, 0);
        ms.scale(k, k, k);
        mc.getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, ms, b, mc.level, 0);
        ms.popPose();
    }

    /** Un rectángulo de color liso en el plano xy, encendido. */
    static void cuadro(PoseStack ms, MultiBufferSource b, float x0, float y0, float x1, float y1, float z, int color) {
        VertexConsumer vc = b.getBuffer(RenderType.debugQuads());
        var m = ms.last().pose();
        vc.addVertex(m, x0, y0, z).setColor(color);
        vc.addVertex(m, x1, y0, z).setColor(color);
        vc.addVertex(m, x1, y1, z).setColor(color);
        vc.addVertex(m, x0, y1, z).setColor(color);
    }

    /** Un trozo de anillo en el plano xy, empezando por arriba y en el sentido del reloj. */
    static void anillo(PoseStack ms, MultiBufferSource b, float r0, float r1, float z, float cuanto, int color) {
        VertexConsumer vc = b.getBuffer(RenderType.debugQuads());
        var m = ms.last().pose();
        int n = Math.round(28 * Math.clamp(cuanto, 0, 1));
        for (int i = 0; i < n; i++) {
            float a = (float) (i * Math.PI / 14), c = (float) ((i + 1) * Math.PI / 14), sa = (float) Math.sin(a), ca = (float) Math.cos(a), sc = (float) Math.sin(c), cc = (float) Math.cos(c);
            vc.addVertex(m, sa * r0, ca * r0, z).setColor(color);
            vc.addVertex(m, sa * r1, ca * r1, z).setColor(color);
            vc.addVertex(m, sc * r1, cc * r1, z).setColor(color);
            vc.addVertex(m, sc * r0, cc * r0, z).setColor(color);
        }
    }
}
