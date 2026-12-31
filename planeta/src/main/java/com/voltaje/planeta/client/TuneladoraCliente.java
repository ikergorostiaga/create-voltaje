package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.Centro;
import com.voltaje.planeta.centro.TuneladoraEntity;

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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** La Tuneladora vista por el jugador: los ruidos, el humo, las piedras que saltan, la vista dentro de la lava y los datos del viaje. */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID, value = Dist.CLIENT)
public final class TuneladoraCliente {

    private static final String SUENA = VoltajePlaneta.MOD_ID + "_motor", TALADRA = VoltajePlaneta.MOD_ID + "_broca";

    private TuneladoraCliente() {
    }

    private static TuneladoraEntity mia() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof TuneladoraEntity t ? t : null;
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        if (mia() != null)
            event.setDistance(Math.max(event.getDistance(), mia().tela > 0.2f ? 20 : 9));
    }

    // ------------------------------------------------------------------ dentro de la lava

    /** Por los cristales de la cabina se ve a través de la lava, no solo una pared naranja. */
    @SubscribeEvent
    public static void niebla(ViewportEvent.RenderFog event) {
        if (mia() == null || event.getType() != FogType.LAVA)
            return;
        event.setNearPlaneDistance(-4);
        event.setFarPlaneDistance(22);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void fuego(RenderBlockScreenEffectEvent event) {
        if (event.getPlayer().getVehicle() instanceof TuneladoraEntity)
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ los de dentro

    private static float cabeza, cabezaAntes;

    /** Se inclinan con la máquina, alrededor de sus ojos (que es lo que ya se ha movido con ella). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alDibujar(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof TuneladoraEntity n))
            return;
        float pt = event.getPartialTick(), yaw = n.getViewYRot(pt), pitch = Mth.lerp(pt, n.xRotO, n.getXRot());
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(0, e.getEyeHeight(), 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.mulPose(Axis.XP.rotationDegrees(pitch));
        ms.mulPose(Axis.YP.rotationDegrees(yaw));
        ms.translate(0, -e.getEyeHeight(), 0);
        // la cabeza ya no tiene que agacharse lo que se ha inclinado la máquina
        cabeza = e.getXRot();
        cabezaAntes = e.xRotO;
        e.setXRot(cabeza - pitch);
        e.xRotO = cabezaAntes - pitch;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alAcabar(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof TuneladoraEntity))
            return;
        event.getPoseStack().popPose();
        e.setXRot(cabeza);
        e.xRotO = cabezaAntes;
    }

    // ------------------------------------------------------------------ los efectos

    /** Un punto de la máquina, en bloques desde su centro, llevado al mundo. */
    private static Vec3 punto(TuneladoraEntity t, double x, double y, double z) {
        return new Vec3(x, y, z).xRot(-t.getXRot() * Mth.DEG_TO_RAD).yRot(-t.getYRot() * Mth.DEG_TO_RAD).add(t.getX(), t.getY() + TuneladoraEntity.CENTRO, t.getZ());
    }

    /** Lo llama la máquina en cada tick. */
    public static void efectos(TuneladoraEntity t) {
        Minecraft mc = Minecraft.getInstance();
        Level l = t.level();
        RandomSource r = l.random;
        // dentro del túnel el humo taparía la cámara de quien la conduce
        boolean dentro = t.muerde() && t == mia();
        if (t.gas() && r.nextInt(dentro ? 9 : t.muerde() ? 1 : 3) == 0)
            for (int lado = -1; lado <= 1; lado += 2) {
                Vec3 p = punto(t, lado * 0.59, 1.25, -1.1);
                l.addParticle(t.muerde() && !dentro ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, p.x, p.y, p.z, r.nextGaussian() * 0.01, 0.07, r.nextGaussian() * 0.01);
            }
        if (t.muerde() && t.gas()) {
            double ancho = t.carbonado() ? 2 : 1.25;
            Vec3 frente = Vec3.directionFromRotation(t.getXRot(), t.getYRot());
            for (int i = 0; i < 7; i++) {
                double a = r.nextDouble() * Math.PI * 2, d = ancho * Math.sqrt(r.nextDouble());
                Vec3 p = punto(t, Math.cos(a) * d, -0.4 + Math.sin(a) * d, 1.6 + r.nextDouble() * 1.6);
                BlockState st = roca(l, p, frente);
                if (st == null)
                    continue;
                // las piedras salen despedidas hacia atrás, girando con la broca
                Vec3 v = punto(t, -Math.sin(a), Math.cos(a), -1.5).subtract(punto(t, 0, 0, 0)).scale(0.14);
                l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), p.x, p.y, p.z, v.x * 6, v.y * 6 + 1, v.z * 6);
                if (r.nextInt(4) == 0)
                    l.addParticle(ParticleTypes.LAVA, p.x, p.y, p.z, 0, 0, 0);
                if (r.nextInt(dentro ? 16 : 3) == 0)
                    l.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, p.y, p.z, v.x * 0.4, v.y * 0.4, v.z * 0.4);
            }
        }
        if (l != mc.level)
            return;
        var datos = t.getPersistentData();
        if (t.isVehicle() && t.getEnergia() > 0 && !datos.getBoolean(SUENA)) {
            datos.putBoolean(SUENA, true);
            mc.getSoundManager().play(new Ruido(t, false));
        }
        if (t.gas() && t.muerde() && !datos.getBoolean(TALADRA)) {
            datos.putBoolean(TALADRA, true);
            mc.getSoundManager().play(new Ruido(t, true));
        }
    }

    /** La roca que hay ahí delante, para que salten trocitos de ella. */
    private static BlockState roca(Level l, Vec3 p, Vec3 frente) {
        for (int i = 0; i < 3; i++) {
            BlockState st = l.getBlockState(BlockPos.containing(p.add(frente.scale(i * 0.8))));
            if (!st.isAir() && st.getFluidState().isEmpty())
                return st;
        }
        return null;
    }

    /** El motor o la broca mordiendo piedra. */
    private static class Ruido extends AbstractTickableSoundInstance {

        private final TuneladoraEntity t;
        private final boolean broca;

        Ruido(TuneladoraEntity t, boolean broca) {
            super(broca ? PlanetaRegistro.SON_BROCA.get() : PlanetaRegistro.SON_MOTOR.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.t = t;
            this.broca = broca;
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
            boolean sigue = !t.isRemoved() && t.isVehicle() && t.getEnergia() > 0 && (!broca || t.gas() && t.muerde());
            if (!sigue && (!broca || volume < 0.05f || t.isRemoved())) {
                t.getPersistentData().putBoolean(broca ? TALADRA : SUENA, false);
                stop();
                return;
            }
            x = t.getX();
            y = t.getY();
            z = t.getZ();
            float v = Mth.clamp(t.rapidez() / 0.26f, 0, 1.2f), g = t.giraBroca() / 38;
            volume += ((broca ? sigue ? 0.6f : 0 : 0.22f + 0.2f * Math.max(v, g)) - volume) * (broca ? 0.3f : 0.12f);
            pitch += ((broca ? t.carbonado() ? 1.12f : 0.95f : 0.75f + 0.35f * Math.max(v, g)) - pitch) * 0.1f;
        }
    }

    // ------------------------------------------------------------------ la pantalla

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        TuneladoraEntity t = mia();
        if (t == null || mc.level == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen())
            return;
        int w = 166, alto = 82, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFFE8EEF2);
        g.fill(x, y, x + w, y + alto, 0xE0140E0C);
        g.fill(x, y, x + w, y + 12, 0xFFD0701C);
        g.drawString(mc.font, mc.font.plainSubstrByWidth(t.getDisplayName().getString(), w - 60), x + 5, y + 2, 0xFFFFFFFF, false);
        String v = Math.round(t.rapidez() * 72) + " km/h";
        g.drawString(mc.font, v, x + w - 5 - mc.font.width(v), y + 2, 0xFFFFFFFF, false);
        int e = t.getEnergia(), b = t.getCarga(), n = TuneladoraEntity.HUECOS;
        fila(g, mc, x, y + 16, w, "Batería", Math.round(100f * e / TuneladoraEntity.CAPACIDAD) + " %", (float) e / TuneladoraEntity.CAPACIDAD, e > TuneladoraEntity.CAPACIDAD / 8 ? 0xFFFFC83C : 0xFFE04838);
        fila(g, mc, x, y + 34, w, "Bodega", b + " / " + n, (float) b / n, b < n - 4 ? 0xFFE8A050 : 0xFFE04838);
        // cuánto queda para llegar al otro mundo
        if (mc.level.dimension() == Level.OVERWORLD) {
            int bajo = mc.level.getMinBuildHeight(), queda = Math.max(0, Mth.floor(t.getY()) - bajo - 1);
            fila(g, mc, x, y + 52, w, "Al Centro de la Tierra", queda + " m", Mth.clamp(1 - queda / (float) (63 - bajo), 0, 1), 0xFFFF6A2C);
            g.drawString(mc.font, "Mira abajo y avanza: W", x + 5, y + 70, 0xFFC8B4A4, false);
        } else if (Centro.es(mc.level)) {
            int queda = Math.max(0, Centro.ALTO - 2 - Mth.floor(t.getY() + t.getBbHeight()));
            fila(g, mc, x, y + 52, w, "A la superficie", queda + " m", Mth.clamp(1 - queda / 200f, 0, 1), 0xFF6FD08A);
            g.drawString(mc.font, "Sube por la roca: W", x + 5, y + 70, 0xFFC8B4A4, false);
        } else {
            fila(g, mc, x, y + 52, w, "Altura", Mth.floor(t.getY()) + "", Mth.clamp((float) t.getY() / mc.level.getMaxBuildHeight(), 0, 1), 0xFF59D8FF);
            g.drawString(mc.font, "Avanza hacia donde miras: W", x + 5, y + 70, 0xFFC8B4A4, false);
        }
    }

    private static void fila(GuiGraphics g, Minecraft mc, int x, int y, int w, String nombre, String valor, float lleno, int color) {
        g.drawString(mc.font, nombre, x + 5, y, 0xFFD8C8BC, false);
        g.drawString(mc.font, valor, x + w - 5 - mc.font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x + 5, y + 10, x + w - 5, y + 14, 0xFF3A2C24);
        g.fill(x + 5, y + 10, x + 5 + Math.round((w - 10) * lleno), y + 14, color);
    }
}
