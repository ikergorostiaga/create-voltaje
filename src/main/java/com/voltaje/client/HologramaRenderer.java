package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.holograma.HologramaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El holograma de la mesa: una maqueta de alrededor con los bloques de verdad ({@link Maqueta}), los puntos cardinales
 * y todos los que andan por ahí en movimiento. Se rehace cada pocos segundos con lo que el jugador tiene cargado.
 */
public class HologramaRenderer implements BlockEntityRenderer<HologramaBlockEntity> {

    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final float BASE = 0.92f, MITAD = Maqueta.LADO / 2;
    /** Cada cuántos ticks se rehace. */
    private static final int CADA = 100;
    /** Cuánto tiempo de cada imagen se dedica a hacerla (nanosegundos): la primera vez, más. */
    private static final long PRISA = 5_000_000, CALMA = 1_200_000;

    /** Lo que guarda cada mesa: la maqueta que se ve y la que se está haciendo. */
    private static final class Estado implements AutoCloseable {
        Maqueta visible, haciendo;
        int modo = -1, zoom = -1;
        long hecha = 0;
        boolean rota = false;

        @Override
        public void close() {
            if (visible != null)
                visible.close();
            if (haciendo != null)
                haciendo.close();
            visible = haciendo = null;
        }
    }

    public HologramaRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Estado preparar(HologramaBlockEntity be, Level level) {
        Estado e;
        if (be.cache instanceof Estado x)
            e = x;
        else
            be.cache = e = new Estado();
        long t = level.getGameTime();
        boolean otra = e.modo != be.modo() || e.zoom != be.zoom();
        if (otra) {
            e.close();
            e.modo = be.modo();
            e.zoom = be.zoom();
            e.rota = false;
        }
        if (e.rota)
            return e;
        try {
            if (e.haciendo == null && (e.visible == null || t - e.hecha > CADA || t < e.hecha))
                e.haciendo = new Maqueta(level, be.getBlockPos(), be.modo() == 1, be.radio());
            if (e.haciendo != null && e.haciendo.seguir(e.visible == null ? PRISA : CALMA)) {
                if (e.visible != null)
                    e.visible.close();
                e.visible = e.haciendo;
                e.haciendo = null;
                e.hecha = t;
            }
        } catch (RuntimeException ex) {
            // algún bloque raro de otro mod que no se deja dibujar así
            LOGGER.warn("La mesa holográfica no puede hacer la maqueta", ex);
            e.close();
            e.rota = true;
        }
        return e;
    }

    @Override
    public void render(HologramaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null || !be.encendida())
            return;
        Estado e = preparar(be, level);
        float t = level.getGameTime() % 72000 + pt;
        ms.pushPose();
        ms.translate(0.5, BASE, 0.5);

        // la bandeja oscura: así se distingue la maqueta de lo que hay detrás
        VertexConsumer vc = buffer.getBuffer(RenderType.debugQuads());
        Matrix4f m = ms.last().pose();
        float b = MITAD + 0.03f;
        caja(vc, m, -b, -0.035f, -b, b, -0.004f, b, 0xF20C1620);
        for (int s = -1; s <= 1; s += 2) {
            caja(vc, m, -b, -0.036f, s * b - 0.012f, b, 0.006f, s * b + 0.012f, 0xFF3FD8E8);
            caja(vc, m, s * b - 0.012f, -0.036f, -b, s * b + 0.012f, 0.006f, b, 0xFF3FD8E8);
        }

        Maqueta q = e.visible;
        if (q != null) {
            q.dibujar(ms);
            vc = buffer.getBuffer(RenderType.debugQuads());
            float medio = q.escala * 0.44f;
            for (Maqueta.Mineral o : q.minerales)
                caja(vc, m, o.x() - medio, o.y() - medio, o.z() - medio, o.x() + medio, o.y() + medio, o.z() + medio, 0xFF000000 | o.color());
            gente(be, level, q, vc, m, pt);
            // aquí está la mesa
            float[] yo = q.sitio(be.getBlockPos().getX() + 0.5, be.getBlockPos().getY(), be.getBlockPos().getZ() + 0.5);
            float y = (yo == null ? q.alto() : yo[1] + q.escala) + 0.035f + 0.012f * Mth.sin(t * 0.12f), r = 0.018f;
            rombo(vc, m, 0, y + 0.03f, 0, r, 0xFFFFFFFF);
            // en el subsuelo, las aristas del trozo de tierra que se enseña
            if (be.modo() == 1)
                aristas(vc, m, q.alto());
            if (buffer instanceof MultiBufferSource.BufferSource b2)
                b2.endBatch(RenderType.debugQuads());
            q.dibujarAgua(ms);
        }

