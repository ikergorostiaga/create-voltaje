package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.client.Vidrio;
import com.voltaje.gigante.Gigante;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.jurasico.laboratorio.IncubadoraBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** La mesa de los huevos: tres nidos con su lámpara, el brazo que los va girando y los huevos que se mueven cuando les falta poco. */
public class IncubadoraRenderer implements BlockEntityRenderer<IncubadoraBlockEntity> {

    /** Dónde está cada nido, en píxeles desde el centro (como en arte_jurasico.py). */
    private static final float[][] NIDOS = { { -12.4f, 5 }, { 0, 12 }, { 12.4f, 5 } };

    public IncubadoraRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(IncubadoraBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        var st = be.getBlockState();
        boolean anda = st.getValue(MaquinaGranjaBlock.ACTIVA);
        var frente = st.getValue(Gigante.FRENTE);
        float t = be.ticks + pt, calor = be.calor() / 100f;
        int fuera = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(frente, 2).above());
        int dentro = LightTexture.pack(Math.max(LightTexture.block(fuera), (int) (4 + 11 * calor)), LightTexture.sky(fuera));
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-frente.toYRot()));
        JurasicoPartials.poner(JurasicoPartials.INCUBADORA, 0, 0, 0, ms, b, dentro);
        JurasicoPartials.poner(JurasicoPartials.INCUBADORA_ALTA, 0, 12, 0, ms, b, fuera);
        // las lámparas: de rojo apagado a naranja vivo
        int r = (int) Mth.lerp(calor, 70, 255), g = (int) Mth.lerp(calor, 26, 170), a = (int) Mth.lerp(calor, 18, 70);
        JurasicoPartials.poner(JurasicoPartials.CALOR, 0, 12, 0, ms, b, Sheets.cutoutBlockSheet(), LightTexture.FULL_BRIGHT, r << 16 | g << 8 | a);

        for (int i = 0; i < IncubadoraBlockEntity.NIDOS; i++) {
            ItemStack s = be.visto(i);
            if (s.isEmpty())
                continue;
            float h = be.hecho(i), late = h > 0.75f ? Math.max(0, Mth.sin(t * 0.09f + i * 2)) * Mth.sin(t * 1.7f) * (h - 0.75f) * 40 : 0;
            ms.pushPose();
            ms.translate(NIDOS[i][0] / 16, 18.4f / 16, NIDOS[i][1] / 16);
            ms.mulPose(Axis.YP.rotationDegrees(i * 70 + 25));
            ms.mulPose(Axis.ZP.rotationDegrees(8 + late));
            ms.scale(0.62f, 0.62f, 0.62f);
            ms.translate(0, 0.42f, 0);
            Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.NONE, dentro, OverlayTexture.NO_OVERLAY, ms, b, be.getLevel(), i);
            ms.popPose();
        }
        brazo(be, t, anda, ms, b, dentro);
        JurasicoPartials.poner(JurasicoPartials.CRISTAL, 0, 12, 0, ms, b, Vidrio.CRISTAL, fuera, 0xFFFFFF);
        ms.popPose();
    }

    /** Visita un nido cada cuatro segundos: gira, se estira hacia él, le da una vuelta al huevo y se recoge. */
    private static void brazo(IncubadoraBlockEntity be, float t, boolean anda, PoseStack ms, MultiBufferSource b, int luz) {
        float zc = -3, ciclo = t / 80;
        int n = Mth.floor(ciclo) % 3, sig = (n + 1) % 3;
        float x = ciclo - Mth.floor(ciclo), hacia = anda ? Mth.lerp(suave((x - 0.7f) / 0.3f), angulo(n, zc), angulo(sig, zc)) : 0, estira = anda ? suave(Math.min(x / 0.2f, (0.7f - x) / 0.2f)) : 0;
        ms.pushPose();
        ms.translate(0, 16.5f / 16, zc / 16);
        ms.mulPose(Axis.YP.rotationDegrees(hacia));
        JurasicoPartials.poner(JurasicoPartials.PIE, 0, 0, 0, ms, b, luz);
        ms.translate(0, 6f / 16, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-12 + 46 * estira));
        JurasicoPartials.poner(JurasicoPartials.BRAZO_INC, 0, 0, 0, ms, b, luz);
        ms.translate(0, 9.3f / 16, 0);
        ms.mulPose(Axis.XP.rotationDegrees(122 - 20 * estira));
        ms.mulPose(Axis.YP.rotationDegrees(estira > 0.95f ? t * 6 : 0));
        JurasicoPartials.poner(JurasicoPartials.MANO, 0, 0, 0, ms, b, luz);
        ms.popPose();
    }

    private static float angulo(int nido, float zc) {
        return (float) Math.toDegrees(Math.atan2(NIDOS[nido][0], NIDOS[nido][1] - zc));
    }

    private static float suave(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    @Override
    public AABB getRenderBoundingBox(IncubadoraBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 2, 0);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
