package com.voltaje.espacio.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.europa.LeviatanEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * El leviatán: la cabeza, los anillos por el camino que ha hecho y la cola. Las luces de la piel le laten de la cabeza a la cola; al
 * cargar la descarga se encienden una detrás de otra, y furioso se le ponen rojas.
 */
public class LeviatanRenderer extends EntityRenderer<LeviatanEntity> {

    public static final ModelLayerLocation CABEZA = capa("cabeza"), CUERPO = capa("cuerpo"), COLA = capa("cola");
    private static final ResourceLocation T_CABEZA = textura("cabeza"), T_CUERPO = textura("cuerpo"), T_COLA = textura("cola");
    private static final RenderType B_CABEZA = RenderType.eyes(textura("cabeza_brillo")), B_CUERPO = RenderType.eyes(textura("cuerpo_brillo")), B_COLA = RenderType.eyes(textura("cola_brillo"));

    private final ModelPart cabeza, morro, mandibula, aletaD, aletaI, bigoteD, bigoteI, cuerpo, pinchoD, pinchoI, cola, palaD, palaI, timon;

    public LeviatanRenderer(EntityRendererProvider.Context context) {
        super(context);
        cabeza = context.bakeLayer(CABEZA);
        ModelPart craneo = cabeza.getChild("craneo");
        morro = craneo.getChild("morro");
        mandibula = craneo.getChild("mandibula");
        aletaD = craneo.getChild("aleta_d");
        aletaI = craneo.getChild("aleta_i");
        bigoteD = morro.getChild("bigote_d");
        bigoteI = morro.getChild("bigote_i");
        cuerpo = context.bakeLayer(CUERPO);
        pinchoD = cuerpo.getChild("anillo").getChild("pincho_d");
        pinchoI = cuerpo.getChild("anillo").getChild("pincho_i");
        cola = context.bakeLayer(COLA);
        palaD = cola.getChild("base").getChild("pala_d");
        palaI = cola.getChild("base").getChild("pala_i");
        timon = cola.getChild("base").getChild("timon");
    }

    private static ModelLayerLocation capa(String n) {
        return new ModelLayerLocation(VoltajeEspacio.rl("leviatan_" + n), "main");
    }

    private static ResourceLocation textura(String n) {
        return VoltajeEspacio.rl("textures/entity/leviatan_" + n + ".png");
    }

