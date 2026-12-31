package com.voltaje.feria.client;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.carrera.BolidoEntity;
import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.MetaBlockEntity.Estado;
import com.voltaje.feria.carrera.Trazada;
import com.voltaje.feria.montana.Ficha;
import com.voltaje.feria.red.Red;
import com.voltaje.feria.red.Red.Marcador;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Las carreras para el que corre: el marcador, el mapa, el semáforo, el fantasma de la mejor vuelta, los motores y la vista del bólido. */
@EventBusSubscriber(modid = VoltajeFeria.MOD_ID, value = Dist.CLIENT)
public final class CarreraCliente {

    private static final int FONDO = 0xB0101620, ROSA = 0xFFFF7AB8, GRIS = 0xFF9AA8B4;

    /** El último circuito que ha contado el servidor. */
    private static Red.Circuito circuito;
    private static Trazada trazada;
    private static Marcador marcador;
    private static int hace = 1000, desdeVerde = 1000, lucesAntes = 0, desdeVuelta = 1000, vueltaAntes = 0;
    private static Entity fantasma;

    private CarreraCliente() {
    }

    // ------------------------------------------------------------------ lo que llega

    public static void circuito(Red.Circuito c) {
        circuito = c;
        trazada = Trazada.leer(c.trazada(), c.pos());
        fantasma = null;
    }

    public static void marcador(Marcador m) {
        if (m.datos().length <= Marcador.YO) {
            marcador = null;
            return;
        }
        int e = m.datos()[Marcador.ESTADO];
        if (marcador != null && marcador.datos()[Marcador.ESTADO] == Estado.PARRILLA.ordinal() && e == Estado.CARRERA.ordinal())
            desdeVerde = 0;
        int v = m.datos()[Marcador.VUELTA];
        if (marcador != null && m.datos()[Marcador.ULTIMA] > 0 && (v != vueltaAntes || m.datos()[Marcador.ULTIMA] != marcador.datos()[Marcador.ULTIMA]))
            desdeVuelta = 0;
        vueltaAntes = v;
        marcador = m;
        hace = 0;
    }

    static Trazada trazada(BlockPos p) {
        return circuito != null && circuito.pos().equals(p) ? trazada : null;
    }

    @SubscribeEvent
    public static void alSalir(ClientPlayerNetworkEvent.LoggingOut event) {
        circuito = null;
        trazada = null;
        marcador = null;
        fantasma = null;
        MOTORES.clear();
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        hace++;
        desdeVerde++;
        desdeVuelta++;
        if (hace > 40)
            marcador = null;
    }

    private static BolidoEntity mio() {
        Player p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof BolidoEntity b ? b : null;
    }

    // ------------------------------------------------------------------ la vista