        // una raya de luz que sube y baja por el borde
        VertexConsumer rayos = buffer.getBuffer(RenderType.lightning());
        float alto = q == null ? 0.6f : Math.max(0.15f, q.alto()), fase = t % 100 / 100, ys = alto * (fase < 0.5f ? fase * 2 : 2 - fase * 2);
        for (int s = -1; s <= 1; s += 2) {
            Efectos.rayo(rayos, m, new Vec3(-b, ys, s * b), new Vec3(b, ys, s * b), 0.003f, 0.3f, 0.85f, 1f, 0.5f);
            Efectos.rayo(rayos, m, new Vec3(s * b, ys, -b), new Vec3(s * b, ys, b), 0.003f, 0.3f, 0.85f, 1f, 0.5f);
        }

        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(be.getBlockPos().getCenter()) < 14 * 14) {
            letra(ms, buffer, "N", 0, 0.05, -b - 0.07, 0.011f, 0xFFFF6A5A);
            letra(ms, buffer, "S", 0, 0.05, b + 0.07, 0.011f, 0xFFE8F4FF);
            letra(ms, buffer, "E", b + 0.07, 0.05, 0, 0.011f, 0xFFE8F4FF);
            letra(ms, buffer, "O", -b - 0.07, 0.05, 0, 0.011f, 0xFFE8F4FF);
            rotulo(be, q, ms, buffer);
        }
        ms.popPose();
    }

    /** Los que andan por ahí: tú y los demás jugadores en azul, los monstruos en rojo, los aldeanos en verde y los animales en amarillo. */
    private static void gente(HologramaBlockEntity be, Level level, Maqueta q, VertexConsumer vc, Matrix4f m, float pt) {
        AABB zona = new AABB(be.getBlockPos()).inflate(q.radio + 1, 96, q.radio + 1);
        for (LivingEntity x : level.getEntitiesOfClass(LivingEntity.class, zona, x -> x.isAlive() && !x.isInvisible() && !x.isSpectator())) {
            if (x instanceof ArmorStand)
                continue;
            Vec3 d = x.getPosition(pt);
            float[] s = q.sitio(d.x, d.y, d.z);
            if (s == null)
                continue;
            int color = x instanceof Player ? 0xFF35C8FF : x instanceof Enemy ? 0xFFFF2A2A : x instanceof Npc ? 0xFF35E05A : 0xFFFFD23A;
            // a su tamaño, pero nunca tan pequeños que no se vean
            float w = Math.max(0.011f, x.getBbWidth() * q.escala / 2), h = Math.max(0.034f, x.getBbHeight() * q.escala);
            caja(vc, m, s[0] - w, s[1], s[2] - w, s[0] + w, s[1] + h, s[2] + w, color);
            if (x instanceof Player)
                rombo(vc, m, s[0], s[1] + h + 0.03f, s[2], 0.014f, color);
        }
    }

    private static void rotulo(HologramaBlockEntity be, Maqueta q, PoseStack ms, MultiBufferSource buffer) {
        double y = (q == null ? 0.3 : q.alto()) + 0.22;
        String lado = (2 * be.radio() + 1) + "x" + (2 * be.radio() + 1) + " bloques";
        if (q == null) {
            letra(ms, buffer, "Preparando el mapa...", 0, y, 0, 0.006f, 0xFF9FE8FF);
            return;
        }
        if (be.modo() == 1) {
            // cuántos hay de cada mineral, los más abundantes abajo
            var l = q.leyenda.values().stream().sorted((a, b) -> b.cuantos - a.cuantos).limit(8).toList();
            for (Maqueta.Cuenta c : l) {
                letra(ms, buffer, Component.translatable(c.bloque.getBlock().getDescriptionId()).getString() + ": " + c.cuantos, 0, y, 0, 0.0055f,
                        0xFF000000 | (c.color == 0x4A4A4A ? 0xB0B0B0 : c.color));
                y += 0.062;
            }
        }
        letra(ms, buffer, (be.modo() == 1 ? "Subsuelo, " : "Terreno, ") + lado, 0, y, 0, 0.006f, 0xFF9FE8FF);
    }

    /** Un texto que mira siempre al jugador. */
    private static void letra(PoseStack ms, MultiBufferSource buffer, String s, double x, double y, double z, float tam, int color) {
        Minecraft mc = Minecraft.getInstance();
        ms.pushPose();
        ms.translate(x, y, z);
        ms.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        ms.scale(tam, -tam, tam);
        float x0 = -mc.font.width(s) / 2f;
        // el fondo se dibuja un pelo por delante de sus letras: primero él solo, y las letras después y más cerca
        mc.font.drawInBatch(s, x0, -4, 0x04FFFFFF, false, ms.last().pose(), buffer, Font.DisplayMode.NORMAL, 0xB0081018, 0xF000F0);
        ms.translate(0, 0, 0.5);
        mc.font.drawInBatch(s, x0, -4, color, false, ms.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, 0xF000F0);
        ms.popPose();
    }

    private static void aristas(VertexConsumer vc, Matrix4f m, float alto) {
        float g = 0.004f;
        int c = 0xC03FD8E8;
        for (int s = -1; s <= 1; s += 2) {
            for (int r = -1; r <= 1; r += 2)
                caja(vc, m, s * MITAD - g, 0, r * MITAD - g, s * MITAD + g, alto, r * MITAD + g, c);
            caja(vc, m, -MITAD, alto - g, s * MITAD - g, MITAD, alto + g, s * MITAD + g, c);
            caja(vc, m, s * MITAD - g, alto - g, -MITAD, s * MITAD + g, alto + g, MITAD, c);
        }
    }

    /** Una flecha hacia abajo, como el cursor de un mapa. */
    private static void rombo(VertexConsumer vc, Matrix4f m, float x, float y, float z, float r, int color) {
        float[][] e = { { -r, -r }, { r, -r }, { r, r }, { -r, r } };
        for (int k = 0; k < 4; k++) {
            float[] a = e[k], b = e[(k + 1) % 4];
            int c = sombra(color, k % 2 == 0 ? 0.85f : 0.7f);
            vc.addVertex(m, x, y - r * 1.8f, z).setColor(c);
            vc.addVertex(m, x, y - r * 1.8f, z).setColor(c);
            vc.addVertex(m, x + b[0], y, z + b[1]).setColor(c);
            vc.addVertex(m, x + a[0], y, z + a[1]).setColor(c);
        }
        vc.addVertex(m, x - r, y, z - r).setColor(color);
        vc.addVertex(m, x - r, y, z + r).setColor(color);
        vc.addVertex(m, x + r, y, z + r).setColor(color);
        vc.addVertex(m, x + r, y, z - r).setColor(color);
    }

    private static int sombra(int argb, float f) {
        int r = (int) (((argb >> 16) & 255) * f), g = (int) (((argb >> 8) & 255) * f), b = (int) ((argb & 255) * f);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Un cubo de color liso, con cada cara un poco más clara o más oscura para que se note la forma. */
    private static void caja(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        int arriba = color, abajo = sombra(color, 0.5f), ns = sombra(color, 0.8f), eo = sombra(color, 0.65f);
        cara(vc, m, arriba, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        cara(vc, m, abajo, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
        cara(vc, m, ns, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);
        cara(vc, m, ns, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);
        cara(vc, m, eo, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);
        cara(vc, m, eo, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);
    }

    private static void cara(VertexConsumer vc, Matrix4f m, int color, float... v) {
        for (int k = 0; k < 12; k += 3)
            vc.addVertex(m, v[k], v[k + 1], v[k + 2]).setColor(color);
    }

    @Override
    public boolean shouldRenderOffScreen(HologramaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @Override
    public AABB getRenderBoundingBox(HologramaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 4, 0);
    }
}