    @Override
    public void render(LeviatanEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, esc = e.getEscala();
        int golpe = OverlayTexture.pack(0, OverlayTexture.v(e.hurtTime > 0 || e.deathTime > 0));
        // con xOld, y no getPosition(pt): en Ponder solo se guarda esa posición anterior
        Vec3 aqui = new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ())), antes = aqui;
        int n = LeviatanEntity.ANILLOS;
        List<Vec3> l = e.cuerpo(n, LeviatanEntity.PASO * esc);
        double avanza = e.position().distanceTo(aqui) / (LeviatanEntity.PASO * esc);
        for (int i = 0; i < n; i++) {
            Vec3 p = l.get(i), sig = i + 1 < n ? l.get(i + 1) : p.add(p.subtract(antes));
            p = p.lerp(sig, Math.min(1, avanza));
            // muriéndose, los anillos se van deshaciendo desde la cabeza
            if (e.deathTime > 0 && i < e.deathTime * n / 60) {
                antes = p;
                continue;
            }
            boolean ultimo = i == n - 1;
            // más gordo por el tercio de delante, y se va afinando
            float k = ultimo ? 0.85f : i < 4 ? 0.92f + 0.04f * i : Mth.lerp((i - 4) / (float) (n - 5), 1.04f, 0.52f);
            // el cuerpo culebrea un poco más de lo que da el camino
            float bamboleo = Mth.sin(t * 0.16f - i * 0.55f) * 0.16f * esc;
            Vec3 d = antes.subtract(p);
            ms.pushPose();
            Vec3 r = p.subtract(aqui);
            ms.translate(r.x, r.y + esc, r.z);
            girar(ms, d);
            ms.translate(bamboleo, 0, 0);
            // los de atrás son más finos, pero igual de largos: así no queda hueco entre ellos
            ms.scale(-k * esc, -k * esc, Math.max(k, 1.06f) * esc);
            int luzAqui = luzEn(e, p, luz);
            ModelPart parte = ultimo ? cola : cuerpo;
            if (ultimo) {
                float ola = Mth.sin(t * 0.16f - i * 0.55f);
                palaD.yRot = -0.45f - 0.18f * ola;
                palaI.yRot = 0.45f - 0.18f * ola;
                timon.yRot = -0.35f * ola;
            } else {
                pinchoD.zRot = 0.7f + 0.2f * Mth.sin(t * 0.12f + i);
                pinchoI.zRot = -pinchoD.zRot;
            }
            parte.render(ms, buffer.getBuffer(RenderType.entityCutoutNoCull(ultimo ? T_COLA : T_CUERPO)), luzAqui, golpe);
            parte.render(ms, buffer.getBuffer(ultimo ? B_COLA : B_CUERPO), 0xF000F0, OverlayTexture.NO_OVERLAY, brillo(e, i, t));
            ms.popPose();
            antes = p;
        }
        if (e.deathTime < 6)
            cabeza(e, pt, t, esc, ms, buffer, luzEn(e, aqui, luz), golpe);
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private void cabeza(LeviatanEntity e, float pt, float t, float esc, PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
        ms.pushPose();
        ms.translate(0, esc, 0);
        ms.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        ms.scale(-esc, -esc, esc);
        // la boca: de par en par al embestir y al tragar, y respirando el resto del tiempo
        float abre = switch (e.getEstado()) {
            case LeviatanEntity.EMBISTE -> 0.85f + 0.08f * Mth.sin(t * 1.4f);
            case LeviatanEntity.REMOLINO -> 1;
            case LeviatanEntity.DESCARGA -> 0.35f + 0.1f * Mth.sin(t * 2.2f);
            default -> 0.16f + 0.1f * Mth.sin(t * 0.09f);
        };
        // de un estado a otro, poco a poco
        float antes = e.getPersistentData().getFloat("voltaje_boca"), boca = antes + (abre - antes) * 0.12f;
        e.getPersistentData().putFloat("voltaje_boca", boca);
        mandibula.xRot = 0.05f + boca * 0.75f;
        morro.xRot = 0.1f - boca * 0.32f;
        aletaD.yRot = 0.45f + 0.18f * Mth.sin(t * 0.13f) - boca * 0.25f;
        aletaI.yRot = -aletaD.yRot;
        bigoteD.xRot = 0.35f + 0.18f * Mth.sin(t * 0.11f);
        bigoteI.xRot = 0.35f + 0.18f * Mth.sin(t * 0.11f + 1.2f);
        cabeza.render(ms, buffer.getBuffer(RenderType.entityCutoutNoCull(T_CABEZA)), luz, golpe);
        cabeza.render(ms, buffer.getBuffer(B_CABEZA), 0xF000F0, OverlayTexture.NO_OVERLAY, brillo(e, -1, t));
        VertexConsumer br = buffer.getBuffer(Luz.BRILLO);
        float r = e.furioso() ? 1 : 0.15f, g = e.furioso() ? 0.25f : 0.85f, b = e.furioso() ? 0.2f : 1;
        // los ojos y, si se está cargando o tragando, el fondo de la boca
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            ms.translate(lado * 11 / 16f, -5 / 16f, -17 / 16f);
            Luz.cruz(br, ms.last().pose(), 0.55f, r, g, b, 0.8f);
            ms.popPose();
        }
        if (e.getEstado() == LeviatanEntity.DESCARGA || e.getEstado() == LeviatanEntity.REMOLINO) {
            float f = e.getEstado() == LeviatanEntity.REMOLINO ? 0.6f : Math.min(1, e.tiempo() / (float) LeviatanEntity.CARGA);
            ms.translate(0, 0.1, -1.7);
            Luz.cruz(br, ms.last().pose(), 1.3f * f + 0.1f * Mth.sin(t * 1.9f), 0.4f, 0.9f, 1, 0.9f * f);
        }
        ms.popPose();
    }

    /** El color de las luces de un anillo: laten como una ola, y al cargarse se quedan encendidas de la cabeza a la cola. */
    private static int brillo(LeviatanEntity e, int anillo, float t) {
        float f = 0.45f + 0.35f * Mth.sin(t * 0.11f - anillo * 0.7f);
        if (e.getEstado() == LeviatanEntity.DESCARGA)
            f = e.tiempo() * (LeviatanEntity.ANILLOS + 4f) / LeviatanEntity.CARGA > anillo ? 0.85f + 0.15f * Mth.sin(t * 3 + anillo) : 0.15f;
        if (e.deathTime > 0)
            f *= Math.max(0, 1 - e.deathTime / 50f);
        int k = Math.round(Mth.clamp(f, 0, 1) * 255);
        return e.furioso() ? 0xFF000000 | k << 16 | k * 2 / 5 << 8 | k * 2 / 5 : 0xFF000000 | k << 16 | k << 8 | k;
    }

    /** Pone el morro del modelo (que mira a -z) hacia ahí. */
    private static void girar(PoseStack ms, Vec3 d) {
        if (d.lengthSqr() < 1e-6)
            return;
        ms.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z) + Mth.PI));
        ms.mulPose(Axis.XP.rotation((float) Math.atan2(d.y, d.horizontalDistance())));
    }

    private static int luzEn(LeviatanEntity e, Vec3 p, int luz) {
        BlockPos b = BlockPos.containing(p.x, p.y + 1, p.z);
        return e.level().getBlockState(b).isSolidRender(e.level(), b) ? luz : LevelRenderer.getLightColor(e.level(), b);
    }

    @Override
    public boolean shouldRender(LeviatanEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
        return e.shouldRender(x, y, z) && f.isVisible(e.getBoundingBoxForCulling());
    }

    @Override
    public ResourceLocation getTextureLocation(LeviatanEntity e) {
        return T_CABEZA;
    }
}
