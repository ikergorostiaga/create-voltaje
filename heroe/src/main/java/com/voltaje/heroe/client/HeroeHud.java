package com.voltaje.heroe.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Armas;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.heroe.villano.Emergencia;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Lo que se ve por dentro del casco: la mira, los blancos, la velocidad y la altura, la batería, la chapa, la brújula y la voz de VOLTIO. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID, value = Dist.CLIENT)
public final class HeroeHud {

    private record Frase(String que, int color, int desde) {
    }

    private static final int ROJO = 0xFF5A4A, AMBAR = 0xFFC04A;
    private static final Deque<Frase> VOZ = new ArrayDeque<>();
    private static final List<LivingEntity> ENEMIGOS = new ArrayList<>();
    private static List<LivingEntity> fijados = List.of();
    private static Matrix4f camara = new Matrix4f();
    private static Vec3 ojo = Vec3.ZERO;
    @Nullable
    private static Red.Marca marca;
    private static int marcaHace = 0, reloj = 0, misiles = 0, unirrayo = 0, antesU = 0, golpe = 0, chapaAntes = -1;
    private static float entra = 0;
    /** Lo que ocupan arriba las barras de los jefes, para no escribir encima. */
    private static int jefes = 0;

    private HeroeHud() {
    }

    public static void voz(String que, int color) {
        VOZ.addLast(new Frase(que, color, reloj));
        while (VOZ.size() > 3)
            VOZ.removeFirst();
    }

    public static void marca(Red.Marca m) {
        marca = m.tipo() < 0 ? null : m;
        marcaHace = 0;
    }

