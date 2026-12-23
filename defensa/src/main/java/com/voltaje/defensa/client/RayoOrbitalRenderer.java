package com.voltaje.defensa.client;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.orbital.RayoOrbitalEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * El rayo del satélite. Primero, una diana gira en el suelo y seis haces finos se van juntando en el centro mientras arriba
 * se carga la luz; luego cae una columna de plasma con espirales, relámpagos, ondas de choque y un resplandor enorme.
 */
public class RayoOrbitalRenderer extends EntityRenderer<RayoOrbitalEntity> {

    private static final int AVISO = RayoOrbitalEntity.AVISO, FIN = RayoOrbitalEntity.FIN, CIERRE = 8;
    private static final float CIELO = 260, HALO = 105;

    public RayoOrbitalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(RayoOrbitalEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        float t = e.tickCount + pt, k = e.getEscala();
        if (t >= FIN + CIERRE)
            return;
        ms.pushPose();
        ms.scale(k, k, k);
        // desde dónde se mira: las láminas de luz se ponen de frente. En Ponder se dibujan cruzadas, que valen para cualquier lado
        Vec3 ojo = k < 1 ? null : entityRenderDispatcher.camera.getPosition().subtract(e.getPosition(pt));
        Matrix4f m = ms.last().pose();
        if (t < AVISO)
            aviso(t, m, ojo, buffer);
        else
            fuego(t, m, ojo, buffer);
        ms.popPose();
    }

    // ------------------------------------------------------------------ el aviso

    private void aviso(float t, Matrix4f m, @Nullable Vec3 ojo, MultiBufferSource buffer) {
        float f = t / AVISO, entra = Mth.clamp(t / 8, 0, 1), late = 0.75f + 0.25f * Mth.sin(t * (0.3f + f * 1.2f));
        float giro = t * 0.03f + f * f * 5;
        // la diana, que se cierra
        VertexConsumer vc = buffer.getBuffer(Luz.DIANA);
        suelo(vc, m, 0.12f, 10 - 3 * f, giro, 0.45f, 0.9f, 1f, 0.95f * entra * late);
        suelo(vc, m, 0.16f, (6 - 3 * f) * entra, -giro * 1.7f, 1f, 0.6f, 0.3f, 0.8f * entra);
        suelo(vc, m, HALO, 6 + 20 * f, -giro, 0.45f, 0.8f, 1f, 0.7f * f);
        suelo(buffer.getBuffer(Luz.DIANA_TRAS), m, 0.12f, 10 - 3 * f, giro, 0.3f, 0.7f, 1f, 0.22f * entra * late);

        vc = buffer.getBuffer(Luz.HAZ);
        // seis haces que giran cada vez más deprisa y se juntan en el centro
        double r = 11 * (1 - Math.pow(f, 1.6)) + 0.25;
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3 + f * f * 9;
            Vec3 c = new Vec3(Math.cos(a) * r, 0, Math.sin(a) * r);
            haz(vc, m, ojo, c, 0, CIELO, 0.9f, 0.25f, 0.65f, 1f, 0.55f * entra);
            haz(vc, m, ojo, c, 0, CIELO, 0.22f, 0.8f, 0.97f, 1f, 0.95f * entra);
        }
        haz(vc, m, ojo, Vec3.ZERO, 0, CIELO, 0.4f + 1.6f * f * f, 0.35f, 0.7f, 1f, 0.8f * f * f);

