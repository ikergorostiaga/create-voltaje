package com.voltaje.espacio.client;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.CoheteMarcianoEntity;
import com.voltaje.espacio.luna.Luna;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.espacio.orbita.Orbita;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** El cohete visto por el jugador: la tecla de despegar, la cámara de lejos, el humo, el ruido, los temblores y los datos del vuelo. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class CoheteCliente {

    /** Si la tecla de saltar ya cuenta: antes hay que haberla soltado dentro del cohete. */
    private static boolean lista = false;
    /** La cámara que tenía antes de subir, para dejarla igual al bajar. */
    private static CameraType antes = null;
    private static CoheteLunarEntity ultimo;
    /** El fundido a negro al salir del mundo, de 0 a 1. */
    private static float negro = 0, negroAntes = 0;

    private CoheteCliente() {
    }

    static CoheteLunarEntity mio() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof CoheteLunarEntity c ? c : null;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused())
            return;
        CoheteLunarEntity c = mio();
        negroAntes = negro;
        float quiere = c != null && c.estado() == CoheteLunarEntity.SUBIENDO ? (float) Mth.clamp((c.getY() - 350) / 70, 0, 1) : 0;
        negro = quiere > negro ? quiere : Math.max(quiere, negro - 0.035f);
        if (c == null) {
            lista = false;
            // al cambiar de mundo se queda un momento sin cohete: la cámara no se toca hasta estar seguros
            if (antes != null && (ultimo == null || !ultimo.vuela())) {
                mc.options.setCameraType(antes);
                antes = null;
            }
            return;
        }
        ultimo = c;
        if (antes == null) {
            antes = mc.options.getCameraType();
            if (antes.isFirstPerson())
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        // se cuentan las pulsaciones, para que valga también un toque muy corto
        boolean pulsada = false;
        while (mc.options.keyJump.consumeClick())
            pulsada = true;
        if (c.estado() != CoheteLunarEntity.TIERRA)
            lista = false;
        else if (!lista)
            lista = !mc.options.keyJump.isDown();
        else if (pulsada && mc.screen == null)
            PacketDistributor.sendToServer(new Red.Despegue(c.getId(), 0));
        // posado, izquierda y derecha cambian el destino
        for (int lado : new int[] { -1, 1 })
            while ((lado < 0 ? mc.options.keyLeft : mc.options.keyRight).consumeClick())
                if (c.estado() == CoheteLunarEntity.TIERRA && mc.screen == null && c.destinos().size() > 1)
                    PacketDistributor.sendToServer(new Red.Despegue(c.getId(), lado));
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        CoheteLunarEntity c = mio();
        if (c != null)
            event.setDistance(Math.max(event.getDistance(), (c.vuela() ? 17 : 13) + (c instanceof CoheteMarcianoEntity ? 8 : 0)));
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        if (mio() != null)
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ humo, fuego y ruido

    /** Lo llama el cohete en cada tick. */
    public static void efectos(CoheteLunarEntity c) {
        float p = CoheteRenderer.potencia(c, c.ticks);
        // en las escenas de ayuda, ni ruido ni temblores
        boolean deVerdad = c.level() == Minecraft.getInstance().level;
        if (deVerdad && (c.estado() != CoheteLunarEntity.TIERRA && c.ticks == 1 || c.tickCount == 1 && c.vuela()))
            Minecraft.getInstance().getSoundManager().play(new Motor(c));
        if (p <= 0.01f)
            return;
        Level l = c.level();
        RandomSource r = l.random;
        double x = c.getX(), y = c.getY(), z = c.getZ();
        if (deVerdad)
            TemblorCliente.sumar(c.position().add(0, 5, 0), (c.estado() == CoheteLunarEntity.BAJANDO ? 0.35f : c.ticks < 100 || c.estado() == CoheteLunarEntity.CUENTA ? 1.1f : 0.5f) * p, 6, 40);
        boolean vacio = Luna.es(l) || Orbita.es(l), polvo = Astro.sinAire(l);
        double v = c.rapidez(), gordo = c instanceof CoheteMarcianoEntity ? 1.6 : c instanceof CoheteCargaEntity ? 0.7 : 1;
        for (int i = 0; i < 7 * p * gordo; i++) {
            double f = r.nextDouble();
            l.addParticle(ParticleTypes.FLAME, true, x + r.nextGaussian() * 0.35 * gordo, y - 1.5 + f * v, z + r.nextGaussian() * 0.35 * gordo, r.nextGaussian() * 0.05, -0.35 - r.nextDouble() * 0.3, r.nextGaussian() * 0.05);
            // sin aire no se queda el humo flotando
            if (!vacio)
                l.addParticle(r.nextInt(3) == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE, true, x + r.nextGaussian() * 0.5 * gordo, y - 3 + f * v, z + r.nextGaussian() * 0.5 * gordo,
                        r.nextGaussian() * 0.04, -0.1, r.nextGaussian() * 0.04);
        }
        if (Orbita.es(l))
            return;
        int suelo = l.getHeight(Heightmap.Types.MOTION_BLOCKING, c.getBlockX(), c.getBlockZ());
        double alto = y - suelo;
        if (alto > 16 || alto < -3)
            return;
        // el chorro choca contra el suelo y se abre en un anillo
        BlockState st = l.getBlockState(BlockPos.containing(x, suelo - 1, z));
        float cerca = (float) (1 - Math.max(0, alto) / 16) * p;
        for (int i = 0; i < 26 * cerca * gordo; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 1.2 + r.nextDouble() * 1.6, cx = Math.cos(a), cz = Math.sin(a), k = 0.25 + r.nextDouble() * 0.4;
            if (polvo || i % 5 == 0) {
                if (st.getRenderShape() != RenderShape.INVISIBLE)
                    l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), true, x + cx * d, suelo + 0.15, z + cz * d, cx * k * 14, 1.2 + r.nextDouble() * 2, cz * k * 14);
                if (polvo)
                    l.addParticle(vacio ? ParticleTypes.POOF : EspacioRegistro.POLVO.get(), true, x + cx * d, suelo + 0.2, z + cz * d, cx * k, 0.03, cz * k);
            } else
                l.addParticle(i % 3 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD, true, x + cx * d, suelo + 0.2, z + cz * d, cx * k, 0.03, cz * k);
        }
    }

    /** El rugido de los motores, que sube y baja con ellos. */
    private static class Motor extends AbstractTickableSoundInstance {

        private final CoheteLunarEntity c;

        Motor(CoheteLunarEntity c) {
            super(EspacioRegistro.SON_MOTOR.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.c = c;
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
            if (c.isRemoved() || c.estado() == CoheteLunarEntity.TIERRA) {
                stop();
                return;
            }
            x = c.getX();
            y = c.getY();
            z = c.getZ();
            float p = CoheteRenderer.potencia(c, c.ticks);
            volume = 0.01f + p * (Luna.es(c.level()) || Orbita.es(c.level()) ? 1.1f : 2.6f);
            pitch = 0.75f + 0.3f * p;
        }
    }

    // ------------------------------------------------------------------ la pantalla

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        float n = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), negroAntes, negro);
        if (n > 0.01f)
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), (int) (n * 255) << 24);
        CoheteLunarEntity c = mio();
        if (c == null || mc.options.hideGui)
            return;
        int w = 150, alto = 58, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFFE8EEF2);
        g.fill(x, y, x + w, y + alto, 0xE00C1018);
        g.fill(x, y, x + w, y + 12, 0xFFB8342A);
        g.drawString(mc.font, c.getDisplayName(), x + 5, y + 2, 0xFFFFFFFF, false);
        int gas = c.getGasolina(), pide = c.pide();
        Astro va = c.destino();
        g.drawString(mc.font, "Gasolina", x + 5, y + 16, 0xFFB8C8D0, false);
        String s = gas + " mB";
        g.drawString(mc.font, s, x + w - 5 - mc.font.width(s), y + 16, 0xFFFFFFFF, false);
        g.fill(x + 5, y + 26, x + w - 5, y + 30, 0xFF26343E);
        g.fill(x + 5, y + 26, x + 5 + (w - 10) * gas / c.capacidad(), y + 30, gas >= pide ? 0xFFE6A030 : 0xFFE04838);
        // lo que hace falta para el viaje elegido, contando la vuelta
        if (!c.vuela() && pide > 0) {
            int raya = x + 5 + (w - 11) * Math.min(pide, c.capacidad()) / c.capacidad();
            g.fill(raya, y + 25, raya + 1, y + 31, 0xFFFFFFFF);
        }
        int suelo = c.level().getHeight(Heightmap.Types.MOTION_BLOCKING, c.getBlockX(), c.getBlockZ());
        String uno, dos = null;
        switch (c.estado()) {
            case CoheteLunarEntity.CUENTA -> uno = "Despegue en " + Math.max(1, Mth.ceil((CoheteLunarEntity.TICKS_CUENTA - c.ticks) / 20f)) + "...";
            case CoheteLunarEntity.SUBIENDO, CoheteLunarEntity.BAJANDO -> {
                uno = "Altura: " + Math.max(0, Math.round(c.getY() - suelo)) + " m";
                dos = c.estado() == CoheteLunarEntity.SUBIENDO ? "Velocidad: " + Math.round(Math.abs(c.rapidez()) * 72) + " km/h"
                        : mc.options.keyUp.getTranslatedKeyMessage().getString() + mc.options.keyLeft.getTranslatedKeyMessage().getString() + mc.options.keyDown.getTranslatedKeyMessage().getString()
                                + mc.options.keyRight.getTranslatedKeyMessage().getString() + ": elegir dónde posarse";
            }
            default -> {
                uno = "[" + mc.options.keyJump.getTranslatedKeyMessage().getString() + "] " + (va == null ? "de aquí no sale" : va == Astro.TIERRA ? "volver a la Tierra" : "ir " + va.a());
                dos = c.destinos().size() > 1 ? "[" + mc.options.keyLeft.getTranslatedKeyMessage().getString() + "] [" + mc.options.keyRight.getTranslatedKeyMessage().getString() + "] cambiar destino"
                        : "[" + mc.options.keyShift.getTranslatedKeyMessage().getString() + "] bajar";
            }
        }
        g.drawString(mc.font, uno, x + 5, y + 35, 0xFF9FE8FF, false);
        if (dos != null)
            g.drawString(mc.font, mc.font.plainSubstrByWidth(dos, w - 8), x + 5, y + 46, 0xFFB8C8D0, false);
    }
}
