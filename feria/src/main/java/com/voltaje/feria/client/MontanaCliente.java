package com.voltaje.feria.client;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Ficha;
import com.voltaje.feria.montana.Tren;
import com.voltaje.feria.montana.VagonEntity;
import com.voltaje.feria.montana.Via;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Las montañas rusas en el juego de cada uno: la vía guardada en la tarjeta gráfica, la cámara de quien va montado, los ruidos y los datos. */
@EventBusSubscriber(modid = VoltajeFeria.MOD_ID, value = Dist.CLIENT)
public final class MontanaCliente {

    static final ResourceLocation VIA = VoltajeFeria.rl("textures/entity/via.png");
    private static final Map<BlockPos, Malla> MALLAS = new HashMap<>();

    private MontanaCliente() {
    }

    /** Lo dibujado de una montaña, y sus ruidos. */
    private static final class Malla {
        private EstacionBlockEntity de;
        private VertexBuffer malla;
        private int version = -1;
        private long luces, cuando = -1000;
        private boolean falta;
        private AABB caja;
        private Ruido[] ruidos;
        private boolean impulso;

        void cerrar() {
            if (malla != null)
                malla.close();
            malla = null;
        }
    }

    /** Lo llama cada estación en cada tick. */
    public static void conocer(EstacionBlockEntity e) {
        if (e.isVirtual() || e.getLevel() != Minecraft.getInstance().level)
            return;
        Malla m = MALLAS.computeIfAbsent(e.getBlockPos(), k -> new Malla());
        m.de = e;
        ruido(m, e);
    }

    /** Dónde va el tren entre un tick y otro. */
    static double entre(EstacionBlockEntity e, float pt) {
        double a = e.sAntes, s = e.tren.s;
        // al llegar a la estación la cuenta vuelve a empezar
        if (e.cerrada() && a - s > e.via().largo() / 2)
            s += e.via().largo();
        return Mth.lerp(pt, a, s);
    }

    @SubscribeEvent
    public static void alSalir(ClientPlayerNetworkEvent.LoggingOut event) {
        MALLAS.values().forEach(Malla::cerrar);
        MALLAS.clear();
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        MALLAS.entrySet().removeIf(x -> {
            EstacionBlockEntity e = x.getValue().de;
            if (!e.isRemoved() && e.getLevel() == mc.level)
                return false;
            x.getValue().cerrar();
            return true;
        });
        VagonEntity v = mio();
        EstacionBlockEntity e = v == null ? null : v.estacion();
        gAntes = g;
        if (e == null || e.tren.estado == Tren.EMBARCA)
            g = 1;
        else
            g += (Ficha.fuerzas(e.via(), e.tren.vagon(v.numero()), e.tren.v)[1] - g) * 0.4f;
    }

    // ------------------------------------------------------------------ la vía

    @SubscribeEvent
    public static void alDibujar(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES)
            return;
        Vec3 cam = event.getCamera().getPosition();
        for (Malla m : MALLAS.values()) {
            EstacionBlockEntity e = m.de;
            if (e.isRemoved() || e.getLevel() != mc.level)
                continue;
            Vec3 o = e.origen();
            alDia(m, e, o);
            if (m.malla == null || !event.getFrustum().isVisible(m.caja))
                continue;
            Matrix4f mv = new Matrix4f(event.getModelViewMatrix()).translate((float) (o.x - cam.x), (float) (o.y - cam.y), (float) (o.z - cam.z));
            RenderType tipo = RenderType.entityCutout(VIA);
            tipo.setupRenderState();
            m.malla.bind();
            m.malla.drawWithShader(mv, event.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            tipo.clearRenderState();
        }
        if (mc.screen instanceof ConstructorScreen c)
            c.mundo(event);
    }

