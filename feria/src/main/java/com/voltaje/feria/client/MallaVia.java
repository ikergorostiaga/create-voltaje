package com.voltaje.feria.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.feria.montana.Motor;
import com.voltaje.feria.montana.Via;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * La vía, hecha a base de cajas: los dos raíles de tubo, el espinazo de debajo, las traviesas que los unen, la cadena, los imanes, los frenos y
 * los apoyos hasta el suelo. Sirve igual para guardarla en la tarjeta gráfica que para dibujarla en el momento.
 */
final class MallaVia {

    /** Lo que separa los raíles del centro, su grosor, y dónde va el espinazo. */
    static final float ANCHO = 0.46f, RAIL = 0.065f, ESPINAZO = 0.42f;
    // los trozos de la textura (64x64): pintura, acero, cadena, imán y freno
    static final float[] PINTURA = { 0, 0, 16, 16 }, ACERO = { 16, 0, 32, 16 }, CADENA = { 32, 0, 48, 16 }, IMAN = { 48, 0, 64, 16 }, FRENO = { 0, 16, 16, 32 }, APOYO = { 16, 16, 32, 32 }, LISO = { 32, 16, 48, 32 };

    private final VertexConsumer v;
    private final Matrix4f m;
    private final Level nivel;
    private final Vec3 origen;
    private final float alfa;
    /** En las escenas de ayuda no hay zonas por cargar, y todo está a plena luz. */
    private final boolean escena;
    private int luz = LightTexture.FULL_BRIGHT, tinte = 0xFFFFFF;
    private final BlockPos.MutableBlockPos aqui = new BlockPos.MutableBlockPos();
    /** Si algún apoyo ha caído en una zona que todavía no se ha cargado: habrá que repetirla. */
    boolean falta = false;

    /**
     * @param origen dónde está el (0, 0, 0) de la vía en el mundo, para saber la luz que le da y dónde está el suelo
     */
    MallaVia(VertexConsumer v, Matrix4f m, Level nivel, Vec3 origen, float alfa, boolean escena) {
        this.v = v;
        this.m = m;
        this.nivel = nivel;
        this.origen = origen;
        this.alfa = alfa;
        this.escena = escena;
    }

    private void alumbrar(Vec3 p) {
        if (nivel == null || escena) {
            luz = LightTexture.FULL_BRIGHT;
            return;
        }
        aqui.set(origen.x + p.x, origen.y + p.y + 0.6, origen.z + p.z);
        luz = nivel.isLoaded(aqui) ? LevelRenderer.getLightColor(nivel, aqui) : LightTexture.pack(0, 15);
    }

    private void vertice(Vector3f p, Vector3f n, float u, float w) {
        v.addVertex(m, p.x, p.y, p.z).setColor((tinte >> 16 & 255) / 255f, (tinte >> 8 & 255) / 255f, (tinte & 255) / 255f, alfa).setUv(u / 64, w / 64).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(n.x, n.y, n.z);
    }

    private void cara(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float[] t, float largo) {
        Vector3f n = new Vector3f(d).sub(a).cross(new Vector3f(b).sub(a));
        if (n.lengthSquared() < 1e-10f)
            return;
        n.normalize();
        float u1 = Math.min(t[2], t[0] + largo * 16), w1 = t[3];
        vertice(a, n, t[0], t[1]);
        vertice(d, n, u1, t[1]);
        vertice(c, n, u1, w1);
        vertice(b, n, t[0], w1);
    }