        vc = buffer.getBuffer(Luz.BRILLO);
        // arriba se va cargando
        bola(vc, m, HALO, 5 + 26 * f * f, 0.35f, 0.7f, 1f, 0.25f + 0.7f * f);
        bola(vc, m, HALO, 2 + 9 * f * f, 0.95f, 1f, 1f, f);
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3 + f * f * 9;
            destello(vc, m, new Vec3(Math.cos(a) * r, 0.3, Math.sin(a) * r), 1.3f + 0.5f * f, 0.6f, 0.9f, 1f, 0.9f * entra);
        }
        // anillos que bajan, cada vez más seguidos
        vc = buffer.getBuffer(Luz.ONDA);
        for (int i = 0; i < 4; i++) {
            float b = 1 - (t * (1 + 2 * f) / 40 + i / 4f) % 1;
            suelo(vc, m, 1 + b * 70, 3 + 2.5f * b, 0, 0.4f, 0.85f, 1f, 0.8f * f * (1 - b * 0.7f));
        }
    }

    // ------------------------------------------------------------------ la columna

    private void fuego(float t, Matrix4f m, @Nullable Vec3 ojo, MultiBufferSource buffer) {
        float d = t - AVISO, abre = Mth.clamp(d / 3, 0, 1), cierra = Mth.clamp((FIN + CIERRE - t) / CIERRE, 0, 1);
        // el golpe del principio la ensancha un momento
        float golpe = Math.max(0, 1 - d / 12), a = abre * cierra * cierra * (1 + 0.6f * golpe * golpe)
                * (1 + 0.05f * Mth.sin(t * 1.9f) + 0.035f * Mth.sin(t * 5.3f));
        if (a <= 0.01f)
            return;
        VertexConsumer vc = buffer.getBuffer(Luz.HAZ);
        haz(vc, m, ojo, Vec3.ZERO, -2, CIELO, 13 * a, 0.12f, 0.35f, 1f, 0.55f);
        haz(vc, m, ojo, Vec3.ZERO, -2, CIELO, 6.5f * a, 0.25f, 0.65f, 1f, 0.75f);
        haz(vc, m, ojo, Vec3.ZERO, -2, CIELO, 3.2f * a, 0.85f, 0.97f, 1f, 1f);

        // plasma que cae a toda velocidad, en dos capas que giran al revés
        vc = buffer.getBuffer(Luz.PLASMA);
        tubo(vc, m, 2.4f * a, 2.6f * a, CIELO, -t * 0.07f, t * 0.24f, 20, 0.6f, 0.9f, 1f, 0.9f);
        // espirales
        for (int i = 0; i < 3; i++)
            espiral(vc, m, 4.6f * a, (float) (i * Math.PI * 2 / 3) - t * 0.35f, t, 90, 0.55f, 0.9f, 1f, 0.9f * cierra);
        espiral(vc, m, 6.2f * a, t * 0.22f, t, 60, 1f, 0.6f, 0.25f, 0.6f * cierra);

        // el resplandor de abajo: naranja, del suelo al rojo, con el centro blanco
        vc = buffer.getBuffer(Luz.BRILLO);
        bola(vc, m, 1.5f, 20 * a, 0.2f, 0.45f, 1f, 0.55f);
        bola(vc, m, 1.5f, 12 * a, 1f, 0.55f, 0.2f, 0.75f);
        bola(vc, m, 1.5f, 6.5f * a, 1f, 0.97f, 0.9f, 1f);
        if (golpe > 0)
            bola(vc, m, 3, 55 * golpe, 0.9f, 0.96f, 1f, golpe);
        suelo(vc, m, 0.2f, 14 * a, 0, 1f, 0.45f, 0.12f, 0.8f);
        // y el de arriba, donde está el satélite
        bola(vc, m, HALO, 38 * a, 0.3f, 0.6f, 1f, 0.8f);
        bola(vc, m, HALO, 14 * a, 1f, 1f, 1f, 0.9f);

        vc = buffer.getBuffer(Luz.DIANA);
        suelo(vc, m, HALO, 30 * a, t * 0.05f, 0.45f, 0.8f, 1f, 0.9f);
        suelo(vc, m, HALO - 14, 19 * a, -t * 0.08f, 0.5f, 0.85f, 1f, 0.7f);

        // ondas de choque: por el suelo y bajando por la columna
        vc = buffer.getBuffer(Luz.ONDA);
        if (d < 22) {
            float o = d / 22, r = 4 + 44 * (1 - (1 - o) * (1 - o));
            suelo(vc, m, 0.6f, r, 0, 0.8f, 0.93f, 1f, 1 - o);
            muro(buffer.getBuffer(Luz.HAZ), m, r * 0.93f, 5 * (1 - o) + 0.5f, 0.6f, 0.85f, 1f, 0.8f * (1 - o));
            vc = buffer.getBuffer(Luz.ONDA);
        }
        for (int i = 0; i < 3; i++) {
            float o = (d / 24 + i / 3f) % 1;
            suelo(vc, m, 0.35f, 3 + o * 17, 0, 1f, 0.65f, 0.3f, 0.85f * (1 - o) * cierra);
        }
        for (int i = 0; i < 6; i++) {
            float b = 1 - (t / 14 + i / 6f) % 1;
            suelo(vc, m, 2 + b * 80, (5.5f + 3 * b) * a, 0, 0.5f, 0.85f, 1f, 0.8f * (1 - b));
        }

        relampagos(buffer.getBuffer(RenderType.lightning()), m, (long) (t / 2), a, cierra);
        // el tubo de fuera va el último, porque tapa lo que tiene detrás
        tubo(buffer.getBuffer(Luz.PLASMA_TAPA), m, 3.3f * a, 3.9f * a, CIELO, t * 0.04f, t * 0.16f, 28, 0.25f, 0.6f, 1f, 0.75f);
    }

    /** Chispazos que saltan de la columna al suelo: otros distintos cada dos ticks. */
    private static void relampagos(VertexConsumer vc, Matrix4f m, long semilla, float a, float al) {
        RandomSource azar = RandomSource.create(semilla * 7919);
        for (int i = 0; i < 7; i++) {
            double ang = azar.nextDouble() * Math.PI * 2, largo = 7 + azar.nextDouble() * 9, alto = 3 + azar.nextDouble() * 12;
            Vec3 desde = new Vec3(Math.cos(ang) * 2.5 * a, alto, Math.sin(ang) * 2.5 * a);
            Vec3 hasta = new Vec3(Math.cos(ang) * largo, 0.1, Math.sin(ang) * largo), antes = desde;
            for (int j = 1; j <= 7; j++) {
                double f = j / 7.0;
                Vec3 p = desde.lerp(hasta, f).add(0, Math.sin(f * Math.PI) * 2, 0);
                if (j < 7)
                    p = p.add((azar.nextDouble() - 0.5) * 2, (azar.nextDouble() - 0.5) * 2, (azar.nextDouble() - 0.5) * 2);
                Dibujo.rayo(vc, m, antes, p, 0.13f, 0.3f, 0.6f, 1f, 0.35f * al);
                Dibujo.rayo(vc, m, antes, p, 0.05f, 0.9f, 0.97f, 1f, 0.95f * al);
                antes = p;
            }
        }
    }

    // ------------------------------------------------------------------ formas

    private static void punto(VertexConsumer vc, Matrix4f m, double x, double y, double z, float u, float v, float r, float g, float b, float a) {
        // la fuerza va en el color (ver arte_luz.py)
        a = Mth.clamp(a, 0, 1);
        vc.addVertex(m, (float) x, (float) y, (float) z).setUv(u, v).setColor(r * a, g * a, b * a, 1f);
    }

    /** Una lámina vertical de luz, difuminada por los lados y mirando siempre a quien la ve. Arriba se apaga. */
    private static void haz(VertexConsumer vc, Matrix4f m, @Nullable Vec3 ojo, Vec3 c, float y0, float y1, float medio, float r, float g, float b, float a) {
        if (ojo == null) {
            for (int i = 0; i < 3; i++)
                lamina(vc, m, c, y0, y1, Math.cos(Math.PI * i / 3) * medio, Math.sin(Math.PI * i / 3) * medio, r, g, b, a * 0.6f);
            return;
        }
        double dx = ojo.x - c.x, dz = ojo.z - c.z, l = Math.max(1e-3, Math.hypot(dx, dz));
        lamina(vc, m, c, y0, y1, -dz / l * medio, dx / l * medio, r, g, b, a);
    }

    private static void lamina(VertexConsumer vc, Matrix4f m, Vec3 c, float y0, float y1, double ux, double uz, float r, float g, float b, float a) {
        float ym = y0 + (y1 - y0) * 0.55f;
        punto(vc, m, c.x - ux, y0, c.z - uz, 0, 0, r, g, b, a);
        punto(vc, m, c.x - ux, ym, c.z - uz, 0, 1, r, g, b, a);
        punto(vc, m, c.x + ux, ym, c.z + uz, 1, 1, r, g, b, a);
        punto(vc, m, c.x + ux, y0, c.z + uz, 1, 0, r, g, b, a);
        punto(vc, m, c.x - ux, ym, c.z - uz, 0, 0, r, g, b, a);
        punto(vc, m, c.x - ux, y1, c.z - uz, 0, 1, r, g, b, 0);
        punto(vc, m, c.x + ux, y1, c.z + uz, 1, 1, r, g, b, 0);
        punto(vc, m, c.x + ux, ym, c.z + uz, 1, 0, r, g, b, a);
    }

    /** Un tubo con la textura de plasma, que gira y cae. */
    private static void tubo(VertexConsumer vc, Matrix4f m, float r0, float r1, float alto, float giro, float cae, int lados, float r, float g, float b, float a) {
        float v0 = cae, v1 = cae + alto / 26;
        for (int i = 0; i < lados; i++) {
            float f0 = i / (float) lados, f1 = (i + 1) / (float) lados;
            double a0 = f0 * Math.PI * 2, a1 = f1 * Math.PI * 2;
            punto(vc, m, Math.cos(a0) * r0, -2, Math.sin(a0) * r0, f0 * 2 + giro, v0, r, g, b, a);
            punto(vc, m, Math.cos(a0) * r1, alto, Math.sin(a0) * r1, f0 * 2 + giro, v1, r, g, b, 0);
            punto(vc, m, Math.cos(a1) * r1, alto, Math.sin(a1) * r1, f1 * 2 + giro, v1, r, g, b, 0);
            punto(vc, m, Math.cos(a1) * r0, -2, Math.sin(a1) * r0, f1 * 2 + giro, v0, r, g, b, a);
        }
    }

    /** Una cinta de luz enroscada en la columna. */
    private static void espiral(VertexConsumer vc, Matrix4f m, float radio, float fase, float t, float alto, float r, float g, float b, float a) {
        int n = 60;
        for (int i = 0; i < n; i++) {
            double y0 = alto * i / n, y1 = alto * (i + 1) / n, a0 = fase + y0 * 0.21, a1 = fase + y1 * 0.21;
            double r0 = radio * (1 + 0.12 * Math.sin(y0 * 0.5 + t * 0.4)), r1 = radio * (1 + 0.12 * Math.sin(y1 * 0.5 + t * 0.4));
            float al0 = a * (1 - i / (float) n), al1 = a * (1 - (i + 1) / (float) n), u = i * 0.2f + t * 0.1f;
            punto(vc, m, Math.cos(a0) * r0, y0, Math.sin(a0) * r0, u, 0.1f, r, g, b, al0);
            punto(vc, m, Math.cos(a0) * r0, y0 + 0.9, Math.sin(a0) * r0, u, 0.2f, r, g, b, al0);
            punto(vc, m, Math.cos(a1) * r1, y1 + 0.9, Math.sin(a1) * r1, u + 0.2f, 0.2f, r, g, b, al1);
            punto(vc, m, Math.cos(a1) * r1, y1, Math.sin(a1) * r1, u + 0.2f, 0.1f, r, g, b, al1);
        }
    }

    /** Un cuadrado tumbado, girado: la diana, las ondas y el resplandor del suelo. */
    private static void suelo(VertexConsumer vc, Matrix4f m, float y, float medio, float giro, float r, float g, float b, float a) {
        double c = Math.cos(giro) * medio, s = Math.sin(giro) * medio;
        punto(vc, m, -c + s, y, -s - c, 0, 0, r, g, b, a);
        punto(vc, m, -c - s, y, -s + c, 0, 1, r, g, b, a);
        punto(vc, m, c - s, y, s + c, 1, 1, r, g, b, a);
        punto(vc, m, c + s, y, s - c, 1, 0, r, g, b, a);
    }

    /** Un muro redondo y bajito que se abre: el frente de la onda. Fuerte abajo y nada arriba. */
    private static void muro(VertexConsumer vc, Matrix4f m, float radio, float alto, float r, float g, float b, float a) {
        int n = 40;
        for (int i = 0; i < n; i++) {
            double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n;
            punto(vc, m, Math.cos(a0) * radio, -1, Math.sin(a0) * radio, 0.5f, 0, r, g, b, a);
            punto(vc, m, Math.cos(a0) * radio, alto, Math.sin(a0) * radio, 0.5f, 1, r, g, b, 0);
            punto(vc, m, Math.cos(a1) * radio, alto, Math.sin(a1) * radio, 0.5f, 1, r, g, b, 0);
            punto(vc, m, Math.cos(a1) * radio, -1, Math.sin(a1) * radio, 0.5f, 0, r, g, b, a);
        }
    }

    /** Un resplandor redondo a esa altura del eje. */
    private void bola(VertexConsumer vc, Matrix4f m, float y, float medio, float r, float g, float b, float a) {
        destello(vc, m, new Vec3(0, y, 0), medio, r, g, b, a);
    }

    private void destello(VertexConsumer vc, Matrix4f m, Vec3 c, float medio, float r, float g, float b, float a) {
        var q = entityRenderDispatcher.cameraOrientation();
        var u = q.transform(new org.joml.Vector3f(medio, 0, 0));
        var v = q.transform(new org.joml.Vector3f(0, medio, 0));
        punto(vc, m, c.x - u.x - v.x, c.y - u.y - v.y, c.z - u.z - v.z, 0, 1, r, g, b, a);
        punto(vc, m, c.x - u.x + v.x, c.y - u.y + v.y, c.z - u.z + v.z, 0, 0, r, g, b, a);
        punto(vc, m, c.x + u.x + v.x, c.y + u.y + v.y, c.z + u.z + v.z, 1, 0, r, g, b, a);
        punto(vc, m, c.x + u.x - v.x, c.y + u.y - v.y, c.z + u.z - v.z, 1, 1, r, g, b, a);
    }

    @Override
    public ResourceLocation getTextureLocation(RayoOrbitalEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
