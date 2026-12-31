package com.voltaje.espacio.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.red.Red;
import com.voltaje.espacio.venus.Calor;
import com.voltaje.espacio.venus.GloboEntity;
import com.voltaje.espacio.venus.GondolaEntity;
import com.voltaje.espacio.venus.MantaEntity;
import com.voltaje.espacio.venus.Venus;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que se ve, se oye y se nota en Venus: la niebla de cada altura, el mar de nubes, los rayos, el calor en la pantalla y los datos de la góndola y del globo. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class VenusCliente {

    private static float rayo, rayoAntes;
    /** Dónde ha caído el último rayo dentro de las nubes. */
    private static double rayoX, rayoZ;
    private static boolean saltaba = false;
    private static Viento viento;
    /** El calor, poco a poco, para dibujarlo. */
    private static float calor, calorAntes;

    private VenusCliente() {
    }

    static float rayo(float pt) {
        return Mth.lerp(pt, rayoAntes, rayo);
    }

    /** Lo que brilla la nube en ese punto por el rayo que lleva dentro. */
    static float fogonazo(double x, double z) {
        if (rayo < 0.02f)
            return 0;
        double d = Mth.square(x - rayoX) + Mth.square(z - rayoZ);
        return d > 90 * 90 ? 0 : rayo * (float) Math.exp(-d / (34 * 34));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (mc.isPaused())
            return;
        palanca(mc, p);
        rayoAntes = rayo;
        rayo *= 0.74f;
        calorAntes = calor;
        ClientLevel l = mc.level;
        if (p == null || !Venus.es(l)) {
            calor = calorAntes = 0;
            Calor.ver(0);
            return;
        }
        calor += (Calor.visto() - calor) * 0.12f;
        if (viento == null || viento.isStopped())
            mc.getSoundManager().play(viento = new Viento());
        Vec3 ojos = mc.gameRenderer.getMainCamera().getPosition();
        RandomSource r = l.random;
        if (r.nextInt(ojos.y < Venus.CIMA ? 210 : 330) == 0) {
            rayo = 0.65f + r.nextFloat() * 0.35f;
            double a = r.nextDouble() * Math.PI * 2, d = 20 + r.nextDouble() * 130;
            rayoX = ojos.x + Math.cos(a) * d;
            rayoZ = ojos.z + Math.sin(a) * d;
            l.playLocalSound(rayoX, ojos.y + (ojos.y < Venus.NUBES ? 40 : -30), rayoZ, EspacioRegistro.SON_TRUENO_VENUS.get(), SoundSource.WEATHER, 6, 0.8f + r.nextFloat() * 0.3f, true);
        } else if (rayo > 0.1f && rayo < 0.4f && r.nextInt(4) == 0)
            // a veces repite
            rayo += 0.4f;
        aire(l, ojos, r);
    }

    /** Lo que flota en el aire: ceniza y chispas abajo, gotas de ácido en las nubes. */
    private static void aire(ClientLevel l, Vec3 ojos, RandomSource r) {
        boolean pocas = Minecraft.getInstance().options.particles().get().getId() != 0;
        for (int i = 0; i < (pocas ? 2 : 6); i++) {
            double x = ojos.x + r.nextGaussian() * 10, y = ojos.y + r.nextGaussian() * 6, z = ojos.z + r.nextGaussian() * 10;
            BlockPos b = BlockPos.containing(x, y, z);
            if (!l.isLoaded(b) || !l.getBlockState(b).isAir() || !l.canSeeSky(b))
                continue;
            if (y > Venus.NUBES && y < Venus.CIMA)
                l.addParticle(r.nextInt(3) == 0 ? ParticleTypes.FALLING_NECTAR : ParticleTypes.WHITE_ASH, x, y, z, 0, 0, 0);
            else if (y < Venus.NUBES)
                l.addParticle(r.nextInt(9) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.ASH, x, y, z, 0, 0.01, 0);
        }
    }

    // ------------------------------------------------------------------ la góndola y el globo

    private static void palanca(Minecraft mc, LocalPlayer p) {
        boolean salta = p != null && mc.screen == null && p.input.jumping;
        if (salta && !saltaba && p.getVehicle() instanceof GondolaEntity g)
            PacketDistributor.sendToServer(new Red.Palanca(g.getId()));
        saltaba = salta;
    }

    /** Lo llama la góndola en cada tick: al cruzar las nubes, los jirones pasan pegados a los cristales. */
    public static void gondola(GondolaEntity g) {
        if (!Venus.enNubes(g.level(), g.getY() + 1) || Math.abs(g.velocidad()) < 0.05)
            return;
        RandomSource r = g.level().random;
        for (int i = 0; i < 3; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            g.level().addParticle(ParticleTypes.CLOUD, true, g.getX() + Math.cos(a) * 2.1, g.getY() + 1.5 + Math.signum(g.velocidad()) * 2, g.getZ() + Math.sin(a) * 2.1, 0, -g.velocidad() * 0.5, 0);
        }
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && (p.getVehicle() instanceof GondolaEntity || p.getVehicle() instanceof GloboEntity || p.getVehicle() instanceof MantaEntity))
            event.setDistance(Math.max(event.getDistance(), p.getVehicle() instanceof GloboEntity ? 11 : 7.5f));
    }

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui)
            return;
        float c = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), calorAntes, calor);
        if (c > 45 && !p.isSpectator())
            sofoco(g, c, p.tickCount);
        if (p.getVehicle() instanceof GondolaEntity q)
            gondola(g, mc, q);
        else if (p.getVehicle() instanceof GloboEntity q)
            globo(g, mc, q);
    }

    /** Los bordes de la pantalla al rojo: más cuanto más calor, y latiendo cuando ya quema. */
    private static void sofoco(GuiGraphics g, float c, int ticks) {
        float f = (c - 45) / 55f, late = c > 80 ? 0.75f + 0.25f * Mth.sin(ticks * 0.35f) : 1;
        int a = (int) (Mth.clamp(f * late, 0, 1) * 150), color = a << 24 | 0xFF5A14, nada = 0x00FF5A14, w = g.guiWidth(), h = g.guiHeight(), n = h / 3;
        g.fillGradient(0, 0, w, n, color, nada);
        g.fillGradient(0, h - n, w, h, nada, color);
        // a los lados, a franjas: el degradado de Minecraft solo va de arriba abajo
        int lado = w / 7;
        for (int i = 0; i < lado; i += 3) {
            int k = (int) (a * 0.8f * (1 - i / (float) lado)) << 24 | 0xFF5A14;
            g.fill(i, 0, i + 3, h, k);
            g.fill(w - i - 3, 0, w - i, h, k);
        }
    }

    private static int marco(GuiGraphics g, Minecraft mc, int alto, String titulo, String derecha, int color) {
        int w = 150, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFFE8EEF2);
        g.fill(x, y, x + w, y + alto, 0xE00C1018);
        g.fill(x, y, x + w, y + 12, color);
        g.drawString(mc.font, titulo, x + 5, y + 2, 0xFFFFFFFF, false);
        g.drawString(mc.font, derecha, x + w - 5 - mc.font.width(derecha), y + 2, 0xFFFFFFFF, false);
        return x;
    }

    private static String grados(Minecraft mc, double y) {
        return Venus.es(mc.level) ? Venus.grados(y) + " °C" : "";
    }

    private static void gondola(GuiGraphics g, Minecraft mc, GondolaEntity q) {
        int alto = 62, x = marco(g, mc, alto, "Góndola", grados(mc, q.getY()), 0xFFB8821E), y = g.guiHeight() - alto - 8;
        double arriba = q.polea() - 3.9, abajo = q.fondo(), total = Math.max(1, arriba - abajo), queda = switch (q.viaje()) {
            case GondolaEntity.BAJA -> q.getY() - abajo;
            case GondolaEntity.SUBE -> arriba - q.getY();
            default -> 0;
        };
        // el cable, tumbado: a la izquierda el suelo y a la derecha la ciudad
        g.drawString(mc.font, "Suelo", x + 5, y + 17, 0xFFB8C8D0, false);
        String s = "Arriba";
        g.drawString(mc.font, s, x + 145 - mc.font.width(s), y + 17, 0xFFB8C8D0, false);
        g.fill(x + 5, y + 31, x + 145, y + 33, 0xFF5A6874);
        if (Venus.es(mc.level)) {
            int n0 = x + 5 + (int) (140 * Mth.clamp((Venus.NUBES - abajo) / total, 0, 1)), n1 = x + 5 + (int) (140 * Mth.clamp((Venus.CIMA - abajo) / total, 0, 1));
            g.fill(n0, y + 28, n1, y + 36, 0x90E8C060);
        }
        int aqui = x + 5 + (int) (140 * Mth.clamp((q.getY() - abajo) / total, 0, 1));
        g.fill(aqui - 3, y + 28, aqui + 3, y + 36, 0xFFFFC83C);
        g.drawString(mc.font, q.viaje() == GondolaEntity.PARADA ? "Parada" : (q.viaje() == GondolaEntity.BAJA ? "Bajando" : "Subiendo") + ": " + Math.max(1, Math.round(queda / GondolaEntity.RAPIDEZ / 20)) + " s",
                x + 5, y + 40, 0xFFFFFFFF, false);
        g.drawString(mc.font, "[" + mc.options.keyJump.getTranslatedKeyMessage().getString() + "] " + (q.viaje() != GondolaEntity.PARADA ? "parar" : q.getY() > (arriba + abajo) / 2 ? "bajar" : "subir"), x + 5, y + 51, 0xFFB8C8D0, false);
    }

    private static void globo(GuiGraphics g, Minecraft mc, GloboEntity q) {
        int alto = 62, x = marco(g, mc, alto, "Globo", Venus.es(mc.level) ? grados(mc, q.getY()) : "Y " + Mth.floor(q.getY()), 0xFFC0503A), y = g.guiHeight() - alto - 8, e = q.getEnergia();
        g.drawString(mc.font, "Batería", x + 5, y + 16, 0xFFB8C8D0, false);
        String s = Math.round(100f * e / GloboEntity.CAPACIDAD) + " %";
        g.drawString(mc.font, s, x + 145 - mc.font.width(s), y + 16, 0xFFFFFFFF, false);
        g.fill(x + 5, y + 26, x + 145, y + 30, 0xFF26343E);
        g.fill(x + 5, y + 26, x + 5 + Math.round(140f * e / GloboEntity.CAPACIDAD), y + 30, e > GloboEntity.CAPACIDAD / 8 ? 0xFFFFC83C : 0xFFE04838);
        g.drawString(mc.font, "[" + mc.options.keyJump.getTranslatedKeyMessage().getString() + "] sube", x + 5, y + 37, 0xFFB8C8D0, false);
        g.drawString(mc.font, mc.font.plainSubstrByWidth("[" + mc.options.keySprint.getTranslatedKeyMessage().getString() + "] baja", 140), x + 5, y + 48, 0xFFB8C8D0, false);
    }

    /** El calor del cuerpo, debajo del aire del traje. Lo llama OxigenoHud. */
    static void calor(GuiGraphics g, Minecraft mc, LocalPlayer p, int x, int y, int w) {
        float c = Calor.visto();
        int fuera = Venus.grados(p.getY());
        boolean fresco = Calor.refugiado(p);
        int color = c >= 75 ? p.tickCount / 6 % 2 == 0 ? 0xFFFFFFFF : 0xFFFF5A4A : c >= 45 ? 0xFFFFB84A : 0xFFFFE07A;
        g.fill(x - 1, y - 1, x + w + 1, y + 21, 0xFF8C98A6);
        g.fill(x, y, x + w, y + 20, 0xE0101820);
        g.drawString(mc.font, fresco ? "Fresco" : "Calor", x + 5, y + 3, fresco ? 0xFF6FE08A : 0xFFB8C8D0, false);
        String s = fuera + " °C";
        g.drawString(mc.font, s, x + w - 5 - mc.font.width(s), y + 3, fuera > 60 ? 0xFFFF9A4A : 0xFF9CE8FF, false);
        g.fill(x + 5, y + 13, x + w - 5, y + 17, 0xFF26343E);
        g.fill(x + 5, y + 13, x + 5 + Math.round((w - 10) * c / 100), y + 17, color);
    }

    // ------------------------------------------------------------------ las nubes y la niebla

    /** El mar de nubes, después de lo sólido y antes de los cristales y los bichos. */
    @SubscribeEvent
    public static void nubes(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS || !Venus.es(mc.level))
            return;
        PoseStack ms = new PoseStack();
        ms.mulPose(event.getModelViewMatrix());
        CieloVenus.nubes(mc.level, ms, event.getCamera().getPosition(), event.getPartialTick().getGameTimeDeltaPartialTick(false), mc.gameRenderer.getRenderDistance());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void niebla(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.NONE || !Venus.es(Minecraft.getInstance().level))
            return;
        double y = event.getCamera().getPosition().y;
        float en = CieloVenus.dentro(y), arriba = CieloVenus.encima(y), lejos = event.getFarPlaneDistance();
        if (arriba >= 1 && en <= 0)
            return;
        float baja = Math.min(lejos, event.getMode() == FogRenderer.FogMode.FOG_SKY ? 60 : 130), hasta = (float) Math.exp(Mth.lerp(en, Math.log(arriba > 0 ? lejos : baja), Math.log(15)));
        event.setFarPlaneDistance(hasta);
        event.setNearPlaneDistance(Mth.lerp(en, hasta * 0.12f, 0.2f));
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor event) {
        if (!Venus.es(Minecraft.getInstance().level) || event.getCamera().getFluidInCamera() != FogType.NONE)
            return;
        float[] c = CieloVenus.niebla(Minecraft.getInstance().level, event.getCamera().getPosition().y, (float) event.getPartialTick());
        event.setRed(c[0]);
        event.setGreen(c[1]);
        event.setBlue(c[2]);
    }

    /** El viento, que abajo es un rugido sordo y arriba un silbido. */
    private static final class Viento extends AbstractTickableSoundInstance {

        Viento() {
            super(EspacioRegistro.SON_VIENTO_VENUS.get(), SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            looping = true;
            relative = true;
            attenuation = Attenuation.NONE;
            volume = 0.01f;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            LocalPlayer p = Minecraft.getInstance().player;
            if (p == null || !Venus.es(p.level())) {
                stop();
                return;
            }
            float quiere = (p.getY() < Venus.CIMA ? 0.42f : 0.2f) * (p.level().canSeeSky(BlockPos.containing(p.getEyePosition())) ? 1 : 0.35f);
            volume += (quiere - volume) * 0.04f;
            pitch += ((p.getY() < Venus.NUBES ? 0.65f : p.getY() < Venus.CIMA ? 0.9f : 1.15f) - pitch) * 0.05f;
        }
    }
}
