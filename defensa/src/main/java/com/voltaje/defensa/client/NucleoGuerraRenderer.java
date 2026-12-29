package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.guerra.ColorEquipo;
import com.voltaje.defensa.guerra.Guerra;
import com.voltaje.defensa.guerra.NucleoGuerraBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El núcleo de guerra: el cristal y las luces del color del equipo, su bandera, el aro que gira y, en la batalla, una corona con la
 * vida que le queda, la burbuja del escudo y una columna de luz para encontrarlo desde lejos.
 */
public class NucleoGuerraRenderer implements BlockEntityRenderer<NucleoGuerraBlockEntity> {

    private static final int TROZOS = 24;

    public NucleoGuerraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NucleoGuerraBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float t = be.tiempo(pt), golpe = Mth.clamp(1 - (t - be.dadoEn) / 9, 0, 1), vida = Mth.lerp(pt, be.vistaAntes, be.vista);
        int fase = be.getFase();
        boolean guerra = fase == Guerra.BATALLA, mal = guerra && vida < 0.3f;
        ColorEquipo c = be.getColor();
        // con poca vida las luces fallan; al darle, se ponen blancas
        float k = mal && Mth.sin(t * 0.9f) * Mth.sin(t * 0.37f) > 0.35f ? 0.35f : 1, blanco = be.enEscudo ? 0 : golpe * 0.8f;
        float r = Mth.lerp(blanco, c.r() * k, 1), g = Mth.lerp(blanco, c.g() * k, 1), b = Mth.lerp(blanco, c.b() * k, 1);
        int arriba = be.getLevel() == null ? light : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());

        Dibujo.tenido(DefensaPartials.NUCLEO_GUERRA_LUCES, ms, buffer, LightTexture.FULL_BRIGHT, r, g, b);
        float vel = guerra ? 7 : fase == Guerra.PREPARA ? 4 : 1.4f, sube = Mth.sin(t * 0.07f) * 0.04f;
        ms.pushPose();
        ms.translate(0.5 + (golpe > 0 ? Mth.sin(t * 9) * 0.03 * golpe : 0), 1.5 + sube, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(t * vel % 360));
        ms.translate(-0.5, -0.5, -0.5);
        Dibujo.tenido(DefensaPartials.NUCLEO_GUERRA_CRISTAL, ms, buffer, LightTexture.FULL_BRIGHT, r, g, b);
        ms.popPose();

        ms.pushPose();
        ms.translate(0.5, 1.55 - sube, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-t * vel * 0.6f % 360));
        float ladeo = guerra ? 9 : 3;
        ms.mulPose(Axis.XP.rotationDegrees(ladeo * Mth.sin(t * 0.05f)));
        ms.mulPose(Axis.ZP.rotationDegrees(ladeo * Mth.cos(t * 0.043f)));
        ms.translate(-0.5, -0.5, -0.5);
        Dibujo.modelo(DefensaPartials.NUCLEO_GUERRA_ARO, ms, buffer, arriba);
        ms.popPose();

        // la bandera del equipo, en una esquina
        ms.pushPose();
        ms.translate(0.1, 0.55, 0.1);
        Bandera.asta(ms, buffer, arriba, 2.7f);
        ms.translate(0, 2.65, 0);
        ms.mulPose(Axis.YP.rotationDegrees(215));
        Bandera.dibujar(ms, buffer, arriba, Bandera.EQUIPO, t, 1.35f, 0.9f, guerra ? 1 : 0.6f, 0xFF000000 | c.color);
        ms.popPose();

        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        var m = ms.last().pose();
        if (fase == Guerra.PREPARA || guerra) {
            corona(vc, ms, t, vida, c, mal);
            float a = 0.2f + 0.06f * Mth.sin(t * 0.2f);
            Dibujo.rayo(vc, m, new Vec3(0.5, 2.6, 0.5), new Vec3(0.5, 130, 0.5), 0.22f, c.r(), c.g(), c.b(), a);
            Dibujo.rayo(vc, m, new Vec3(0.5, 2.6, 0.5), new Vec3(0.5, 130, 0.5), 0.07f, 1, 1, 1, a * 1.5f);
        }
        // la burbuja: apenas se ve, y relumbra donde le dan
        float escudo = be.escudoParte();
        if (guerra && escudo > 0 || golpe > 0 && be.enEscudo) {
            float a = 0.05f + 0.05f * escudo + (be.enEscudo ? 0.4f * golpe : 0);
            Dibujo.esfera(vc, m, new Vec3(0.5, 1.3, 0.5), 1.75 + 0.08 * golpe, c.r() * 0.6f + 0.3f, c.g() * 0.6f + 0.35f, c.b() * 0.6f + 0.4f, a);
        }
    }

    /** Veinticuatro placas de luz alrededor: se apagan según pierde vida. */
    private static void corona(VertexConsumer vc, PoseStack ms, float t, float vida, ColorEquipo c, boolean mal) {
        ms.pushPose();
        ms.translate(0.5, 2.05, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(t * 0.8f % 360));
        for (int i = 0; i < TROZOS; i++) {
            float llena = Mth.clamp(vida * TROZOS - i, 0, 1), late = mal ? 0.6f + 0.4f * Mth.sin(t * 0.6f) : 1;
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(360f * i / TROZOS));
            var m = ms.last().pose();
            float r = mal ? 1 : c.r(), g = mal ? 0.25f : c.g(), b = mal ? 0.15f : c.b();
            Dibujo.caja(vc, m, -0.085, -0.07, 0.93, 0.085, 0.07, 0.96, r, g, b, 0.12f + 0.75f * llena * late);
            if (llena > 0)
                Dibujo.caja(vc, m, -0.05, -0.03, 0.965, 0.05, 0.03, 0.975, 1, 1, 1, 0.5f * llena * late);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(NucleoGuerraBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(NucleoGuerraBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2).expandTowards(0, 130, 0);
    }
}