    /** Se rehace al cambiar la vía o sus colores, y si ha cambiado la luz por donde pasa (se mira cada pocos segundos). */
    private static void alDia(Malla m, EstacionBlockEntity e, Vec3 o) {
        long t = e.getLevel().getGameTime();
        boolean cambia = m.version != e.version();
        if (!cambia && t - m.cuando >= 0 && t - m.cuando < (m.falta ? 40 : 100))
            return;
        long luces = luces(e, o);
        if (!cambia && !m.falta && luces == m.luces) {
            m.cuando = t;
            return;
        }
        m.version = e.version();
        m.luces = luces;
        m.cuando = t;
        Via via = e.via();
        try (ByteBufferBuilder memoria = new ByteBufferBuilder(1 << 20)) {
            BufferBuilder b = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
            MallaVia dibujo = new MallaVia(b, new Matrix4f(), e.getLevel(), o, 1, false);
            dibujo.via(via, 0, via.puntos() - 1, FeriaPartials.tinte(e.colorVia), FeriaPartials.tinte(e.colorApoyos), true);
            m.falta = dibujo.falta;
            MeshData d = b.build();
            if (d == null)
                return;
            if (m.malla == null)
                m.malla = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
            m.malla.bind();
            m.malla.upload(d);
            VertexBuffer.unbind();
        }
        double x0 = 0, y0 = 0, z0 = 0, x1 = 0, y1 = 0, z1 = 0;
        for (int i = 0; i < via.puntos(); i += 6) {
            Vec3 p = via.punto(i).p();
            x0 = Math.min(x0, p.x);
            y0 = Math.min(y0, p.y);
            z0 = Math.min(z0, p.z);
            x1 = Math.max(x1, p.x);
            y1 = Math.max(y1, p.y);
            z1 = Math.max(z1, p.z);
        }
        m.caja = new AABB(x0, y0, z0, x1, y1, z1).inflate(4).expandTowards(0, -30, 0).move(o);
    }

