package com.voltaje.client;

import com.voltaje.Voltaje;
import com.voltaje.sonido.VoltajeSonidos;
import com.voltaje.viaje.ViajeroEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

/** Lo que nota el que viaja por los tubos: el viento, la vista que se abre con la velocidad y la cámara que gira en las curvas. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class ViajeCliente {

    private static ViajeroEntity actual;
    private static float rumbo, porGirar;

    private ViajeCliente() {
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.isPaused())
            return;
        if (!(p.getVehicle() instanceof ViajeroEntity v)) {
            actual = null;
            return;
        }
        if (v != actual) {
            // al entrar, mira hacia donde va
            actual = v;
            rumbo = v.giro(p.getYRot());
            porGirar = Mth.wrapDegrees(rumbo - p.getYRot());
            mc.getSoundManager().play(new Viento(v));
            // dentro del tubo no se puede bajar: fuera el aviso de "pulsa para bajarte"
            mc.gui.setOverlayMessage(Component.empty(), false);
        }
        float nuevo = v.giro(rumbo);
        porGirar += Mth.wrapDegrees(nuevo - rumbo);
        rumbo = nuevo;
        float d = porGirar * 0.28f;
        porGirar -= d;
        p.setYRot(p.getYRot() + d);
        // el aire, que se queda atrás
        if (v.prisa() > 0.4f && p.level().random.nextInt(2) == 0) {
            Vec3 r = v.rumbo(), c = v.position().add(r.scale(5)).add(p.getRandom().nextGaussian() * 0.22, p.getRandom().nextGaussian() * 0.22, p.getRandom().nextGaussian() * 0.22);
            p.level().addParticle(ParticleTypes.CLOUD, c.x, c.y, c.z, -r.x * 0.1, -r.y * 0.1, -r.z * 0.1);
        }
    }

    @SubscribeEvent
    public static void vista(ComputeFovModifierEvent event) {
        if (event.getPlayer().getVehicle() instanceof ViajeroEntity v)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + 0.3f * v.prisa()));
    }

    /** El viento, más fuerte cuanto más rápido. */
    private static class Viento extends AbstractTickableSoundInstance {

        private final ViajeroEntity v;

        Viento(ViajeroEntity v) {
            super(VoltajeSonidos.TUBO_VIENTO.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            this.v = v;
            looping = true;
            volume = 0.05f;
            x = v.getX();
            y = v.getY();
            z = v.getZ();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            if (v.isRemoved()) {
                stop();
                return;
            }
            x = v.getX();
            y = v.getY();
            z = v.getZ();
            volume = 0.1f + 0.8f * v.prisa();
            pitch = 0.7f + 0.5f * v.prisa();
        }
    }
}
