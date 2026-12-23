package com.voltaje.defensa.client;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.silo.ExplosionMisilEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Las explosiones de los misiles del silo, hechas con bocanadas que miran al jugador: una bola de fuego que se vuelve humo
 * y, en la nuclear, el hongo entero (la falda, el tallo y el sombrero, que da vueltas sobre sí mismo).
 */
public class ExplosionMisilRenderer extends EntityRenderer<ExplosionMisilEntity> {

    public ExplosionMisilRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ExplosionMisilEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        float t = e.tickCount + pt, k = e.getEscala();
        ms.pushPose();
        ms.scale(k, k, k);
        Matrix4f m = ms.last().pose();
        switch (e.getTipo()) {
            case EXPLOSIVA -> bola(e, t, 60, 1, m, buffer);
            case INCENDIARIA -> bola(e, t, 60, 0.75f, m, buffer);
            case NUCLEAR -> hongo(e, t, m, buffer);
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, light);
    }

    /** De blanco a naranja, de naranja a rojo oscuro y al final, humo. {@code calor} va de 1 a 0. */
    private static float[] color(float calor, float gris) {
        float r, g, b;
        if (calor > 0.7f) {
            float f = (calor - 0.7f) / 0.3f;
            r = 1;
            g = Mth.lerp(f, 0.62f, 0.98f);
            b = Mth.lerp(f, 0.18f, 0.85f);
        } else if (calor > 0.35f) {
            float f = (calor - 0.35f) / 0.35f;
            r = Mth.lerp(f, 0.72f, 1);
            g = Mth.lerp(f, 0.2f, 0.62f);
            b = Mth.lerp(f, 0.08f, 0.18f);
        } else {
            float f = calor / 0.35f;
            r = Mth.lerp(f, gris, 0.72f);
            g = Mth.lerp(f, gris * 0.95f, 0.2f);
            b = Mth.lerp(f, gris * 0.9f, 0.08f);
        }
        return new float[] { r, g, b };
    }

    /** Una bocanada, de cara al jugador y girada. */
    private void nube(VertexConsumer vc, Matrix4f m, double x, double y, double z, float medio, float giro, float[] c, float a) {
        if (a <= 0.01f || medio <= 0)
            return;
        Quaternionf q = new Quaternionf(entityRenderDispatcher.cameraOrientation()).rotateZ(giro);
        Vector3f u = q.transform(new Vector3f(medio, 0, 0)), v = q.transform(new Vector3f(0, medio, 0));
        a = Mth.clamp(a, 0, 1);
        vc.addVertex(m, (float) x - u.x - v.x, (float) y - u.y - v.y, (float) z - u.z - v.z).setUv(0, 1).setColor(c[0], c[1], c[2], a);
        vc.addVertex(m, (float) x - u.x + v.x, (float) y - u.y + v.y, (float) z - u.z + v.z).setUv(0, 0).setColor(c[0], c[1], c[2], a);
        vc.addVertex(m, (float) x + u.x + v.x, (float) y + u.y + v.y, (float) z + u.z + v.z).setUv(1, 0).setColor(c[0], c[1], c[2], a);
        vc.addVertex(m, (float) x + u.x - v.x, (float) y + u.y - v.y, (float) z + u.z - v.z).setUv(1, 1).setColor(c[0], c[1], c[2], a);
    }

    private void brillo(VertexConsumer vc, Matrix4f m, double y, float medio, float r, float g, float b, float a) {
        if (a > 0.01f)
            nubeLuz(vc, m, y, medio, r * a, g * a, b * a);
    }

    private void nubeLuz(VertexConsumer vc, Matrix4f m, double y, float medio, float r, float g, float b) {
        Quaternionf q = entityRenderDispatcher.cameraOrientation();
        Vector3f u = q.transform(new Vector3f(medio, 0, 0)), v = q.transform(new Vector3f(0, medio, 0));
        vc.addVertex(m, -u.x - v.x, (float) y - u.y - v.y, -u.z - v.z).setUv(0, 1).setColor(r, g, b, 1f);
        vc.addVertex(m, -u.x + v.x, (float) y - u.y + v.y, -u.z + v.z).setUv(0, 0).setColor(r, g, b, 1f);
        vc.addVertex(m, u.x + v.x, (float) y + u.y + v.y, u.z + v.z).setUv(1, 0).setColor(r, g, b, 1f);
        vc.addVertex(m, u.x - v.x, (float) y + u.y - v.y, u.z - v.z).setUv(1, 1).setColor(r, g, b, 1f);
    }

    /** Lo que se frena algo que sale disparado: 0 al principio y 1 al final. */
    private static float frena(float f) {
        f = Mth.clamp(f, 0, 1);
        return 1 - (1 - f) * (1 - f) * (1 - f);
    }

    // ------------------------------------------------------------------ explosiva e incendiaria

    private void bola(ExplosionMisilEntity e, float t, float dura, float k, Matrix4f m, MultiBufferSource buffer) {
        if (t > dura)
            return;
        float f = t / dura, abre = frena(t / 14);
        RandomSource azar = RandomSource.create(e.getId() * 31L);
        VertexConsumer vc = buffer.getBuffer(Luz.HUMO);
        for (int i = 0; i < 46; i++) {
            double a = azar.nextDouble() * Math.PI * 2, el = Math.asin(azar.nextDouble()), d = (2.5 + azar.nextDouble() * 4.5) * k * abre;
            float tarda = azar.nextFloat() * 0.25f, calor = Mth.clamp(1.05f - (f + tarda) * 2.1f, 0, 1);
            nube(vc, m, Math.cos(a) * Math.cos(el) * d, 0.8 + Math.sin(el) * d + f * f * 7, Math.sin(a) * Math.cos(el) * d,
                    (1.4f + azar.nextFloat() * 1.8f) * k * (0.4f + 0.6f * abre) * (1 + f * 0.8f), azar.nextFloat() * 6.28f + t * 0.01f,
                    color(calor, 0.16f + azar.nextFloat() * 0.12f), 0.95f * (1 - f) * Math.min(1, t / 2));
        }
        VertexConsumer luz = buffer.getBuffer(Luz.BRILLO);
        brillo(luz, m, 1.5, 22 * k * abre, 1f, 0.5f, 0.15f, 1 - t / 24);
        brillo(luz, m, 1.5, 12 * k, 1f, 0.95f, 0.8f, 1 - t / 9);
        if (t < 16) {
            float o = t / 16;
            RayoOrbitalRenderer.suelo(buffer.getBuffer(Luz.ONDA), m, 0.5f, 2 + 17 * k * frena(o), 0, 1f, 0.85f, 0.6f, 1 - o);
        }
    }

    // ------------------------------------------------------------------ nuclear

    private void hongo(ExplosionMisilEntity e, float t, Matrix4f m, MultiBufferSource buffer) {
        float dura = ExplosionMisilEntity.NUBE;
        if (t > dura)
            return;
        // sube durante diez segundos y se va deshaciendo al final
        float sube = frena(t / 220), queda = Mth.clamp((dura - t) / 200, 0, 1), alto = 4 + 44 * sube, ancho = 5 + 15 * frena(t / 170);
        float calor = Mth.clamp(1.15f - t / 190, 0, 1);
        RandomSource azar = RandomSource.create(e.getId() * 31L);
        VertexConsumer vc = buffer.getBuffer(Luz.HUMO);
        // el sombrero: un aro gordo que rueda hacia fuera por arriba y hacia dentro por abajo
        for (int i = 0; i < 190; i++) {
            double a = azar.nextDouble() * Math.PI * 2, w = azar.nextDouble() * Math.PI * 2 - t * 0.035, gordo = ancho * (0.3 + 0.18 * azar.nextDouble());
            double d = ancho * 0.62 + Math.cos(w) * gordo, y = alto + Math.sin(w) * gordo * 0.85;
            float dentro = (float) (0.5 - 0.5 * Math.sin(w));
            float c = Mth.clamp(calor * (0.55f + 0.75f * dentro) + (azar.nextFloat() - 0.5f) * 0.18f * calor, 0, 1);
            float g = 0.3f + azar.nextFloat() * 0.14f + 0.16f * (float) Math.max(0, Math.sin(w));
            nube(vc, m, Math.cos(a) * d, y, Math.sin(a) * d, ancho * (0.2f + azar.nextFloat() * 0.13f), azar.nextFloat() * 6.28f + t * 0.004f, color(c, g), 0.95f * queda);
        }
        // la cúpula de encima
        for (int i = 0; i < 70; i++) {
            double a = azar.nextDouble() * Math.PI * 2, d = Math.sqrt(azar.nextDouble()) * ancho * 0.75;
            double y = alto + Math.sqrt(Math.max(0, 1 - d * d / (ancho * ancho * 0.75))) * ancho * 0.52;
            float g = 0.42f + azar.nextFloat() * 0.14f;
            nube(vc, m, Math.cos(a) * d, y, Math.sin(a) * d, ancho * (0.2f + azar.nextFloat() * 0.12f), azar.nextFloat() * 6.28f - t * 0.003f,
                    color(calor * 0.75f, g), 0.95f * queda);
        }
        // el tallo, que se estrecha en medio
        for (int i = 0; i < 120; i++) {
            float h = (azar.nextFloat() + t * 0.004f) % 1;
            double a = azar.nextDouble() * Math.PI * 2 + t * 0.006, d = (2.2 + 3.4 * Math.pow(Math.abs(h - 0.45), 1.6) * 3) * (0.5 + 0.5 * sube) * Math.sqrt(azar.nextDouble());
            nube(vc, m, Math.cos(a) * d, h * (alto - 1), Math.sin(a) * d, (2.2f + azar.nextFloat() * 1.6f) * (0.5f + 0.5f * sube), azar.nextFloat() * 6.28f,
                    color(Mth.clamp(calor * (0.7f + 0.4f * h), 0, 1), 0.3f + azar.nextFloat() * 0.12f), 0.9f * queda * Math.min(1, (1 - h) * 12) * Math.min(1, h * 14));
        }
        // la falda de polvo, pegada al suelo
        float falda = 6 + 22 * frena(t / 120);
        for (int i = 0; i < 110; i++) {
            double a = azar.nextDouble() * Math.PI * 2, d = falda * (0.45 + 0.6 * azar.nextDouble());
            nube(vc, m, Math.cos(a) * d, 0.8 + azar.nextDouble() * 3.4 * (1 - d / falda * 0.5), Math.sin(a) * d, 2.4f + azar.nextFloat() * 2.4f, azar.nextFloat() * 6.28f + t * 0.003f,
                    color(calor * 0.5f, 0.42f + azar.nextFloat() * 0.14f), 0.75f * queda * Mth.clamp(1.4f - t / 380, 0, 1));
        }
        // la luz: el fogonazo, la bola de fuego y el sombrero encendido por debajo
        VertexConsumer luz = buffer.getBuffer(Luz.BRILLO);
        brillo(luz, m, 6, 130, 1f, 0.97f, 0.9f, 1 - t / 22);
        brillo(luz, m, 4 + 10 * sube, 46 + 14 * sube, 1f, 0.62f, 0.25f, 1 - t / 130);
        brillo(luz, m, alto - ancho * 0.3, ancho * 2.1f, 1f, 0.42f, 0.12f, 0.85f * calor);
        brillo(luz, m, 2, 26, 1f, 0.4f, 0.1f, 0.7f * calor);
        // la onda por el suelo, y el anillo de vapor que sube por el tallo
        VertexConsumer onda = buffer.getBuffer(Luz.ONDA);
        float o = (float) (t * ExplosionMisilEntity.ONDA);
        if (o < 90) {
            RayoOrbitalRenderer.suelo(onda, m, 0.8f, 3 + o, 0, 1f, 0.9f, 0.75f, 1 - o / 90);
            RayoOrbitalRenderer.muro(buffer.getBuffer(Luz.HAZ), m, o * 0.95f, 7 * (1 - o / 90) + 0.5f, 1f, 0.8f, 0.55f, 0.8f * (1 - o / 90));
            onda = buffer.getBuffer(Luz.ONDA);
        }
        for (int i = 0; i < 2; i++) {
            float f = Mth.clamp((t - 12 - i * 26) / 110, 0, 1);
            if (f > 0 && f < 1)
                RayoOrbitalRenderer.suelo(onda, m, alto * (0.55f + 0.25f * i), 5 + (22 + 10 * i) * frena(f), 0, 0.85f, 0.88f, 0.95f, 0.7f * (1 - f));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ExplosionMisilEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
