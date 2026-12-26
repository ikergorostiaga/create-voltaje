package com.voltaje.espacio.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.shaders.FogShape;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.marte.Marte;
import com.voltaje.espacio.marte.TerraformadorBlockEntity;
import com.voltaje.espacio.marte.TormentaMarciana;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo que se ve, se oye y se nota en Marte: la tormenta de polvo, su viento y los remolinos que cruzan el desierto. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class MarteCliente {

    /** La tormenta poco a poco, y cuánto está uno a la intemperie (de 0 a 1). */
    private static float fuerza, fuerzaAntes, fuera, fueraAntes;
    /** Cuánto está uno dentro de una zona terraformada (de 0 a 1): el cielo se vuelve azul y la tormenta casi no entra. */
    private static float verde, verdeAntes;
    /** El fogonazo de un rayo seco dentro de la nube de polvo. */
    private static float rayo = 0, rayoAntes = 0;
    private static Viento viento;
    private static final List<Remolino> REMOLINOS = new ArrayList<>();

    /** Un remolino de polvo que va por ahí: dónde está, hacia dónde va y lo que le queda. */
    private static final class Remolino {
        double x, z, vx, vz;
        float alto, vuelta;
        int queda;
    }

    private MarteCliente() {
    }

    /** La fuerza de la tormenta para dibujar el cielo. */
    static float fuerza(float pt) {
        return Mth.lerp(pt, fuerzaAntes, fuerza);
    }

    static float verde(float pt) {
        return Mth.lerp(pt, verdeAntes, verde);
    }

    static float rayo(float pt) {
        return Mth.lerp(pt, rayoAntes, rayo);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused())
            return;
        LocalPlayer p = mc.player;
        ClientLevel l = mc.level;
        fuerzaAntes = fuerza;
        fueraAntes = fuera;
        rayoAntes = rayo;
        verdeAntes = verde;
        rayo *= 0.72f;
        if (p == null || !Marte.es(l)) {
            fuerza = fuera = verde = verdeAntes = 0;
            REMOLINOS.clear();
            TormentaMarciana.ver(0, 0);
            return;
        }
        Vec3 ojos = mc.gameRenderer.getMainCamera().getPosition();
        verde = Mth.clamp(verde + (l.getBiome(BlockPos.containing(ojos)).is(TerraformadorBlockEntity.VERDE) ? 0.02f : -0.02f), 0, 1);
        fuerza += Mth.clamp(TormentaMarciana.fuerza(l) * (1 - 0.85f * verde) - fuerza, -0.02f, 0.02f);
        fuera = Mth.clamp(fuera + (l.canSeeSky(BlockPos.containing(ojos)) ? 0.06f : -0.06f), 0, 1);
        remolinos(l, p);
        if (fuerza < 0.02f)
            return;
        if (viento == null || viento.isStopped())
            mc.getSoundManager().play(viento = new Viento());
        polvo(l, ojos);
        RandomSource r = l.random;
        if (fuerza > 0.6f && r.nextInt(260) == 0) {
            rayo = 0.6f + r.nextFloat() * 0.4f;
            l.playLocalSound(ojos.x + r.nextGaussian() * 30, ojos.y + 20, ojos.z + r.nextGaussian() * 30, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.5f * fuera + 0.4f, 0.55f, true);
        }
        // el viento empuja; agachado se aguanta mejor
        if (!p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying && TormentaMarciana.azota(p)) {
            double f = fuerza * (p.isCrouching() ? 0.003 : p.onGround() ? 0.011 : 0.006) * (0.75 + 0.35 * Math.sin(p.tickCount * 0.09));
            p.setDeltaMovement(p.getDeltaMovement().add(TormentaMarciana.viento(l).scale(f)));
        }
    }

    /** Polvo que pasa volando alrededor. */
    private static void polvo(ClientLevel l, Vec3 ojos) {
        RandomSource r = l.random;
        Vec3 v = TormentaMarciana.viento(l);
        int cuantas = Math.round(34 * fuerza * (Minecraft.getInstance().options.particles().get().getId() == 0 ? 1 : 0.4f));
        for (int i = 0; i < cuantas; i++) {
            double lado = r.nextGaussian() * 12, atras = -r.nextDouble() * 18 + 3;
            double x = ojos.x + v.x * atras - v.z * lado, z = ojos.z + v.z * atras + v.x * lado, y = ojos.y + r.nextGaussian() * 4.5;
            BlockPos b = BlockPos.containing(x, y, z);
            if (!l.isLoaded(b) || !l.canSeeSky(b))
                continue;
            double k = 0.75 + r.nextDouble() * 0.7;
            l.addParticle(EspacioRegistro.POLVO.get(), true, x, y, z, v.x * k + r.nextGaussian() * 0.06, r.nextGaussian() * 0.03, v.z * k + r.nextGaussian() * 0.06);
        }
    }

    /** Los remolinos de polvo: salen de día, con buen tiempo, y dan unas vueltas por el llano. */
    private static void remolinos(ClientLevel l, LocalPlayer p) {
        RandomSource r = l.random;
        if (REMOLINOS.size() < 2 && fuerza < 0.1f && verde < 0.1f && r.nextInt(700) == 0 && com.voltaje.clima.Ambiente.deDia(l)) {
            Remolino n = new Remolino();
            double a = r.nextDouble() * Math.PI * 2, d = 26 + r.nextDouble() * 34, b = r.nextDouble() * Math.PI * 2;
            n.x = p.getX() + Math.cos(a) * d;
            n.z = p.getZ() + Math.sin(a) * d;
            n.vx = Math.cos(b) * 0.09;
            n.vz = Math.sin(b) * 0.09;
            n.alto = 9 + r.nextFloat() * 13;
            n.queda = 420 + r.nextInt(400);
            nacer(n);
        }
        REMOLINOS.removeIf(n -> --n.queda <= 0 || p.distanceToSqr(n.x, p.getY(), n.z) > 90 * 90);
        for (Remolino n : REMOLINOS) {
            n.x += n.vx + Math.sin(n.queda * 0.031) * 0.05;
            n.z += n.vz + Math.cos(n.queda * 0.027) * 0.05;
            BlockPos b = BlockPos.containing(n.x, 0, n.z);
            if (!l.isLoaded(b))
                continue;
            int suelo = l.getHeight(Heightmap.Types.MOTION_BLOCKING, b.getX(), b.getZ());
            n.vuelta += 0.5f;
            float vivo = Math.min(1, n.queda / 60f);
            for (int i = 0; i < 9; i++) {
                float h = r.nextFloat(), radio = (0.35f + h * h * 2.4f) * vivo, a = n.vuelta + h * 9 + i * 0.7f;
                double cx = Mth.cos(a), cz = Mth.sin(a);
                l.addParticle(EspacioRegistro.POLVO.get(), true, n.x + cx * radio, suelo + h * n.alto * vivo, n.z + cz * radio,
                        -cz * (0.16 + 0.1 * radio) + n.vx, 0.1 + 0.08 * h, cx * (0.16 + 0.1 * radio) + n.vz);
            }
        }
    }

    private static void nacer(Remolino n) {
        REMOLINOS.add(n);
    }

    // ------------------------------------------------------------------ la niebla

    /** Cuánto tapa el polvo: dentro de una base se ve bien, pero por las ventanas no. */
    private static float tapa(float pt) {
        float f = fuerza(pt);
        return f <= 0 ? 0 : f * (0.35f + 0.65f * Mth.lerp(pt, fueraAntes, fuera));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void niebla(ViewportEvent.RenderFog event) {
        float t = tapa((float) event.getPartialTick());
        if (t <= 0.01f || event.getType() != FogType.NONE || !Marte.es(Minecraft.getInstance().level))
            return;
        boolean cielo = event.getMode() == FogRenderer.FogMode.FOG_SKY;
        // cada vez más cerca, pero rápido al principio: así se ve llegar el muro de polvo
        float lejos = (float) Math.exp(Mth.lerp(Math.sqrt(t), Math.log(Math.max(32, event.getFarPlaneDistance())), Math.log(cielo ? 14 : 20)));
        event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), lejos));
        event.setNearPlaneDistance(Mth.lerp(t, event.getNearPlaneDistance(), 0.5f));
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor event) {
        float pt = (float) event.getPartialTick(), t = tapa(pt), r = rayo(pt);
        if (t <= 0.01f || !Marte.es(Minecraft.getInstance().level))
            return;
        float[] c = CieloMarciano.tormenta(Minecraft.getInstance().level, pt);
        event.setRed(Math.min(1, Mth.lerp(t, event.getRed(), c[0]) + r * 0.5f));
        event.setGreen(Math.min(1, Mth.lerp(t, event.getGreen(), c[1]) + r * 0.42f));
        event.setBlue(Math.min(1, Mth.lerp(t, event.getBlue(), c[2]) + r * 0.36f));
    }

    /** El rugido del viento, más flojo bajo techo. */
    private static final class Viento extends AbstractTickableSoundInstance {

        Viento() {
            super(EspacioRegistro.SON_VIENTO.get(), SoundSource.WEATHER, SoundInstance.createUnseededRandom());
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
            if (fuerza <= 0.005f) {
                stop();
                return;
            }
            boolean dentro = Minecraft.getInstance().player != null && Minecraft.getInstance().player.getVehicle() instanceof CoheteLunarEntity;
            volume = Math.max(0.01f, fuerza * (dentro ? 0.4f : 0.3f + 0.7f * fuera));
            pitch = 0.85f + 0.2f * fuerza;
        }
    }
}