    private static long luces(EstacionBlockEntity e, Vec3 o) {
        Via via = e.via();
        long r = 7;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < via.puntos(); i += 8) {
            Vec3 q = via.punto(i).p();
            p.set(o.x + q.x, o.y + q.y + 0.6, o.z + q.z);
            r = r * 31 + (e.getLevel().isLoaded(p) ? LevelRenderer.getLightColor(e.getLevel(), p) : -1);
        }
        return r;
    }

    // ------------------------------------------------------------------ quien va montado

    private static float g = 1, gAntes = 1;

    @Nullable
    private static VagonEntity mio() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof VagonEntity v ? v : null;
    }

    /** El tren, por cierto, corre: el campo de visión se abre con la velocidad. */
    @SubscribeEvent
    public static void vista(ComputeFovModifierEvent event) {
        if (event.getPlayer().getVehicle() instanceof VagonEntity v && v.estacion() != null)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + (float) Math.min(0.22, Math.abs(v.estacion().tren.v) * 0.12)));
    }

    /** Montado no se ve la mano: va agarrada a la barra. */
    @SubscribeEvent
    public static void mano(net.neoforged.neoforge.client.event.RenderHandEvent event) {
        var v = Minecraft.getInstance().player == null ? null : Minecraft.getInstance().player.getVehicle();
        if ((v instanceof VagonEntity || v instanceof com.voltaje.feria.noria.CabinaEntity || v instanceof com.voltaje.feria.choque.AutoChoqueEntity) && Minecraft.getInstance().player.getMainHandItem().isEmpty())
            event.setCanceled(true);
    }

    /** Desde fuera, un poco más lejos: que se vea el tren entero. */
    @SubscribeEvent
    public static void lejos(net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent event) {
        if (mio() != null)
            event.setDistance(9);
    }

    /** La cámara gira con el vagón: se inclina en las curvas y se pone boca abajo en los loopings. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        float pt = (float) event.getPartialTick();
        if (mc.screen instanceof ConstructorScreen c && c.mirando(event, pt))
            return;
        VagonEntity v = mio();
        if (v == null || !mc.options.getCameraType().isFirstPerson() || mc.getCameraEntity() != mc.player)
            return;
        poner(event, v.pose(pt), Mth.wrapDegrees(mc.player.getViewYRot(pt) - Mth.lerp(pt, v.rumboAntes, v.rumbo)), mc.player.getViewXRot(pt));
    }

    /** Mira hacia (yaw, pitch) desde algo que está puesto así, y lo traduce a los tres ángulos de la cámara. */
    static void poner(ViewportEvent.ComputeCameraAngles event, Quaternionf pose, float yaw, float pitch) {
        Quaternionf q = new Quaternionf(pose).rotateY((float) Math.toRadians(-yaw)).rotateX((float) Math.toRadians(pitch));
        Vector3f f = q.transform(new Vector3f(0, 0, 1)), u = q.transform(new Vector3f(0, 1, 0));
        float y = (float) Math.atan2(-f.x, f.z), p = (float) -Math.asin(Mth.clamp(f.y, -1, 1));
        Vector3f derecha = new Vector3f(-Mth.cos(y), 0, -Mth.sin(y)), arriba = new Vector3f(derecha).cross(f);
        event.setYaw((float) Math.toDegrees(y));
        event.setPitch((float) Math.toDegrees(p));
        event.setRoll((float) Math.toDegrees(Math.atan2(u.dot(derecha), u.dot(arriba))));
    }

    private static float cuerpo, cuerpoAntes;

    /** Los que van en el tren se inclinan con él, alrededor de sus ojos (que es por donde van sujetos). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alDibujarse(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof VagonEntity v))
            return;
        float pt = event.getPartialTick(), rumbo = Mth.lerp(pt, v.rumboAntes, v.rumbo);
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(0, e.getEyeHeight(), 0);
        ms.mulPose(v.pose(pt));
        ms.mulPose(Axis.YP.rotationDegrees(rumbo));
        ms.translate(0, -e.getEyeHeight(), 0);
        cuerpo = e.yBodyRot;
        cuerpoAntes = e.yBodyRotO;
        e.yBodyRot = v.rumbo;
        e.yBodyRotO = v.rumboAntes;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alAcabar(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof VagonEntity))
            return;
        event.getPoseStack().popPose();
        e.yBodyRot = cuerpo;
        e.yBodyRotO = cuerpoAntes;
    }

    // ------------------------------------------------------------------ el panel

    /** Abajo: la velocidad, la fuerza que aprieta y lo alto que se va. Antes de salir, la cuenta atrás. */
    public static void panel(GuiGraphics gr, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        VagonEntity v = mio();
        EstacionBlockEntity e = v == null || mc.options.hideGui ? null : v.estacion();
        if (e == null)
            return;
        float pt = reloj.getGameTimeDeltaPartialTick(false);
        int an = gr.guiWidth(), al = gr.guiHeight(), cx = an / 2, y = al - 74;
        if (e.tren.estado == Tren.EMBARCA) {
            String s = !e.lista() ? "La montaña no está lista" : e.cuenta() > 0 ? "Sale en " + (e.cuenta() / 20 + 1) + " s" : "Agárrate...";
            caja(gr, cx - 60, y, 120, 17);
            gr.drawCenteredString(mc.font, s, cx, y + 5, 0xFFFFE8A0);
            return;
        }
        double vel = Math.abs(e.tren.v);
        rayas(gr, an, al, (float) Mth.clamp((vel - 0.75) / 0.9, 0, 1), v.tickCount + pt);
        caja(gr, cx - 78, y - 6, 156, 24);
        String km = String.valueOf(Ficha.kmh(vel));
        gr.pose().pushPose();
        gr.pose().translate(cx, y - 2, 0);
        gr.pose().scale(1.6f, 1.6f, 1);
        gr.drawString(mc.font, km, -mc.font.width(km) / 2, 0, vel > 1.1 ? 0xFFFF7AB8 : 0xFFFFFFFF, true);
        gr.pose().popPose();
        gr.drawCenteredString(mc.font, "km/h", cx, y + 10, 0xFF9AA8B4);
        float f = Mth.lerp(pt, gAntes, g);
        gr.drawCenteredString(mc.font, String.format("%.1f G", f).replace('.', ','), cx - 52, y - 1, f > 3.5f ? 0xFFFF5A4A : f < 0.3f ? 0xFF6CE0FF : 0xFFFFFFFF);
        gr.drawCenteredString(mc.font, f > 3.5f ? "te aplasta" : f < 0.3f ? "flotas" : "fuerza", cx - 52, y + 9, 0xFF9AA8B4);
        gr.drawCenteredString(mc.font, Math.max(0, (int) Math.round(v.getPosition(pt).y - e.getBlockPos().getY())) + " m", cx + 52, y - 1, 0xFFFFFFFF);
        gr.drawCenteredString(mc.font, "altura", cx + 52, y + 9, 0xFF9AA8B4);
    }

    private static void caja(GuiGraphics gr, int x, int y, int w, int h) {
        gr.fill(x, y, x + w, y + h, 0xA0101620);
        gr.fill(x, y, x + w, y + 1, 0xFFFF7AB8);
    }

    /** Rayas de velocidad que salen de los bordes. */
    private static void rayas(GuiGraphics gr, int an, int al, float cuanto, float t) {
        if (cuanto <= 0)
            return;
        double lejos = Math.hypot(an, al) / 2;
        for (int i = 0; i < 26; i++) {
            float fase = (t * 0.19f + i * 0.618f) % 1;
            double a = i * 2.399 + Math.floor(t * 0.19f + i * 0.618f) * 1.7;
            int largo = (int) (20 + 50 * cuanto), alfa = (int) (90 * cuanto * Mth.sin(fase * Mth.PI));
            if (alfa < 4)
                continue;
            gr.pose().pushPose();
            gr.pose().translate(an / 2f, al / 2f, 0);
            gr.pose().mulPose(Axis.ZP.rotation((float) a));
            int x = (int) (lejos * (0.55 + 0.45 * fase));
            gr.fill(x, 0, x + largo, 1, alfa << 24 | 0xFFFFFF);
            gr.pose().popPose();
        }
    }

    // ------------------------------------------------------------------ los ruidos

    private static void ruido(Malla m, EstacionBlockEntity e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.tren.impulso && !m.impulso && e.tren.v < Tren.IMPULSO * 0.9) {
            Vec3 p = e.enMundo(e.tren.vagon(0)).p();
            mc.level.playLocalSound(p.x, p.y, p.z, FeriaRegistro.SON_IMPULSO.get(), SoundSource.NEUTRAL, 2.5f, 1, false);
        }
        m.impulso = e.tren.impulso;
        if (e.tren.estado == Tren.EMBARCA || mc.player == null || mc.player.distanceToSqr(e.origen()) > 160 * 160)
            return;
        if (m.ruidos == null || m.ruidos[0].isStopped()) {
            m.ruidos = new Ruido[] { new Ruido(e, 0), new Ruido(e, 1), new Ruido(e, 2) };
            for (Ruido r : m.ruidos)
                mc.getSoundManager().play(r);
        }
    }

    /** El rugido de las ruedas, el tableteo de la cadena y el viento en la cara (este, solo para quien va montado). */
    private static final class Ruido extends AbstractTickableSoundInstance {

        private static final int RAIL = 0, CADENA = 1;
        private final EstacionBlockEntity e;
        private final int cual;

        Ruido(EstacionBlockEntity e, int cual) {
            super(sonido(cual), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.e = e;
            this.cual = cual;
            looping = true;
            volume = 0.01f;
            tick();
        }

        private static SoundEvent sonido(int cual) {
            return cual == RAIL ? FeriaRegistro.SON_RAIL.get() : cual == CADENA ? FeriaRegistro.SON_CADENA.get() : FeriaRegistro.SON_VIENTO.get();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Level l = Minecraft.getInstance().level;
            if (e.isRemoved() || e.getLevel() != l || e.tren.estado == Tren.EMBARCA) {
                stop();
                return;
            }
            VagonEntity v = mio();
            boolean dentro = v != null && v.estacion() == e;
            Vec3 p = dentro ? v.position() : e.enMundo(e.tren.vagon(e.vagones() / 2)).p();
            x = p.x;
            y = p.y;
            z = p.z;
            float vel = (float) Math.abs(e.tren.v), quiere = cual == RAIL ? Math.min(1, vel * 0.9f) * (dentro ? 0.7f : 2.2f) : cual == CADENA ? (e.tren.cadena ? dentro ? 0.6f : 1.5f : 0) : dentro ? Mth.clamp((vel - 0.25f) * 0.9f, 0, 1) : 0;
            volume += (Math.max(0.001f, quiere) - volume) * 0.25f;
            pitch = cual == RAIL ? 0.6f + Math.min(1.1f, vel * 0.7f) : cual == CADENA ? 0.6f + Math.min(0.6f, vel * 2) : 0.7f + vel * 0.4f;
        }
    }
}
