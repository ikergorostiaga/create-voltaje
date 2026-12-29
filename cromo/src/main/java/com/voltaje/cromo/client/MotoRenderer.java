package com.voltaje.cromo.client;

import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.clima.Ambiente;
import com.voltaje.cromo.moto.MotoEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;

/** La moto: el cuerpo con sus tiras de neón del color que lleve, la dirección con la rueda de delante, los faros y el muro de luz del turbo. */
public class MotoRenderer extends EntityRenderer<MotoEntity> {

    /** Lo que se echa hacia atrás la horquilla. */
    private static final float HORQUILLA = 22.5f;

    public MotoRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.7f;
    }

    @Override
    public void render(MotoEntity m, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        muro(m, pt, ms, buffers);
        boolean viva = m.encendida();
        boolean noche = !Ambiente.deDia(m.level()) || m.level().getMaxLocalRawBrightness(m.blockPosition().above()) < 9;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        MotoCliente.inclinar(m, pt, ms);
        dibujar(ms, buffers, luz, m.getColor(), viva ? 1 : m.getEnergia() > 0 ? 0.55f : 0.16f, m.rodado(pt), m.manillar(pt), viva ? m.turbo() ? 2 : 1 : 0, noche, m.tickCount + pt);
        ms.popPose();
        super.render(m, yaw, pt, ms, buffers, luz);
    }

    /** La moto, con el origen en el suelo y mirando hacia +z. marcha: 0 apagada, 1 encendida, 2 con el turbo. */
    private static void dibujar(PoseStack ms, MultiBufferSource buffers, int luz, DyeColor tinte, float brillo, float rodado, float manillar, int marcha, boolean noche, float t) {
        int color = MotoEntity.neon(tinte), pintura = MotoEntity.pintura(tinte);
        float pr = (pintura >> 16 & 255) / 255f, pg = (pintura >> 8 & 255) / 255f, pb = (pintura & 255) / 255f;
        float r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, b = (color & 255) / 255f;
        modelo(CromoPartials.MOTO, ms, buffers, luz, 1, 1, 1);
        modelo(CromoPartials.MOTO_PINTADA, ms, buffers, luz, pr, pg, pb);
        neon(CromoPartials.MOTO_NEON, ms, buffers, luz, r, g, b, brillo);
        // atrás
        ms.pushPose();
        ms.translate(0, MotoEntity.RADIO_RUEDA, MotoEntity.EJE_DETRAS);
        rueda(ms, buffers, luz, r, g, b, brillo, rodado);
        ms.popPose();
        // delante: la horquilla gira alrededor de su eje inclinado
        ms.pushPose();
        ms.translate(0, MotoEntity.RADIO_RUEDA, MotoEntity.EJE_DELANTE);
        ms.mulPose(Axis.XP.rotationDegrees(-HORQUILLA));
        ms.mulPose(Axis.YP.rotationDegrees(-manillar));
        modelo(CromoPartials.MOTO_HORQUILLA, ms, buffers, luz, 1, 1, 1);
        modelo(CromoPartials.MOTO_HORQUILLA_PINTADA, ms, buffers, luz, pr, pg, pb);
        neon(CromoPartials.MOTO_HORQUILLA_NEON, ms, buffers, luz, r, g, b, brillo);
        if (marcha > 0) {
            ms.pushPose();
            ms.translate(0, 0.59, 0.27);
            ms.mulPose(Axis.XP.rotationDegrees(HORQUILLA));
            LuzCromo.cruz(buffers.getBuffer(LuzCromo.BRILLO), ms.last().pose(), 0.3f, 0.5f + r * 0.5f, 0.5f + g * 0.5f, 0.5f + b * 0.5f, 0.55f);
            if (noche)
                faro(ms, buffers);
            ms.popPose();
        }
        ms.mulPose(Axis.XP.rotationDegrees(HORQUILLA));
        rueda(ms, buffers, luz, r, g, b, brillo, rodado);
        ms.popPose();
        if (marcha == 0)
            return;
        VertexConsumer vc = buffers.getBuffer(LuzCromo.BRILLO);
        // la luz de debajo, en el suelo, y las dos toberas de atrás
        Matrix4f p = ms.last().pose();
        float f = 0.30f + 0.04f * Mth.sin(t * 0.3f);
        plano(vc, p, 0.8f, 1.7f, 0.03f, r * f, g * f, b * f);
        for (int i = -1; i <= 1; i += 2) {
            ms.pushPose();
            ms.translate(0.19 * i, 0.575, -1.18);
            LuzCromo.cruz(vc, ms.last().pose(), marcha == 2 ? 0.42f + 0.08f * Mth.sin(t * 2.3f + i) : 0.16f, r, g, b, 0.9f);
            ms.popPose();
        }
    }

    /** Un resplandor tumbado en el suelo. */
    private static void plano(VertexConsumer vc, Matrix4f m, float x, float z, float y, float r, float g, float b) {
        for (int k = 0; k < 4; k++) {
            float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
            vc.addVertex(m, u * x, y, v * z).setUv((u + 1) / 2, (v + 1) / 2).setColor(r, g, b, 1f);
        }
    }

    private static void rueda(PoseStack ms, MultiBufferSource buffers, int luz, float r, float g, float b, float brillo, float rodado) {
        ms.pushPose();
        ms.mulPose(Axis.XP.rotationDegrees(rodado));
        modelo(CromoPartials.MOTO_RUEDA, ms, buffers, luz, 1, 1, 1);
        neon(CromoPartials.MOTO_RUEDA_NEON, ms, buffers, luz, r, g, b, brillo);
        ms.popPose();
    }

    /** Las piezas de neón: su textura es blanca y aquí toman el color. Sin batería quedan apagadas. */
    private static void neon(PartialModel p, PoseStack ms, MultiBufferSource buffers, int luz, float r, float g, float b, float brillo) {
        float k = brillo >= 1 ? 1 : 0.25f + 0.75f * brillo;
        modelo(p, ms, buffers, brillo > 0.3f ? LightTexture.FULL_BRIGHT : luz, r * k, g * k, b * k);
    }

    private static void modelo(PartialModel p, PoseStack ms, MultiBufferSource buffers, int luz, float r, float g, float b) {
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, p.get(), r, g, b, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    private static void faro(PoseStack ms, MultiBufferSource buffers) {
        VertexConsumer vc = buffers.getBuffer(LuzCromo.BRILLO);
        Matrix4f m = ms.last().pose();
        for (int i = 1; i <= 10; i++) {
            float z = i * 0.6f, t = 0.2f + i * 0.14f, a = 0.16f * (1 - i / 11f);
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, u * t * 1.3f, v * t - i * 0.05f, z).setUv((u + 1) / 2, (v + 1) / 2).setColor(a * 0.9f, a * 0.97f, a, 1);
            }
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, u * t * 1.3f, -i * 0.05f, z + v * t).setUv((u + 1) / 2, (v + 1) / 2).setColor(a * 0.9f, a * 0.97f, a, 1);
            }
        }
    }

    /** El muro de luz: una lámina del color de la moto con los bordes blancos, que se va gastando por abajo y por detrás. */
    private static void muro(MotoEntity m, float pt, PoseStack ms, MultiBufferSource buffers) {
        List<MotoEntity.Punto> l = m.getEstela();
        if (l.size() < 2)
            return;
        Vec3 o = m.getPosition(pt);
        int c = m.luces();
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        Matrix4f p = ms.last().pose();
        VertexConsumer lamina = buffers.getBuffer(RenderType.debugQuads());
        for (int i = 1; i < l.size(); i++)
            if (l.get(i).unido()) {
                MotoEntity.Punto a = l.get(i - 1), q = l.get(i);
                float fa = fuerza(m, a, pt), fq = fuerza(m, q, pt);
                float ha = MotoEntity.ALTO_ESTELA * alto(fa), hq = MotoEntity.ALTO_ESTELA * alto(fq);
                cara(lamina, p, o, a, q, 0, ha, 0, hq, r * 0.75f, g * 0.75f, b * 0.75f, 0.5f * fa, 0.5f * fq);
            }
        VertexConsumer luz = buffers.getBuffer(LuzCromo.HAZ);
        for (int i = 1; i < l.size(); i++)
            if (l.get(i).unido()) {
                MotoEntity.Punto a = l.get(i - 1), q = l.get(i);
                float fa = fuerza(m, a, pt), fq = fuerza(m, q, pt);
                float ha = MotoEntity.ALTO_ESTELA * alto(fa), hq = MotoEntity.ALTO_ESTELA * alto(fq);
                float s = 0.35f;
                suma(luz, p, o, a, q, 0, ha, 0, hq, r * s, g * s, b * s, fa, fq);
                suma(luz, p, o, a, q, ha - 0.05f, ha + 0.02f, hq - 0.05f, hq + 0.02f, 0.5f + r * 0.5f, 0.5f + g * 0.5f, 0.5f + b * 0.5f, fa, fq);
                suma(luz, p, o, a, q, 0, 0.05f, 0, 0.05f, r, g, b, fa, fq);
            }
    }

    private static float fuerza(MotoEntity m, MotoEntity.Punto p, float pt) {
        return Mth.clamp(1 - (m.tickCount - p.nace() + pt) / MotoEntity.VIDA_ESTELA, 0, 1);
    }

    /** Al principio está entero; en el último tercio se encoge. */
    private static float alto(float f) {
        return Math.min(1, f * 3);
    }

    private static void cara(VertexConsumer vc, Matrix4f m, Vec3 o, MotoEntity.Punto a, MotoEntity.Punto q, float a0, float a1, float q0, float q1, float r, float g, float b, float fa, float fq) {
        float ax = (float) (a.x() - o.x), ay = (float) (a.y() - o.y), az = (float) (a.z() - o.z), qx = (float) (q.x() - o.x), qy = (float) (q.y() - o.y), qz = (float) (q.z() - o.z);
        vc.addVertex(m, ax, ay + a0, az).setColor(r, g, b, fa);
        vc.addVertex(m, qx, qy + q0, qz).setColor(r, g, b, fq);
        vc.addVertex(m, qx, qy + q1, qz).setColor(r, g, b, fq);
        vc.addVertex(m, ax, ay + a1, az).setColor(r, g, b, fa);
    }

    private static void suma(VertexConsumer vc, Matrix4f m, Vec3 o, MotoEntity.Punto a, MotoEntity.Punto q, float a0, float a1, float q0, float q1, float r, float g, float b, float fa, float fq) {
        float ax = (float) (a.x() - o.x), ay = (float) (a.y() - o.y), az = (float) (a.z() - o.z), qx = (float) (q.x() - o.x), qy = (float) (q.y() - o.y), qz = (float) (q.z() - o.z);
        vc.addVertex(m, ax, ay + a0, az).setColor(r * fa, g * fa, b * fa, 1);
        vc.addVertex(m, qx, qy + q0, qz).setColor(r * fq, g * fq, b * fq, 1);
        vc.addVertex(m, qx, qy + q1, qz).setColor(r * fq, g * fq, b * fq, 1);
        vc.addVertex(m, ax, ay + a1, az).setColor(r * fa, g * fa, b * fa, 1);
    }

    @Override
    protected int getBlockLightLevel(MotoEntity m, BlockPos pos) {
        return m.encendida() ? Math.max(8, super.getBlockLightLevel(m, pos)) : super.getBlockLightLevel(m, pos);
    }

    @Override
    public ResourceLocation getTextureLocation(MotoEntity m) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