    static void tick(@Nullable LocalPlayer p) {
        reloj++;
        VOZ.removeIf(f -> reloj - f.desde > 130);
        if (marca != null && ++marcaHace > 60)
            marca = null;
        misiles = Math.max(0, misiles - 1);
        unirrayo = Math.max(0, unirrayo - 1);
        golpe = Math.max(0, golpe - 1);
        Puesto x = Puesto.listo(p);
        entra = Mth.approach(entra, x != null && !x.abierto ? 1 : 0, 0.06f);
        if (x == null) {
            chapaAntes = -1;
            ENEMIGOS.clear();
            fijados = List.of();
            return;
        }
        if (chapaAntes >= 0 && x.chapa() < chapaAntes)
            golpe = 10;
        chapaAntes = x.chapa();
        if (antesU >= Puesto.CARGA && x.unirrayo == 0)
            unirrayo = 100;
        antesU = x.unirrayo;
        if (TrajeCliente.MISILES.isDown() && misiles == 0 && x.tiene(Modulo.MISILES) && x.energia() >= Armas.FE_MISILES)
            misiles = 120;
        if (reloj % 5 == 0) {
            ENEMIGOS.clear();
            ENEMIGOS.addAll(p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48), e -> e instanceof Enemy && e.isAlive() && !e.isInvisible() && p.hasLineOfSight(e)));
            fijados = x.tiene(Modulo.MISILES) ? Armas.blancos(p, 6) : List.of();
        }
    }

    /** Cómo está puesta la cámara, para saber en qué punto de la pantalla cae cada cosa. */
    @SubscribeEvent
    public static void alDibujar(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            camara = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            ojo = event.getCamera().getPosition();
        }
    }

    @SubscribeEvent
    public static void alPintarJefe(CustomizeGuiOverlayEvent.BossEventProgress event) {
        jefes = event.getY() - 12 + event.getIncrement();
    }

    /** El punto de la pantalla, y en z si está delante (1) o detrás (-1). */
    private static float[] punto(Vec3 a, int w, int h) {
        Vector4f v = camara.transform(new Vector4f((float) (a.x - ojo.x), (float) (a.y - ojo.y), (float) (a.z - ojo.z), 1));
        float d = Math.max(0.01f, Math.abs(v.w));
        return new float[] { (v.x / d + 1) / 2 * w, (1 - v.y / d) / 2 * h, v.w > 0 ? 1 : -1 };
    }

    // ------------------------------------------------------------------ trazos

    private static void linea(GuiGraphics g, float x0, float y0, float x1, float y1, float ancho, int c) {
        float dx = x1 - x0, dy = y1 - y0, l = Mth.sqrt(dx * dx + dy * dy);
        if (l < 0.01f)
            return;
        float nx = -dy / l * ancho / 2, ny = dx / l * ancho / 2;
        VertexConsumer vc = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        vc.addVertex(m, x0 - nx, y0 - ny, 0).setColor(c);
        vc.addVertex(m, x0 + nx, y0 + ny, 0).setColor(c);
        vc.addVertex(m, x1 + nx, y1 + ny, 0).setColor(c);
        vc.addVertex(m, x1 - nx, y1 - ny, 0).setColor(c);
    }

    private static void arco(GuiGraphics g, float x, float y, float r, float de, float a, float ancho, int c) {
        int n = Math.max(2, (int) Math.abs((a - de) / 9));
        for (int i = 0; i < n; i++) {
            float p = (de + (a - de) * i / n) * Mth.DEG_TO_RAD, q = (de + (a - de) * (i + 1) / n) * Mth.DEG_TO_RAD;
            linea(g, x + Mth.sin(p) * r, y - Mth.cos(p) * r, x + Mth.sin(q) * r, y - Mth.cos(q) * r, ancho, c);
        }
    }

    private static void texto(GuiGraphics g, Font f, String s, float x, float y, float k, int c, int lado) {
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(x, y, 0);
        ms.scale(k, k, 1);
        g.drawString(f, s, lado == 0 ? -f.width(s) / 2 : lado > 0 ? -f.width(s) : 0, 0, c, true);
        ms.popPose();
    }

    private static int alfa(int rgb, float a) {
        return Mth.clamp((int) (a * 255), 4, 255) << 24 | rgb & 0xFFFFFF;
    }

    // ------------------------------------------------------------------ el dibujo

    public static void dibujar(GuiGraphics g, DeltaTracker reloj2) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator())
            return;
        float pt = reloj2.getGameTimeDeltaPartialTick(false);
        int w = g.guiWidth(), h = g.guiHeight(), baja = jefes;
        jefes = 0;
        voces(g, mc.font, w, h);
        Puesto x = Puesto.si(p);
        if (x != null && x.lleva() && !x.listo())
            montando(g, mc.font, x, w, h, pt);
        emergencia(g, mc.font, p, w, h, baja);
        if (x == null || !x.listo() || mc.options.getCameraType() == CameraType.THIRD_PERSON_FRONT)
            return;
        int luz = aclarar(TrajeItem.color(x.traje(), 2));
        float a = entra * (x.energia() <= 0 ? 0.35f : 1);
        // con un golpe, la imagen tiembla y se pone roja
        PoseStack ms = g.pose();
        ms.pushPose();
        if (golpe > 0) {
            ms.translate(Mth.sin(reloj * 7.1f) * golpe * 0.25f, Mth.cos(reloj * 5.3f) * golpe * 0.25f, 0);
            g.fillGradient(0, 0, w, h / 4, alfa(ROJO, golpe * 0.03f), 0);
            g.fillGradient(0, h * 3 / 4, w, h, 0, alfa(ROJO, golpe * 0.03f));
        }
        if (a > 0.03f) {
            marco(g, w, h, luz, a);
            if (x.energia() > 0) {
                ms.pushPose();
                ms.translate(0, baja, 0);
                brujula(g, mc.font, p, w, luz, a, pt);
                ms.popPose();
                blancos(g, mc.font, p, w, h, luz, a, pt);
                mira(g, x, w, h, luz, a, pt);
                if (x.vuelo > 0.1f)
                    vuelo(g, mc.font, p, w, h, luz, a * x.vuelo);
                armas(g, mc.font, x, w, h, luz, a);
            }
        }
        estado(g, mc.font, x, w, h, luz, Math.max(a, 0.6f));
        ms.popPose();
    }

    private static int aclarar(int c) {
        int r = c >> 16 & 255, v = c >> 8 & 255, b = c & 255;
        return (r + (255 - r) / 4) << 16 | (v + (255 - v) / 4) << 8 | b + (255 - b) / 4;
    }

    private static void marco(GuiGraphics g, int w, int h, int c, float a) {
        int n = 14;
        for (int lado = -1; lado <= 1; lado += 2)
            for (int i = 0; i < n; i++) {
                float t0 = (float) i / n * 2 - 1, t1 = (float) (i + 1) / n * 2 - 1, k0 = 14 + 26 * t0 * t0, k1 = 14 + 26 * t1 * t1;
                float x0 = lado < 0 ? k0 : w - k0, x1 = lado < 0 ? k1 : w - k1, y0 = h * (0.5f + 0.34f * t0), y1 = h * (0.5f + 0.34f * t1);
                float f = a * (0.55f - 0.4f * Math.abs((t0 + t1) / 2));
                linea(g, x0, y0, x1, y1, 1.6f, alfa(c, f));
                linea(g, x0 - lado * -4, y0, x1 - lado * -4, y1, 0.7f, alfa(c, f * 0.6f));
            }
    }

    private static void brujula(GuiGraphics g, Font f, LocalPlayer p, int w, int c, float a, float pt) {
        float giro = Mth.wrapDegrees(p.getViewYRot(pt) + 180);
        String[] n = { "N", "NE", "E", "SE", "S", "SO", "O", "NO" };
        for (int i = 0; i < 24; i++) {
            float d = Mth.wrapDegrees(i * 15 - giro);
            if (Math.abs(d) > 55)
                continue;
            float x = w / 2f + d * 1.5f, k = a * (1 - Math.abs(d) / 60);
            if (i % 3 == 0)
                texto(g, f, n[i / 3], x, 24, i % 6 == 0 ? 0.8f : 0.6f, alfa(c, k), 0);
            else
                linea(g, x, 24, x, 28, 0.8f, alfa(c, k * 0.7f));
        }
        linea(g, w / 2f - 84, 34, w / 2f + 84, 34, 0.7f, alfa(c, a * 0.5f));
        linea(g, w / 2f - 3, 38, w / 2f, 35, 1, alfa(c, a));
        linea(g, w / 2f, 35, w / 2f + 3, 38, 1, alfa(c, a));
    }

    private static void mira(GuiGraphics g, Puesto x, int w, int h, int c, float a, float pt) {
        float cx = w / 2f, cy = h / 2f, k = TrajeCliente.carga(pt), gira = (reloj + pt) * (1.2f + k * 9);
        // por fuera, el juego tampoco enseña la cruz: solo lo que se está cargando
        for (int i = 0; i < 3 && Minecraft.getInstance().options.getCameraType().isFirstPerson(); i++)
            arco(g, cx, cy, 13 - 3 * k, gira + i * 120, gira + i * 120 + 62, 1, alfa(c, a * 0.55f));
        if (k > 0) {
            arco(g, cx, cy, 17, 0, 360 * k, 2, alfa(k >= 1 ? 0xFFFFFF : c, a));
            if (k >= 1 && reloj % 6 < 3)
                arco(g, cx, cy, 20, 0, 360, 0.8f, alfa(c, a));
        }
        if (x.unirrayo > 0) {
            float u = Math.min(1, x.unirrayo / (float) Puesto.CARGA), queda = 1 - Math.max(0, x.unirrayo - Puesto.CARGA) / (float) Puesto.CHORRO;
            arco(g, cx, cy, 24, 180 - 150 * u * queda, 180 + 150 * u * queda, 2.4f, alfa(u >= 1 ? 0xFFFFFF : c, a));
        }
        if (x.modelo() == Modelo.CHATARRA && x.calor > 0.02f)
            arco(g, cx, cy, 17, 130, 130 + 100 * Math.min(1, x.calor), 2, alfa(x.frito ? ROJO : x.calor > 0.7f ? AMBAR : c, a));
    }

    private static void blancos(GuiGraphics g, Font f, LocalPlayer p, int w, int h, int c, float a, float pt) {
        for (LivingEntity e : ENEMIGOS) {
            if (!e.isAlive())
                continue;
            AABB b = e.getBoundingBox();
            Vec3 pos = e.getPosition(pt);
            float[] s = punto(pos.add(0, b.getYsize() / 2, 0), w, h), alto = punto(pos.add(0, b.getYsize() + 0.1, 0), w, h);
            if (s[2] < 0 || s[0] < 0 || s[0] > w || s[1] < 0 || s[1] > h)
                continue;
            float t = Mth.clamp(Math.abs(alto[1] - s[1]), 4, 60), largo = Math.max(2.5f, t * 0.35f);
            boolean fijo = fijados.contains(e);
            int col = alfa(fijo ? ROJO : AMBAR, a * 0.9f);
            for (int i = -1; i <= 1; i += 2)
                for (int j = -1; j <= 1; j += 2) {
                    linea(g, s[0] + i * t, s[1] + j * t, s[0] + i * (t - largo), s[1] + j * t, 1, col);
                    linea(g, s[0] + i * t, s[1] + j * t, s[0] + i * t, s[1] + j * (t - largo), 1, col);
                }
            if (fijo)
                arco(g, s[0], s[1], t * 0.5f, reloj * 5, reloj * 5 + 300, 0.9f, col);
            texto(g, f, Math.round(e.distanceTo(p)) + " m", s[0] + t + 2, s[1] - t, 0.55f, col, -1);
            float vida = e.getHealth() / e.getMaxHealth();
            linea(g, s[0] - t, s[1] + t + 2.5f, s[0] - t + 2 * t * vida, s[1] + t + 2.5f, 1.4f, col);
        }
    }

    private static void vuelo(GuiGraphics g, Font f, LocalPlayer p, int w, int h, int c, float a) {
        double v = new Vec3(p.getX() - p.xo, p.getY() - p.yo, p.getZ() - p.zo).length() * 20;
        int kmh = (int) Math.round(v * 3.6), alt = Mth.floor(p.getY());
        int suelo = p.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ());
        float y = h / 2f, xi = 44, xd = w - 44;
        texto(g, f, String.valueOf(kmh), xi, y - 5, 1.2f, alfa(c, a), -1);
        texto(g, f, "km/h", xi, y + 7, 0.55f, alfa(c, a * 0.8f), -1);
        texto(g, f, String.valueOf(alt), xd, y - 5, 1.2f, alfa(c, a), 1);
        texto(g, f, "altura", xd, y + 7, 0.55f, alfa(c, a * 0.8f), 1);
        texto(g, f, "suelo " + Math.max(0, alt - suelo) + " m", xd, y + 14, 0.55f, alfa(c, a * 0.8f), 1);
        // las escalas, que corren con lo que marcan
        for (int i = -5; i <= 5; i++) {
            float dy = i * 8 + (kmh % 10) * 0.8f, dz = i * 8 + (float) Mth.frac(p.getY() / 5) * 8;
            if (Math.abs(dy) < 42 && Math.abs(dy) > 9)
                linea(g, 32, y + dy, 38, y + dy, 0.8f, alfa(c, a * (0.6f - Math.abs(dy) / 90)));
            if (Math.abs(dz) < 42 && Math.abs(dz) > 9)
                linea(g, w - 38, y + dz, w - 32, y + dz, 0.8f, alfa(c, a * (0.6f - Math.abs(dz) / 90)));
        }
        // el horizonte
        float cab = Mth.clamp(p.getXRot(), -50, 50) * -1.4f;
        linea(g, w / 2f - 62, y - cab, w / 2f - 34, y - cab, 0.8f, alfa(c, a * 0.5f));
        linea(g, w / 2f + 34, y - cab, w / 2f + 62, y - cab, 0.8f, alfa(c, a * 0.5f));
    }

    /** La silueta con la chapa que queda y la batería. */
    private static void estado(GuiGraphics g, Font f, Puesto x, int w, int h, int c, float a) {
        Modelo m = x.modelo();
        float ch = (float) x.chapa() / m.chapa, en = (float) x.energia() / m.capacidad;
        int cc = ch < 0.25f ? ROJO : ch < 0.5f ? AMBAR : c, ce = en < 0.1f ? ROJO : en < 0.25f ? AMBAR : c, x0 = 20, y0 = h - 62;
        float t = golpe > 0 && golpe % 4 < 2 ? 1 : a * 0.75f;
        int s = alfa(cc, t), hueco = alfa(cc, t * 0.25f);
        int[][] partes = { { 9, 0, 15, 7 }, { 6, 8, 18, 20 }, { 1, 8, 5, 19 }, { 19, 8, 23, 19 }, { 7, 21, 11, 34 }, { 13, 21, 17, 34 } };
        float llena = 34 * (1 - ch);
        for (int[] q : partes) {
            g.fill(x0 + q[0], y0 + q[1], x0 + q[2], y0 + q[3], hueco);
            int y1 = Math.max(q[1], Math.round(llena));
            if (y1 < q[3])
                g.fill(x0 + q[0], y0 + y1, x0 + q[2], y0 + q[3], s);
        }
        texto(g, f, Math.round(ch * 100) + "%", x0 + 12, y0 + 38, 0.8f, alfa(cc, a), 0);
        texto(g, f, "CHAPA", x0 + 12, y0 + 46, 0.5f, alfa(cc, a * 0.8f), 0);
        int xe = w - 34;
        for (int i = 0; i < 10; i++)
            g.fill(xe, y0 + 32 - i * 3 - (i > 4 ? 1 : 0), xe + 14, y0 + 34 - i * 3 - (i > 4 ? 1 : 0), i < Math.ceil(en * 10) ? alfa(ce, en < 0.1f && reloj % 10 < 5 ? a * 0.3f : a * 0.8f) : alfa(ce, a * 0.2f));
        texto(g, f, Math.round(en * 100) + "%", xe + 7, y0 + 38, 0.8f, alfa(ce, a), 0);
        texto(g, f, "ENERGÍA", xe + 7, y0 + 46, 0.5f, alfa(ce, a * 0.8f), 0);
        String pega = x.energia() <= 0 ? "SIN ENERGÍA" : en < 0.1f ? "ENERGÍA BAJA" : ch < 0.25f ? "CHAPA EN LAS ÚLTIMAS" : x.frito ? "LANZALLAMAS RECALENTADO" : null;
        if (pega != null && reloj % 20 < 13)
            texto(g, f, pega, w / 2f, h * 0.68f, 0.9f, alfa(ROJO, 1), 0);
    }

    private static void armas(GuiGraphics g, Font f, Puesto x, int w, int h, int c, float a) {
        int y = h - 70;
        for (Modulo m : Modulo.TODOS) {
            if (!x.tiene(m))
                continue;
            String tecla = switch (m) {
                case MISILES -> TrajeCliente.MISILES.getTranslatedKeyMessage().getString();
                case UNIRRAYO -> TrajeCliente.UNIRRAYO.getTranslatedKeyMessage().getString();
                case CENTINELA -> TrajeCliente.CENTINELA.getTranslatedKeyMessage().getString();
                default -> null;
            };
            if (tecla == null)
                continue;
            int falta = m == Modulo.MISILES ? misiles : m == Modulo.UNIRRAYO ? unirrayo : 0;
            String n = m == Modulo.MISILES ? "MISILES" : m == Modulo.UNIRRAYO ? "UNIRRAYO" : "CENTINELA";
            texto(g, f, n + (falta > 0 ? " " + (falta + 19) / 20 + " s" : ""), w - 32, y, 0.6f, alfa(falta > 0 ? 0x8A949C : c, a * 0.9f), 1);
            g.fill(w - 29, y - 2, w - 20, y + 6, alfa(falta > 0 ? 0x8A949C : c, a * 0.3f));
            texto(g, f, tecla.length() > 2 ? tecla.substring(0, 2) : tecla, w - 24.5f, y, 0.6f, alfa(0xFFFFFF, a), 0);
            y -= 10;
        }
    }

    private static void montando(GuiGraphics g, Font f, Puesto x, int w, int h, float pt) {
        float k = x.montaje(pt);
        int c = aclarar(TrajeItem.color(x.traje(), 2));
        texto(g, f, x.quitando ? "Desmontando" : "Montando el traje  " + Math.round(k * 100) + "%", w / 2f, h - 64, 0.9f, alfa(c, 1), 0);
        g.fill(w / 2 - 70, h - 53, w / 2 + 70, h - 50, 0x80000000);
        g.fill(w / 2 - 70, h - 53, w / 2 - 70 + Math.round(140 * k), h - 50, alfa(c, 1));
    }

    private static void voces(GuiGraphics g, Font f, int w, int h) {
        int y = 46;
        for (Frase q : VOZ) {
            int t = reloj - q.desde, letras = Math.min(q.que.length(), t * 2);
            float a = Mth.clamp((130 - t) / 20f, 0, 1);
            texto(g, f, "VOLTIO", 46, y, 0.55f, alfa(0x8AE8FF, a * 0.9f), -1);
            texto(g, f, q.que.substring(0, letras) + (letras < q.que.length() ? "_" : ""), 46, y + 7, 0.8f, alfa(q.color, a), -1);
            y += 20;
        }
    }

    /** La emergencia: su marca en el sitio, o en el borde si no se ve. */
    private static void emergencia(GuiGraphics g, Font f, LocalPlayer p, int w, int h, int baja) {
        if (marca == null)
            return;
        Emergencia e = Emergencia.TODAS[Math.min(marca.tipo(), Emergencia.TODAS.length - 1)];
        int d = (int) Math.round(marca.sitio().distanceTo(p.position())), s = marca.segundos(), c = s < 15 && reloj % 10 < 5 ? 0xFFFFFF : ROJO;
        texto(g, f, e.nombre + "  " + d + " m  " + s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60, w / 2f, 8 + baja, 1, alfa(c, 1), 0);
        float[] q = punto(marca.sitio().add(0, 2, 0), w, h);
        float x = q[0], y = q[1];
        if (q[2] < 0) {
            x = w - x;
            y = h - 30;
        }
        x = Mth.clamp(x, 26, w - 26);
        y = Mth.clamp(y, 44 + baja, h - 60);
        float t = 6 + Mth.sin(reloj * 0.25f);
        linea(g, x, y - t, x + t, y, 1.4f, alfa(ROJO, 1));
        linea(g, x + t, y, x, y + t, 1.4f, alfa(ROJO, 1));
        linea(g, x, y + t, x - t, y, 1.4f, alfa(ROJO, 1));
        linea(g, x - t, y, x, y - t, 1.4f, alfa(ROJO, 1));
        texto(g, f, "!", x + 0.5f, y - 3.5f, 0.8f, alfa(0xFFFFFF, 1), 0);
        texto(g, f, d + " m", x, y + t + 3, 0.6f, alfa(0xFFFFFF, 0.9f), 0);
    }
}
