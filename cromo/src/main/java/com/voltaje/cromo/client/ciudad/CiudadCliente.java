package com.voltaje.cromo.client.ciudad;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.AerococheEntity;
import com.voltaje.cromo.ciudad.Busqueda;
import com.voltaje.cromo.ciudad.Ciudad;
import com.voltaje.cromo.ciudad.Encargo;
import com.voltaje.cromo.ciudad.Ficha;
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo que la ciudad pone en la pantalla: las estrellas de la policía, el encargo y su señal, el nombre del barrio, la lluvia y el ruido de la calle. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class CiudadCliente {

    private static final String[][] BARRIOS = { { "CENTRO FINANCIERO", "Trajes caros y cámaras en cada esquina" }, { "LAS COLMENAS", "Diez mil vecinos por manzana" }, { "EL DESGUACE", "Territorio de los Oxidados" }, { "DISTRITO NEÓN", "Territorio de los Neones" } };
    private static final int[] COLORES = { 0x7FD8FF, 0xFFC46B, 0xFF7A3D, 0xFF4FC3 };

    static Ficha ficha = new Ficha();
    private static int barrio = -1, titulo = 0, estrellaNueva = 0;
    private static float negro = 0, negroAntes = 0;
    @Nullable
    private static Rumor rumor;

    private CiudadCliente() {
    }

    public static void recibir(CompoundTag t) {
        int antes = ficha.buscado;
        ficha = Ficha.leer(t);
        barrio(t.getInt("Barrio"));
        if (ficha.buscado > antes)
            estrellaNueva = 20;
        // la misma ficha, para lo que pregunte por la del jugador en su juego
        if (Minecraft.getInstance().player != null)
            Minecraft.getInstance().player.setData(CromoRegistro.FICHA, ficha);
    }

    /** El servidor manda en qué barrio está. */
    public static void barrio(int n) {
        if (n == barrio || n < 0 || n >= BARRIOS.length)
            return;
        barrio = n;
        titulo = 110;
    }

    // ------------------------------------------------------------------ cada tick

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            ficha = new Ficha();
            barrio = -1;
            rumor = null;
            return;
        }
        negroAntes = negro;
        boolean salta = p.getVehicle() instanceof AerococheEntity c && c.salta();
        negro = Mth.clamp(negro + (salta ? 0.13f : -0.09f), 0, 1);
        if (titulo > 0)
            titulo--;
        if (estrellaNueva > 0)
            estrellaNueva--;
        if (mc.isPaused() || !Ciudad.es(mc.level)) {
            if (!Ciudad.es(mc.level))
                barrio = -1;
            return;
        }
        // llueve a ratos, y casi siempre un poco
        float t = mc.level.getGameTime() / 1200f, llueve = Mth.clamp(0.35f + 0.75f * Mth.sin(t * 0.9f) + 0.3f * Mth.sin(t * 2.3f + 1), 0, 0.85f);
        mc.level.setRainLevel(llueve);
        mc.level.setThunderLevel(0);
        if (rumor == null || rumor.isStopped() || !mc.getSoundManager().isActive(rumor)) {
            rumor = new Rumor();
            mc.getSoundManager().play(rumor);
        }
    }

    /** El murmullo de la ciudad: más fuerte en la calle, y al subir se queda en viento. */
    private static class Rumor extends AbstractTickableSoundInstance {

        Rumor() {
            super(CromoRegistro.SON_CIUDAD.get(), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            looping = true;
            relative = true;
            volume = 0.01f;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            LocalPlayer p = Minecraft.getInstance().player;
            if (p == null || !Ciudad.es(p.level())) {
                stop();
                return;
            }
            boolean fuera = p.level().getHeight(Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) <= p.getY() + 3;
            float v = (fuera ? 0.75f : 0.28f) * (1 - 0.55f * Mth.clamp((float) (p.getY() - Ciudad.CALLE - 20) / 110, 0, 1));
            volume += (v - volume) * 0.05f;
        }
    }

    /** La bruma: se come las torres de lejos, y así no se ve dónde acaba lo cargado. */
    @SubscribeEvent
    public static void niebla(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !Ciudad.es(mc.level) || event.getType() != net.minecraft.world.level.material.FogType.NONE || event.getCamera().getEntity() instanceof net.minecraft.world.entity.LivingEntity v && v.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS))
            return;
        float f = event.getFarPlaneDistance();
        event.setNearPlaneDistance(event.getMode() == net.minecraft.client.renderer.FogRenderer.FogMode.FOG_SKY ? f : f * 0.22f);
        event.setFarPlaneDistance(event.getMode() == net.minecraft.client.renderer.FogRenderer.FogMode.FOG_SKY ? f * 1.2f : f * 0.96f);
        event.setCanceled(true);
    }

    // ------------------------------------------------------------------ la señal del encargo, en el mundo

    @SubscribeEvent
    public static void senal(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Encargo e = ficha.encargo;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || e == null || mc.player == null || !Ciudad.es(mc.level) || mc.options.hideGui)
            return;
        Vec3 c = event.getCamera().getPosition(), d = Vec3.atBottomCenterOf(e.destino).subtract(c);
        double lejos = Math.sqrt(d.x * d.x + d.z * d.z);
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float t = mc.player.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(true);
        int col = e.tipo.color;
        float r = (col >> 16 & 255) / 255f, g = (col >> 8 & 255) / 255f, b = (col & 255) / 255f;
        ms.pushPose();
        // lo que está muy lejos se dibuja más cerca, en la misma dirección, para que siempre se vea
        double k = lejos > 90 ? 90 / lejos : 1;
        float tam = (float) Mth.clamp(lejos * k / 22, 0.55, 4);
        ms.translate(d.x * k, d.y * k + 2.6 + tam + 0.2 * Mth.sin(t * 0.1f), d.z * k);
        Matrix4f m;
        // el haz, solo de cerca
        if (lejos < 90) {
            VertexConsumer h = buffers.getBuffer(LuzCromo.HAZ);
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(-event.getCamera().getYRot()));
            m = ms.last().pose();
            float a = 0.35f;
            h.addVertex(m, -0.35f, -3, 0).setColor(r * a, g * a, b * a, 1);
            h.addVertex(m, 0.35f, -3, 0).setColor(r * a, g * a, b * a, 1);
            h.addVertex(m, 0.35f, 26, 0).setColor(0f, 0f, 0f, 1);
            h.addVertex(m, -0.35f, 26, 0).setColor(0f, 0f, 0f, 1);
            ms.popPose();
        }
        ms.mulPose(Axis.YP.rotationDegrees(t * 2.4f));
        ms.scale(tam * 0.4f, tam * 0.6f, tam * 0.4f);
        m = ms.last().pose();
        // un rombo que da vueltas, y se ve a través de las paredes
        VertexConsumer v = buffers.getBuffer(LuzCromo.ENCIMA);
        for (int i = 0; i < 4; i++) {
            float a0 = i * Mth.HALF_PI, a1 = a0 + Mth.HALF_PI, luz = 0.55f + 0.25f * (i % 2);
            for (int s = -1; s <= 1; s += 2) {
                v.addVertex(m, Mth.cos(a0), 0, Mth.sin(a0)).setColor(r * luz, g * luz, b * luz, 1);
                v.addVertex(m, Mth.cos(a1), 0, Mth.sin(a1)).setColor(r * luz, g * luz, b * luz, 1);
                v.addVertex(m, 0, s, 0).setColor(r * luz, g * luz, b * luz, 1);
                v.addVertex(m, 0, s, 0).setColor(r * luz, g * luz, b * luz, 1);
            }
        }
        ms.popPose();
        buffers.endBatch(LuzCromo.HAZ);
        buffers.endBatch(LuzCromo.ENCIMA);
    }

    // ------------------------------------------------------------------ en la pantalla

    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null)
            return;
        float pt = delta.getGameTimeDeltaPartialTick(true), n = Mth.lerp(pt, negroAntes, negro);
        if (n > 0.01f)
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), Math.round(n * 255) << 24 | 0x05020A);
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen() || !Ciudad.es(p.level()))
            return;
        Font f = mc.font;
        int x = g.guiWidth() - 8, y = 8;
        if (ficha.buscado > 0) {
            boolean olvidan = ficha.calma > 0;
            for (int i = 0; i < Ficha.MAXIMO; i++) {
                boolean si = i >= Ficha.MAXIMO - ficha.buscado, luce = si && (!olvidan || (p.tickCount / 6) % 2 == 0);
                PoseStack ms = g.pose();
                ms.pushPose();
                ms.translate(x - (Ficha.MAXIMO - 1 - i) * 15 - 8, y + 7, 0);
                float s = 1.7f + (si && estrellaNueva > 0 ? 0.06f * (estrellaNueva - pt) : 0);
                ms.scale(s, s, 1);
                g.drawString(f, "★", -f.width("★") / 2f + 0.5f, -4, luce ? 0xFFFFD84A : si ? 0xFF8A6A20 : 0x70303848, true);
                ms.popPose();
            }
            y += 18;
            String s = olvidan ? "Te están perdiendo la pista" : "¡Te busca la policía!";
            g.drawString(f, s, x - f.width(s), y, olvidan ? 0xFF9FE8FF : 0xFFFF6A6A, true);
            y += 14;
        }
        Encargo e = ficha.encargo;
        if (e != null)
            encargo(g, f, p, e, x, y, pt);
        if (titulo > 0 && barrio >= 0 && mc.screen == null)
            titulo(g, f, pt);
    }

    private static void encargo(GuiGraphics g, Font f, LocalPlayer p, Encargo e, int x, int y, float pt) {
        double lejos = Math.sqrt(e.destino.distToCenterSqr(p.getX(), e.destino.getY() + 0.5, p.getZ()));
        String nombre = e.tipo.nombre.toUpperCase(java.util.Locale.ROOT), metros = Math.round(lejos) + " m";
        long quedan = e.limite > 0 ? Math.max(0, (e.limite - p.level().getGameTime()) / 20) : -1;
        int w = Math.max(Math.max(f.width(e.ahora), f.width(nombre) + 50), f.width(metros) + (quedan >= 0 ? 60 : 26)) + 14, col = 0xFF000000 | e.tipo.color;
        g.fill(x - w, y, x, y + 40, 0xA0080610);
        g.fill(x - w, y, x - w + 2, y + 40, col);
        g.drawString(f, nombre, x - w + 8, y + 4, col, false);
        g.drawString(f, e.ahora, x - w + 8, y + 16, 0xFFE8F0F8, false);
        // la flecha: hacia dónde queda, desde donde se mira
        float a = (float) Math.toDegrees(Math.atan2(-(e.destino.getX() + 0.5 - p.getX()), e.destino.getZ() + 0.5 - p.getZ())) - p.getViewYRot(pt);
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(x - w + 13, y + 32, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(a));
        for (int i = 0; i < 5; i++)
            g.fill(-i, -4 + i, i + 1, -3 + i, col);
        g.fill(-1, 1, 2, 4, col);
        ms.popPose();
        g.drawString(f, metros, x - w + 22, y + 28, 0xFFB8C6D4, false);
        if (quedan >= 0) {
            String s = quedan / 60 + ":" + (quedan % 60 < 10 ? "0" : "") + quedan % 60;
            g.drawString(f, s, x - 6 - f.width(s), y + 28, quedan < 20 ? (p.tickCount / 5) % 2 == 0 ? 0xFFFF5A5A : 0xFFFFFFFF : 0xFFFFD84A, false);
        }
    }

    private static void titulo(GuiGraphics g, Font f, float pt) {
        float t = 110 - titulo + pt, a = Mth.clamp(Math.min(t / 12, (110 - t) / 25), 0, 1);
        int alfa = Math.round(a * 255), cx = g.guiWidth() / 2, y = g.guiHeight() / 4, col = COLORES[barrio];
        if (alfa < 8)
            return;
        String s = BARRIOS[barrio][0];
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(cx, y, 0);
        ms.scale(2.4f, 2.4f, 1);
        // al salir, las letras vienen movidas y se colocan
        int dx = t < 10 && (int) t % 2 == 0 ? 2 : 0;
        g.drawString(f, s, -f.width(s) / 2 + dx, 0, alfa / 3 << 24 | 0xFFFFFF, false);
        g.drawString(f, s, -f.width(s) / 2 - dx, 0, alfa << 24 | col, true);
        ms.popPose();
        int w = Math.round(f.width(s) * 1.2f * Mth.clamp(t / 16, 0, 1));
        g.fill(cx - w, y + 23, cx + w, y + 24, alfa << 24 | col);
        g.drawCenteredString(f, BARRIOS[barrio][1], cx, y + 29, alfa << 24 | 0xD8E4F0);
    }

    /** Para el teléfono: dónde queda algo, en metros. */
    static int metros(BlockPos b) {
        LocalPlayer p = Minecraft.getInstance().player;
        return p == null ? 0 : (int) Math.sqrt(b.distToCenterSqr(p.getX(), b.getY() + 0.5, p.getZ()));
    }

    static int multa() {
        return ficha.buscado * Busqueda.MULTA;
    }
}
