package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.asalto.TitanEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El Titán, pieza a pieza: anda, pisa, cae de rodillas, abre el pecho y dispara el rayo. Las medidas, en píxeles del modelo. */
public class TitanRenderer extends EntityRenderer<TitanEntity> {

    private static final float CADERA = 40, MUSLO = 18, CINTURA = 5, HOMBRO = 24, CUELLO = 31, NUCLEO = 16;

    public TitanRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2.6f;
    }

    @Override
    public void render(TitanEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        int golpe = LivingEntityRenderer.getOverlayCoords(e, 0), estado = e.getEstado();
        float t = e.tickCount + pt, tiempo = e.tiempo(pt), esc = TitanEntity.ESCALA * e.getEscala();
        float cae = Mth.lerp(pt, e.caeAntes, e.cae), abre = Mth.lerp(pt, e.abreAntes, e.abre), marcha = Mth.lerp(pt, e.marchaAntes, e.marcha) * (1 - cae);
        float fase = Mth.lerp(pt, e.andadoAntes, e.andado) * 0.92f, paso = Mth.sin(fase) * marcha;
        float cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        // el pisotón: levanta la pierna despacio y la clava de golpe
        float pisa = estado != TitanEntity.PISOTON ? 0 : tiempo < TitanEntity.PISA ? Mth.sin(Math.min(1, tiempo / (TitanEntity.PISA - 4)) * Mth.HALF_PI)
                : Math.max(0, 1 - (tiempo - TitanEntity.PISA) * 1.2f);
        float clava = estado == TitanEntity.PISOTON && tiempo >= TitanEntity.PISA ? Math.max(0, 1 - (tiempo - TitanEntity.PISA) / 14) : 0;
        float muere = e.deathTime > 0 ? Math.min(1, (e.deathTime + pt) / TitanEntity.MUERE) : 0;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
        ms.scale(esc, esc, esc);
        // muriéndose, tiembla y se va venciendo hacia delante
        if (muere > 0) {
            VehiculoRenderer.ir(ms, Mth.sin(t * 2.7f) * 0.6 * muere, 0, 0);
            ms.mulPose(Axis.XP.rotationDegrees(24 * muere * muere));
        }
        double baja = cae * 18 + Math.abs(paso) * 1.4 + clava * 2;

        for (int i = 0; i < 2; i++) {
            int lado = i == 0 ? 1 : -1;
            // la pierna que pisa es la derecha
            float sube = lado < 0 ? pisa : 0;
            float dobla = 34 * marcha * Math.max(0, Mth.cos(fase) * lado);
            float muslo = Mth.lerp(cae, -22 * paso * lado - dobla * 0.5f - 62 * sube - clava * 12, -6), rodilla = Mth.lerp(cae, 3 + dobla + 74 * sube + clava * 24, 84);
            ms.pushPose();
            VehiculoRenderer.ir(ms, 9.6 * lado, CADERA - baja, 0);
            ms.mulPose(Axis.XP.rotationDegrees(muslo));
            PiezasRenderer.pieza(DefensaPartials.TITAN_MUSLO, ms, buffer, luz, golpe);
            VehiculoRenderer.ir(ms, 0, -MUSLO, 0);
            ms.pushPose();
            ms.mulPose(Axis.XP.rotationDegrees(rodilla / 2));
            boolean rota = e.rota(i);
            PiezasRenderer.pieza(rota ? DefensaPartials.TITAN_RODILLA_ROTA : DefensaPartials.TITAN_RODILLA, ms, buffer, luz, golpe);
            if (!rota) {
                VehiculoRenderer.ir(ms, 0, 0, 7);
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.42f + 0.06f * Mth.sin(t * 0.3f), 1f, 0.45f, 0.12f, 0.7f);
            }
            ms.popPose();
            ms.mulPose(Axis.XP.rotationDegrees(rodilla));
            PiezasRenderer.pieza(DefensaPartials.TITAN_ESPINILLA, ms, buffer, luz, golpe);
            ms.popPose();
        }

        VehiculoRenderer.ir(ms, 0, CADERA - baja, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.cos(fase) * marcha * 2.2f));
        PiezasRenderer.pieza(DefensaPartials.TITAN_CINTURA, ms, buffer, luz, golpe);
        VehiculoRenderer.ir(ms, 0, CINTURA, 0);
        ms.mulPose(Axis.YP.rotationDegrees(6 * paso));
        ms.mulPose(Axis.XP.rotationDegrees(3 + 24 * cae - 8 * pisa + 14 * clava + Mth.sin(t * 0.05f)));
        PiezasRenderer.pieza(DefensaPartials.TITAN_TORSO, ms, buffer, luz, golpe);

        // el reactor del pecho, detrás de dos compuertas
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, NUCLEO, 8);
        if (abre > 0.02f) {
            ms.pushPose();
            ms.mulPose(Axis.ZP.rotationDegrees(t * 6));
            PiezasRenderer.pieza(DefensaPartials.TITAN_REACTOR, ms, buffer, luz, golpe);
            VehiculoRenderer.ir(ms, 0, 0, 3);
            float late = 1 + 0.18f * Mth.sin(t * 0.55f);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.15f * abre * late, 1f, 0.5f, 0.15f, 0.9f * abre);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.55f * abre * late, 1f, 0.9f, 0.6f, abre);
            ms.popPose();
        }
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            // giran sobre el borde de fuera, como un armario
            VehiculoRenderer.ir(ms, 7.5 * lado, 0, 2);
            ms.mulPose(Axis.YP.rotationDegrees(118 * abre * lado));
            PiezasRenderer.pieza(lado > 0 ? DefensaPartials.TITAN_COMPUERTA_I : DefensaPartials.TITAN_COMPUERTA_D, ms, buffer, luz, golpe);
            ms.popPose();
        }
        ms.popPose();

        // la cabeza sigue a su presa; agotado, le cuelga
        float mira = Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - cuerpo), -55, 55) * (1 - cae);
        float baja2 = estado == TitanEntity.RAYO ? 14 : Mth.clamp(Mth.lerp(pt, e.xRotO, e.getXRot()), -20, 40) * (1 - cae) + 26 * cae;
        ms.pushPose();
        VehiculoRenderer.ir(ms, 0, CUELLO, 1);
        ms.mulPose(Axis.YP.rotationDegrees(estado == TitanEntity.RAYO ? 0 : -mira));
        ms.mulPose(Axis.XP.rotationDegrees(baja2));
        PiezasRenderer.pieza(DefensaPartials.TITAN_CABEZA, ms, buffer, luz, golpe);
        boolean apagado = cae > 0.5f && (e.deathTime > 0 || (int) (t / 3) % 4 == 0);
        if (!apagado) {
            VehiculoRenderer.ir(ms, 0, 6.5, 8.4);
            float carga = estado == TitanEntity.RAYO ? Math.min(1, tiempo / TitanEntity.CARGA) : 0;
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.5f + 1.3f * carga + 0.05f * Mth.sin(t * 0.9f), 1f, 0.35f, 0.1f, 0.75f);
            if (carga > 0)
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.7f * carga, 1f, 0.95f, 0.75f, 1f);
        }
        ms.popPose();

        // los brazos, y en los hombros los lanzabombas
        float arriba = estado == TitanEntity.PISOTON ? 34 * pisa - 26 * clava : 0;
        for (int lado = -1; lado <= 1; lado += 2) {
            ms.pushPose();
            VehiculoRenderer.ir(ms, 22 * lado, HOMBRO, 0);
            float edad = estado == TitanEntity.BOMBAS ? (tiempo - 12) - (lado > 0 ? 0 : 5) : -1;
            float retroceso = edad >= 0 && edad < 30 ? Math.max(0, 1 - edad % 10 / 4) : 0;
            ms.pushPose();
            ms.mulPose(Axis.XP.rotationDegrees(-6 * retroceso));
            PiezasRenderer.pieza(DefensaPartials.TITAN_HOMBRERA, ms, buffer, luz, golpe);
            if (edad >= 0 && edad < 30) {
                VehiculoRenderer.ir(ms, 0, 12, 0);
                ms.mulPose(Axis.XP.rotationDegrees(-70));
                VehiculoRenderer.fogonazo(ms, buffer, edad % 10, 4, 0.9f, 0);
            }
            ms.popPose();
            ms.mulPose(Axis.ZP.rotationDegrees(lado * (6 + 8 * cae)));
            ms.mulPose(Axis.XP.rotationDegrees(16 * paso * lado - arriba - 20 * cae + 1.5f * Mth.sin(t * 0.06f + lado)));
            PiezasRenderer.pieza(DefensaPartials.TITAN_BRAZO, ms, buffer, luz, golpe);
            VehiculoRenderer.ir(ms, 0, -15, 0);
            ms.mulPose(Axis.XP.rotationDegrees(-18 - 10 * marcha - 0.6f * arriba - 14 * cae));
            PiezasRenderer.pieza(DefensaPartials.TITAN_PUNO, ms, buffer, luz, golpe);
            ms.popPose();
        }
        ms.popPose();

        if (estado == TitanEntity.RAYO && tiempo > 2 && e.deathTime == 0)
            rayo(e, tiempo, t, pt, ms, buffer);
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Mientras carga, una línea fina que avisa de dónde va a dar; luego, el chorro. */
    private void rayo(TitanEntity e, float tiempo, float t, float pt, PoseStack ms, MultiBufferSource buffer) {
        Vec3 aqui = new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ()));
        Vec3 a = e.ojos().subtract(e.position()), b = e.getDiana().subtract(aqui);
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        var m = ms.last().pose();
        if (tiempo < TitanEntity.CARGA) {
            float f = tiempo / TitanEntity.CARGA;
            Dibujo.rayo(vc, m, a, b, 0.025f + 0.02f * f, 1f, 0.25f, 0.1f, 0.35f + 0.5f * f * (0.5f + 0.5f * Mth.sin(t * (1 + 2 * f))));
            return;
        }
        float late = 1 + 0.14f * Mth.sin(t * 2.1f), sale = Math.min(1, (tiempo - TitanEntity.CARGA) / 4), acaba = Math.min(1, (TitanEntity.FIN_RAYO - tiempo) / 6);
        float g = late * sale * Math.max(0, acaba);
        Vec3 d = b.subtract(a), dir = d.normalize();
        Dibujo.rayo(vc, m, a, b, 0.75f * g, 1f, 0.22f, 0.04f, 0.22f);
        Dibujo.rayo(vc, m, a, b, 0.48f * g, 1f, 0.42f, 0.08f, 0.4f);
        Dibujo.rayo(vc, m, a, b, 0.24f * g, 1f, 0.85f, 0.45f, 0.95f);
        // anillos que bajan por el rayo
        double largo = d.length();
        for (double s = t * 0.9 % 3; s < largo; s += 3)
            Dibujo.anillo(vc, m, a.add(dir.scale(s)), dir, 0.95 * g, 0.05f, 1f, 0.6f, 0.2f, 0.55f);
        ms.pushPose();
        ms.translate(b.x, b.y, b.z);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 3.4f * g, 1f, 0.4f, 0.1f, 0.9f);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.5f * g, 1f, 0.9f, 0.65f, 1f);
        ms.popPose();
        ms.pushPose();
        ms.translate(a.x, a.y, a.z);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 2.6f * g, 1f, 0.55f, 0.2f, 0.9f);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TitanEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