    /** Una caja estirada entre dos puntos de la vía: a la derecha x, arriba y, con medio ancho ax y medio alto ay. */
    private void tubo(Via.Punto a, Via.Punto b, float x, float y, float ax, float ay, float[] t, boolean puntas) {
        Vector3f[] p = new Vector3f[8];
        for (int k = 0; k < 2; k++) {
            Via.Punto q = k == 0 ? a : b;
            for (int i = 0; i < 4; i++) {
                float dx = x + (i == 0 || i == 3 ? -ax : ax), dy = y + (i < 2 ? -ay : ay);
                p[k * 4 + i] = q.en(dx, dy, 0).toVector3f();
            }
        }
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            cara(p[4 + i], p[i], p[j], p[4 + j], t, 1);
        }
        if (puntas) {
            cara(p[3], p[2], p[1], p[0], t, 1);
            cara(p[4], p[5], p[6], p[7], t, 1);
        }
    }

    /** Una caja entre dos puntos cualquiera, con ese grosor. */
    void viga(Vec3 a, Vec3 b, float grosor, float[] t) {
        Vec3 f = b.subtract(a);
        double l = f.length();
        if (l < 0.05)
            return;
        f = f.scale(1 / l);
        Vec3 d = Math.abs(f.y) > 0.95 ? new Vec3(1, 0, 0) : f.cross(new Vec3(0, 1, 0)).normalize(), u = d.cross(f).normalize();
        Via.Punto p = new Via.Punto(a, f.toVector3f(), u.toVector3f(), Motor.NADA), q = new Via.Punto(b, f.toVector3f(), u.toVector3f(), Motor.NADA);
        tubo(p, q, 0, 0, grosor, grosor, t, true);
    }

    /** El color de lo que se dibuje a continuación, y su luz. */
    MallaVia con(int color, int luz) {
        tinte = color;
        this.luz = luz;
        return this;
    }

    // ------------------------------------------------------------------ la vía

    /** Todo lo que va entre los puntos de y a. */
    void via(Via via, int de, int a, int colorVia, int colorApoyos, boolean apoyos) {
        int paso = 2;
        for (int i = de; i < a; i += paso) {
            Via.Punto p = via.punto(i), q = via.punto(Math.min(a, i + paso));
            alumbrar(p.p());
            tinte = colorVia;
            tubo(p, q, -ANCHO, 0, RAIL, RAIL, PINTURA, i == de || i + paso >= a);
            tubo(p, q, ANCHO, 0, RAIL, RAIL, PINTURA, i == de || i + paso >= a);
            tubo(p, q, 0, -ESPINAZO, 0.11f, 0.11f, PINTURA, i == de || i + paso >= a);
            tinte = 0xFFFFFF;
            Motor mo = via.punto(Math.min(a, i + 1)).motor();
            if (mo == Motor.CADENA)
                tubo(p, q, 0, -0.06f, 0.07f, 0.035f, CADENA, false);
        }
        // las traviesas, los imanes y los frenos, cada bloque más o menos
        double s0 = via.distancia(de), s1 = via.distancia(a);
        for (double s = Math.ceil(s0); s < s1; s++) {
            Via.Punto p = via.en(s);
            alumbrar(p.p());
            tinte = colorVia;
            traviesa(p);
            tinte = 0xFFFFFF;
            if (p.motor() == Motor.IMPULSO || p.motor() == Motor.FRENO) {
                int antes = luz;
                luz = LightTexture.FULL_BRIGHT;
                float[] t = p.motor() == Motor.IMPULSO ? IMAN : FRENO;
                Via.Punto x = new Via.Punto(p.en(0, 0, -0.32), p.f(), p.u(), p.motor()), y = new Via.Punto(p.en(0, 0, 0.32), p.f(), p.u(), p.motor());
                tubo(x, y, -0.14f, -0.04f, 0.035f, 0.13f, t, true);
                tubo(x, y, 0.14f, -0.04f, 0.035f, 0.13f, t, true);
                luz = antes;
            }
        }
        if (apoyos && nivel != null)
            apoyos(via, s0, s1, colorApoyos);
    }

    /** De cada raíl al espinazo, en uve, y una barra de lado a lado. */
    private void traviesa(Via.Punto p) {
        for (int k = -1; k <= 1; k += 2)
            viga(p.en(k * ANCHO, -0.02, 0), p.en(k * 0.06, -ESPINAZO, 0), 0.045f, LISO);
        viga(p.en(-ANCHO, -0.03, 0), p.en(ANCHO, -0.03, 0), 0.035f, LISO);
    }

    // ------------------------------------------------------------------ los apoyos

    private void apoyos(Via via, double s0, double s1, int color) {
        double cada = 6;
        for (double s = Math.ceil(s0 / cada) * cada; s < s1; s += cada) {
            // los de la estación van aparte
            if (s < Via.ESTACION - 0.5 || via.cerrada && s > via.largo() - 1)
                continue;
            Via.Punto p = via.en(s);
            if (p.u().y < 0.35f)
                continue;
            Vec3 arriba = p.en(0, -ESPINAZO - 0.1, 0);
            double suelo = suelo(arriba);
            if (Double.isNaN(suelo))
                continue;
            double alto = arriba.y - suelo;
            if (alto < 0.35 || estorba(via, s, arriba, suelo))
                continue;
            tinte = color;
            alumbrar(arriba.add(0, -Math.min(1, alto / 2), 0));
            Vec3 pie = new Vec3(arriba.x, suelo, arriba.z);
            if (alto < 5) {
                viga(pie, arriba, 0.13f, APOYO);
            } else {
                // los altos llevan dos patas abiertas, con sus travesaños
                Vector3f d3 = p.d();
                Vec3 d = new Vec3(d3.x, 0, d3.z).normalize();
                double abre = Math.min(2.6, alto * 0.11 + 0.4);
                Vec3 a0 = pies(arriba.add(d.scale(-abre)), suelo), b0 = pies(arriba.add(d.scale(abre)), suelo);
                viga(a0, arriba, 0.14f, APOYO);
                viga(b0, arriba, 0.14f, APOYO);
                for (double h = 4; h < alto - 2; h += 4) {
                    double t = h / alto;
                    Vec3 x = a0.lerp(arriba, t), y = b0.lerp(arriba, t);
                    alumbrar(x);
                    viga(x, y, 0.07f, APOYO);
                }
                pie(a0);
                pie(b0);
            }
            pie(pie);
        }
    }

    private Vec3 pies(Vec3 p, double suelo) {
        double y = suelo(new Vec3(p.x, suelo + 3, p.z));
        return new Vec3(p.x, Double.isNaN(y) ? suelo : y, p.z);
    }

    /** La placa del suelo. */
    private void pie(Vec3 p) {
        tinte = 0xB0B4B8;
        viga(p.add(0, -0.02, 0), p.add(0, 0.12, 0), 0.28f, LISO);
    }

    /** La altura del primer bloque firme que hay por debajo, o nada si no lo hay cerca. */
    private double suelo(Vec3 p) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(Mth.floor(origen.x + p.x), Mth.floor(origen.y + p.y + 0.05), Mth.floor(origen.z + p.z));
        if (!escena && !nivel.isLoaded(q)) {
            falta = true;
            return Double.NaN;
        }
        for (int i = 0; i < 110; i++) {
            BlockState st = nivel.getBlockState(q);
            if (!st.isAir()) {
                var f = st.getCollisionShape(nivel, q);
                if (!f.isEmpty() && f.max(net.minecraft.core.Direction.Axis.Y) > 0.2)
                    return q.getY() + f.max(net.minecraft.core.Direction.Axis.Y) - origen.y;
            }
            q.move(0, -1, 0);
        }
        return Double.NaN;
    }

    /** Si otro trozo de la vía pasa por donde iría la columna. */
    private static boolean estorba(Via via, double s, Vec3 arriba, double suelo) {
        for (int i = 0; i < via.puntos(); i += 4) {
            if (Math.abs(via.distancia(i) - s) < 3)
                continue;
            Vec3 p = via.punto(i).p();
            if (p.y < arriba.y - 0.2 && p.y > suelo - 1 && Mth.square(p.x - arriba.x) + Mth.square(p.z - arriba.z) < 1.8)
                return true;
        }
        return false;
    }
}
