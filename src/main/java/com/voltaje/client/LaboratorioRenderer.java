package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.genetica.GeneticaRegistro;
import com.voltaje.genetica.LaboratorioBlockEntity;
import com.voltaje.genetica.QuimeraEntity;
import com.voltaje.gigante.Gigante;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El laboratorio: las hélices girando en sus tubos, el líquido que sube, el anillo que repasa la cápsula y lo que crece dentro. */
public class LaboratorioRenderer implements BlockEntityRenderer<LaboratorioBlockEntity> {

    private static final PartialModel BASE = parte("base"), MEDIO = parte("medio"), ALTO = parte("alto"), HELICE = parte("helice"), ANILLO = parte("anillo"), CRISTAL = parte("cristal"), TUBO = parte("tubo"), LIQUIDO = parte("liquido");

    public LaboratorioRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** Para que se carguen los modelos al arrancar. */
    public static void preparar() {
    }

    private static PartialModel parte(String n) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/laboratorio_" + n));
    }

    @Override
    public void render(LaboratorioBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float t = be.ticks + pt, nivel = Mth.lerp(pt, be.nivelAntes, be.nivel), tapa = Mth.lerp(pt, be.tapaAntes, be.tapa);
        tapa = tapa * tapa * (3 - 2 * tapa);
        var frente = be.getBlockState().getValue(Gigante.FRENTE);
        int fuera = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(frente, 2));
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-frente.toYRot()));
        poner(BASE, ms, buffer, Sheets.cutoutBlockSheet(), fuera);
        subido(MEDIO, 12, ms, buffer, Sheets.cutoutBlockSheet(), fuera);
        subido(ALTO, 24, ms, buffer, Sheets.cutoutBlockSheet(), fuera);
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            ms.translate(s * 17 / 16f, 12 / 16f, -17 / 16f);
            ms.mulPose(Axis.YP.rotationDegrees(t * (nivel > 0.05f ? 5 : 1.2f) * s));
            poner(HELICE, ms, buffer, Sheets.cutoutBlockSheet(), LightTexture.FULL_BRIGHT);
            ms.popPose();
        }
        // el anillo baja y sube mirándolo todo; parado, se queda arriba. Al abrirse, el cristal sube con él
        float alto = nivel > 0.05f ? 28 - 15 * Mth.cos(t * 0.045f) : 43;
        ms.pushPose();
        ms.translate(0, Mth.lerp(tapa, alto, 46) / 16f, 0);
        ms.mulPose(Axis.YP.rotationDegrees(t * (nivel > 0.05f ? 3 : 0)));
        poner(ANILLO, ms, buffer, Sheets.cutoutBlockSheet(), nivel > 0.05f ? LightTexture.FULL_BRIGHT : fuera);
        ms.popPose();
        if (be.cuerpo() != null && be.gen() != null && (be.creciendo() || be.abierto()) && be.getLevel() != null) {
            QuimeraEntity q = be.dentro;
            if (q == null || q.level() != be.getLevel())
                q = be.dentro = GeneticaRegistro.QUIMERA.get().create(be.getLevel());
            if (q != null) {
                if (q.tipoCuerpo() != be.cuerpo() || q.tipoGen() != be.gen() || q.montura() != be.montura())
                    q.mezclar(be.cuerpo(), be.gen(), be.montura());
                float crece = 0.12f + 0.88f * be.hecho(), k = Math.min(1, Math.min(1.25f / q.getBbWidth(), 2.1f / q.getBbHeight())) * crece;
                q.tickCount = be.ticks;
                q.yBodyRot = q.yBodyRotO = q.yHeadRot = q.yHeadRotO = be.creciendo() ? t * 1.1f % 360 : 0;
                q.alas = q.alasAntes = nivel * 0.45f;
                ms.pushPose();
                // flota en medio del líquido
                ms.translate(0, (9 + (be.creciendo() ? 18 * (1 - crece) + 2 + Mth.sin(t * 0.06f) * 1.2f : 0)) / 16f, 0);
                ms.scale(k, k, k);
                Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(q).render(q, 0, 0, ms, buffer, LightTexture.pack(15, LightTexture.sky(fuera)));
                ms.popPose();
            }
        }
        if (nivel > 0.01f) {
            ms.pushPose();
            ms.translate(0, 8.7f / 16, 0);
            ms.scale(1, nivel * 40 / 16f, 1);
            poner(LIQUIDO, ms, buffer, Vidrio.CRISTAL, LightTexture.FULL_BRIGHT);
            ms.popPose();
        }
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            ms.translate(s * 17 / 16f, 12 / 16f, -17 / 16f);
            poner(TUBO, ms, buffer, Vidrio.CRISTAL, fuera);
            ms.popPose();
        }
        // el cristal se guarda en la tapa: se encoge hacia arriba
        if (tapa < 0.97f) {
            ms.pushPose();
            ms.translate(0, 49.6f / 16, 0);
            ms.scale(1, 1 - tapa, 1);
            ms.translate(0, -49.6f / 16, 0);
            subido(CRISTAL, 12, ms, buffer, Vidrio.CRISTAL, fuera);
            ms.popPose();
        }
        ms.popPose();
    }

    /** Una pieza que no cabe entera en los límites de un modelo: está hecha más abajo, y aquí se sube a su sitio. */
    private static void subido(PartialModel p, int pixeles, PoseStack ms, MultiBufferSource buffer, RenderType tipo, int luz) {
        ms.pushPose();
        ms.translate(0, pixeles / 16f, 0);
        poner(p, ms, buffer, tipo, luz);
        ms.popPose();
    }

    /** Una pieza con el centro de su base (8, -8, 8) aquí. */
    private static void poner(PartialModel p, PoseStack ms, MultiBufferSource buffer, RenderType tipo, int luz) {
        ms.pushPose();
        ms.translate(-0.5, 0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(tipo), null, p.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LaboratorioBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 3, 0);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