    @SubscribeEvent
    public static void vista(ComputeFovModifierEvent event) {
        if (event.getPlayer().getVehicle() instanceof BolidoEntity b)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + Math.min(0.32f, Math.abs(b.rapidez) * 0.17f)));
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        if (mio() != null)
            event.setDistance(6.5f);
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        if (mio() != null)
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ el marcador

    public static void panel(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui)
            return;
        float pt = reloj.getGameTimeDeltaPartialTick(false);
        BolidoEntity b = mio();
        if (b != null)
            velocimetro(g, mc, b, pt);
        if (marcador == null || !mc.player.isPassenger())
            return;
        int[] d = marcador.datos();
        Estado e = Estado.values()[Mth.clamp(d[Marcador.ESTADO], 0, 5)];
        int an = g.guiWidth(), cx = an / 2;
        if (e == Estado.PARRILLA)
            semaforo(g, mc, cx, d[Marcador.LUCES], d[Marcador.TIEMPO]);
        else if (desdeVerde < 30 && e == Estado.CARRERA)
            grande(g, mc, "¡YA!", cx, 54, 4, 0xFF6FE08A, 1 - (desdeVerde + pt) / 30);
        // el puesto y la vuelta
        if (e != Estado.LIBRE) {
            caja(g, 6, 6, 92, 40);
            String p = d[Marcador.PUESTO] + "º";
            g.pose().pushPose();
            g.pose().translate(12, 12, 0);
            g.pose().scale(3, 3, 1);
            g.drawString(mc.font, p, 0, 0, d[Marcador.PUESTO] == 1 ? 0xFFFFD24A : d[Marcador.PUESTO] == 2 ? 0xFFD8E0E8 : d[Marcador.PUESTO] == 3 ? 0xFFE09858 : 0xFFFFFFFF, true);
            g.pose().popPose();
            g.drawString(mc.font, "de " + d[Marcador.TOTAL], 14 + mc.font.width(p) * 3, 13, GRIS, false);
            g.drawString(mc.font, d[Marcador.VUELTA] + "/" + d[Marcador.VUELTAS], 14 + mc.font.width(p) * 3, 26, 0xFFFFFFFF, false);
        } else {
            caja(g, 6, 6, 92, 16);
            g.drawString(mc.font, "Vuelta libre", 13, 11, 0xFFFFE8A0, false);
        }
        // los tiempos
        if (e == Estado.CARRERA || e == Estado.LIBRE || e == Estado.FIN) {
            boolean acabo = (d[Marcador.AVISOS] & 8) != 0;
            double t = acabo ? d[Marcador.CARRERA] / 5.0 : d[Marcador.TIEMPO] + hace + pt;
            caja(g, cx - 62, 6, 124, 33);
            String s = MetaBlockEntity.tiempo(Math.max(0, t));
            g.pose().pushPose();
            g.pose().translate(cx, 10, 0);
            g.pose().scale(1.5f, 1.5f, 1);
            g.drawString(mc.font, s, -mc.font.width(s) / 2, 0, acabo ? 0xFF6FE08A : 0xFFFFFFFF, true);
            g.pose().popPose();
            int rec = d[Marcador.RECORD];
            String r = acabo ? "Tiempo final" : rec > 0 ? "Récord " + MetaBlockEntity.tiempo(rec / 5.0) : d[Marcador.MEJOR] > 0 ? "Mejor " + MetaBlockEntity.tiempo(d[Marcador.MEJOR] / 5.0) : "Sin récord todavía";
            g.drawCenteredString(mc.font, r, cx, 27, GRIS);
            if (desdeVuelta < 70 && d[Marcador.ULTIMA] > 0) {
                int dif = d[Marcador.MEJOR] > 0 && d[Marcador.ULTIMA] > d[Marcador.MEJOR] ? d[Marcador.ULTIMA] - d[Marcador.MEJOR] : 0;
                String u = MetaBlockEntity.tiempo(d[Marcador.ULTIMA] / 5.0) + (dif > 0 ? String.format("  +%d.%02d", dif / 100, dif % 100) : "  ¡Mejor vuelta!");
                caja(g, cx - 62, 41, 124, 15);
                g.drawCenteredString(mc.font, u, cx, 45, dif > 0 ? 0xFFFFB84A : 0xFFD8A0FF);
            }
        }
        mapa(g, an - 92, 6, 86, trazada(marcador.pos()), marcador, pt);
        int av = d[Marcador.AVISOS];
        String aviso = (av & 1) != 0 ? "Fuera de la pista" : (av & 2) != 0 ? "¡Dirección contraria!" : null;
        if (aviso != null && mc.player.tickCount / 8 % 2 == 0)
            grande(g, mc, aviso, cx, 66, 2, 0xFFFF5A4A, 1);
        if ((av & 1) != 0)
            g.drawCenteredString(mc.font, "Vuelve por donde te has salido", cx, 88, 0xFFFFB84A);
        if ((av & 4) != 0 && e == Estado.CARRERA)
            g.drawCenteredString(mc.font, "+5 s por salida anticipada", cx, 60, 0xFFFFB84A);
    }

    private static void caja(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, FONDO);
        g.fill(x, y, x + w, y + 1, ROSA);
    }

    private static void grande(GuiGraphics g, Minecraft mc, String s, int cx, int y, float k, int color, float alfa) {
        int a = (int) (255 * Mth.clamp(alfa, 0, 1));
        if (a < 8)
            return;
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(k, k, 1);
        g.drawString(mc.font, s, -mc.font.width(s) / 2, 0, a << 24 | color & 0xFFFFFF, true);
        g.pose().popPose();
    }

    /** Cinco luces rojas que se encienden de una en una, y cuando se apagan, se sale. */
    private static void semaforo(GuiGraphics g, Minecraft mc, int cx, int luces, int cuenta) {
        int x = cx - 62;
        g.fill(x - 3, 47, x + 127, 75, 0xFF0A0E14);
        g.fill(x - 2, 48, x + 126, 74, 0xFF20262D);
        for (int i = 0; i < 5; i++) {
            boolean si = i < luces;
            int lx = x + 2 + i * 25;
            for (int y = 0; y < 20; y++) {
                int w = (int) Math.round(Math.sqrt(100 - (y - 9.5) * (y - 9.5)));
                g.fill(lx + 10 - w, 51 + y, lx + 10 + w, 52 + y, si ? 0xFFFF2A20 : 0xFF3A1416);
            }
            if (si)
                g.fill(lx + 6, 54, lx + 9, 57, 0xFFFFC0B0);
        }
        g.drawCenteredString(mc.font, luces == 0 ? "Colócate detrás de la línea" : "Cuando se apaguen, ¡a correr!", cx, 80, 0xFFFFE8A0);
    }

    /** El circuito visto desde arriba, con un punto por cada uno. */
    static void mapa(GuiGraphics g, int x, int y, int t, Trazada tr, Marcador m, float pt) {
        caja(g, x, y, t, t);
        if (tr == null)
            return;
        double x0 = 1e9, x1 = -1e9, z0 = 1e9, z1 = -1e9;
        int n = tr.puntos();
        for (int i = 0; i < n; i++) {
            Vec3 p = tr.punto(i);
            x0 = Math.min(x0, p.x);
            x1 = Math.max(x1, p.x);
            z0 = Math.min(z0, p.z);
            z1 = Math.max(z1, p.z);
        }
        double k = (t - 14) / Math.max(20, Math.max(x1 - x0, z1 - z0)), ox = x + t / 2.0 - (x0 + x1) / 2 * k, oz = y + t / 2.0 - (z0 + z1) / 2 * k;
        double paso = Math.max(0.5, 0.9 / k);
        for (int capa = 0; capa < 2; capa++)
            for (double s = 0; s < tr.largo(); s += paso) {
                Vec3 p = tr.en(s, 0);
                int px = (int) Math.round(p.x * k + ox), pz = (int) Math.round(p.z * k + oz);
                if (capa == 0)
                    g.fill(px - 1, pz - 1, px + 2, pz + 2, 0xFF06090D);
                else
                    g.fill(px, pz, px + 1, pz + 1, 0xFFC8D2DC);
            }
        Vec3 meta = tr.en(0, 0);
        int mx = (int) Math.round(meta.x * k + ox), mz = (int) Math.round(meta.z * k + oz);
        g.fill(mx - 1, mz - 1, mx + 2, mz + 2, 0xFFFFFFFF);
        g.fill(mx, mz, mx + 1, mz + 1, 0xFF000000);
        if (m == null)
            return;
        int yo = m.datos()[Marcador.YO];
        for (int v = 0; v < 2; v++)
            for (int i = 0; i * 2 + 1 < m.sitios().length; i++) {
                if (i == yo != (v == 1))
                    continue;
                Vec3 p = tr.en(m.sitios()[i * 2] / 8.0, 0);
                int px = (int) Math.round(p.x * k + ox), pz = (int) Math.round(p.z * k + oz), r = i == yo ? 3 : 2;
                g.fill(px - r, pz - r, px + r + 1, pz + r + 1, i == yo ? 0xFFFFFFFF : 0xFF000000);
                g.fill(px - r + 1, pz - r + 1, px + r, pz + r, 0xFF000000 | m.sitios()[i * 2 + 1]);
            }
    }

    /** La velocidad y las revoluciones, a la izquierda de la barra del turbo. */
    private static void velocimetro(GuiGraphics g, Minecraft mc, BolidoEntity b, float pt) {
        int w = 82, x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 46;
        float v = Math.abs(b.rapidez), f = Mth.clamp(v / (BolidoEntity.VELOCIDAD * 1.9f), 0, 1);
        g.fill(x - 1, y - 1, x + w + 1, y + 6, 0xC0101820);
        for (int i = 0; i < 20; i++)
            if (i / 20f < f)
                g.fill(x + i * w / 20, y, x + (i + 1) * w / 20 - 1, y + 5, i < 11 ? 0xFF6FE08A : i < 16 ? 0xFFFFC24A : 0xFFFF4A3A);
            else
                g.fill(x + i * w / 20, y, x + (i + 1) * w / 20 - 1, y + 5, 0xFF26303A);
        String s = String.valueOf(Ficha.kmh(v));
        g.pose().pushPose();
        g.pose().translate(x, y - 17, 0);
        g.pose().scale(1.8f, 1.8f, 1);
        g.drawString(mc.font, s, 0, 0, 0xFFFFFFFF, true);
        g.pose().popPose();
        g.drawString(mc.font, "km/h", x + (int) (mc.font.width(s) * 1.8f) + 3, y - 10, GRIS, true);
        int bat = Math.round(100f * b.getEnergia() / b.capacidad());
        String e = b.rebufo ? "REBUFO" : bat + " %";
        g.drawString(mc.font, e, x + w - mc.font.width(e), y - 10, b.rebufo ? 0xFF6CE0FF : bat > 20 ? GRIS : 0xFFFF5A4A, true);
    }

    // ------------------------------------------------------------------ el fantasma

    @SubscribeEvent
    public static void alDibujar(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || marcador == null || circuito == null || mc.level == null || mc.player == null || !mc.player.isPassenger())
            return;
        int e = marcador.datos()[Marcador.ESTADO];
        // en una carrera hay bastante con los rivales: el fantasma es para las vueltas libres
        if (e != Estado.LIBRE.ordinal() || !circuito.pos().equals(marcador.pos()) || circuito.fantasma().length < 80)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double k = (marcador.datos()[Marcador.TIEMPO] + hace + pt) / 2;
        int[] f = circuito.fantasma();
        int n = f.length / 4, i = Mth.floor(k);
        if (i < 0 || i >= n - 1)
            return;
        if (fantasma == null || fantasma.level() != mc.level) {
            var tipo = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(circuito.tipo()));
            fantasma = tipo.isEmpty() ? null : tipo.get().create(mc.level);
            if (fantasma instanceof BolidoEntity b)
                b.pintar(circuito.color());
        }
        if (fantasma == null)
            return;
        double q = k - i;
        BlockPos o = circuito.pos();
        Vec3 p = new Vec3(o.getX() + Mth.lerp(q, f[i * 4], f[i * 4 + 4]) / 32, o.getY() + Mth.lerp(q, f[i * 4 + 1], f[i * 4 + 5]) / 32, o.getZ() + Mth.lerp(q, f[i * 4 + 2], f[i * 4 + 6]) / 32), c = event.getCamera().getPosition();
        double cerca = p.distanceTo(mc.player.position());
        if (cerca > 160 || cerca < 2.2)
            return;
        float yaw = Mth.rotLerp((float) q, f[i * 4 + 3], f[i * 4 + 7]);
        fantasma.setPos(p);
        fantasma.xo = fantasma.xOld = p.x;
        fantasma.yo = fantasma.yOld = p.y;
        fantasma.zo = fantasma.zOld = p.z;
        fantasma.setYRot(yaw);
        fantasma.yRotO = yaw;
        if (fantasma instanceof BolidoEntity b)
            b.rodado = b.rodadoAntes = (float) (k * 60 % 360);
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        ms.pushPose();
        ms.translate(p.x - c.x, p.y - c.y, p.z - c.z);
        mc.getEntityRenderDispatcher().getRenderer(fantasma).render(fantasma, yaw, pt, ms, Velo.sobre(b, 0.45f), LevelRenderer.getLightColor(mc.level, BlockPos.containing(p).above()));
        ms.popPose();
        b.endBatch();
    }

    // ------------------------------------------------------------------ los motores

    private static final Map<BolidoEntity, Motor> MOTORES = new WeakHashMap<>();

    /** Lo llama cada bólido, cada tick. */
    public static void motor(BolidoEntity b) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || b.level() != mc.level)
            return;
        if (b.derrape > 0.4f && Math.abs(b.rapidez) > 0.25f && b.tickCount % 7 == 0)
            b.level().playLocalSound(b.getX(), b.getY(), b.getZ(), FeriaRegistro.SON_DERRAPE.get(), SoundSource.NEUTRAL, 0.25f + b.derrape * 0.35f, 0.9f + b.getRandom().nextFloat() * 0.2f, false);
        if (!b.isVehicle() || b.distanceToSqr(mc.player) > 80 * 80)
            return;
        Motor m = MOTORES.get(b);
        if (m == null || m.isStopped()) {
            m = new Motor(b);
            MOTORES.put(b, m);
            mc.getSoundManager().play(m);
        }
    }

    /** El silbido del motor, que sube de tono con cada marcha y vuelve a caer al cambiar. */
    private static final class Motor extends AbstractTickableSoundInstance {

        private final java.lang.ref.WeakReference<BolidoEntity> de;

        Motor(BolidoEntity b) {
            super(FeriaRegistro.SON_BOLIDO.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            de = new java.lang.ref.WeakReference<>(b);
            looping = true;
            volume = 0.01f;
            tick();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            BolidoEntity b = de.get();
            Minecraft mc = Minecraft.getInstance();
            if (b == null || b.isRemoved() || !b.isVehicle() || b.level() != mc.level || mc.player == null || b.distanceToSqr(mc.player) > 96 * 96) {
                stop();
                return;
            }
            x = b.getX();
            y = b.getY();
            z = b.getZ();
            float v = Math.abs(b.rapidez);
            // cinco marchas: dentro de cada una el tono sube, y al cambiar baja de golpe
            float marcha = Math.min(4.99f, v / 0.34f), dentro = marcha - Mth.floor(marcha);
            float tono = 0.55f + 0.09f * Mth.floor(marcha) + 0.42f * dentro + (b.turbo() ? 0.15f : 0);
            pitch += (tono - pitch) * 0.45f;
            boolean mio = mc.player.getVehicle() == b;
            volume += ((mio ? 0.32f : 0.5f) * (0.35f + 0.65f * Math.min(1, v)) - volume) * 0.3f;
        }
    }
}
