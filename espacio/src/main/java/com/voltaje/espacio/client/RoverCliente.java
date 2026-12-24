package com.voltaje.espacio.client;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.luna.Luna;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.rover.RoverEntity;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;

/** El rover visto por el jugador: la tecla del impulso, el ruido, las rodadas, el polvo y los datos en pantalla. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class RoverCliente {

    private static final String RODADA = VoltajeEspacio.MOD_ID + "_rodada";

    private RoverCliente() {
    }

    private static RoverEntity mio() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof RoverEntity r ? r : null;
    }

    /** Si el que conduce es este jugador y está pulsando la tecla de saltar. */
    public static boolean salta(LivingEntity piloto) {
        return piloto instanceof LocalPlayer p && p.input.jumping;
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        if (mio() != null)
            event.setDistance(Math.max(event.getDistance(), 6.5f));
    }

    /** Lo llama el rover en cada tick. */
    public static void efectos(RoverEntity r) {
        Minecraft mc = Minecraft.getInstance();
        Level l = r.level();
        if (l != mc.level)
            return;
        var datos = r.getPersistentData();
        if (r.isVehicle() && r.getEnergia() > 0 && !datos.getBoolean(RODADA + "suena")) {
            datos.putBoolean(RODADA + "suena", true);
            mc.getSoundManager().play(new Motor(r));
        }
        float v = Math.abs(r.rapidez());
        if (!r.onGround() || v < 0.02f || v > 3)
            return;
        BlockPos debajo = BlockPos.containing(r.getX(), r.getY() - 0.1, r.getZ());
        BlockState st = l.getBlockState(debajo);
        RandomSource azar = l.random;
        float rad = r.getYRot() * Mth.DEG_TO_RAD;
        Vec3 delante = new Vec3(-Mth.sin(rad), 0, Mth.cos(rad)), lado = new Vec3(Mth.cos(rad), 0, Mth.sin(rad));
        boolean polvo = st.is(Luna.POLVO);
        float anda = datos.getFloat(RODADA) + v;
        boolean marca = polvo && anda >= 0.62f;
        datos.putFloat(RODADA, marca || anda > 5 ? 0 : anda);
        for (int x = -1; x <= 1; x += 2) {
            Vec3 p = r.position().add(lado.scale(1.06 * x)).add(delante.scale(-1.06 * Math.signum(r.rapidez())));
            if (marca && l.getBlockState(BlockPos.containing(p.x, r.getY() - 0.1, p.z)).is(Luna.POLVO))
                l.addParticle(EspacioRegistro.RODADA.get(), true, p.x, r.getY() + 0.012 + azar.nextDouble() * 0.006, p.z, rad, 0, 1);
            // la tierra que levantan las ruedas de atrás
            if (st.getRenderShape() != RenderShape.INVISIBLE && azar.nextFloat() < v * (polvo ? 3 : 1)) {
                l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), p.x, r.getY() + 0.15, p.z, -delante.x * 3 * r.rapidez() * 5, 1.4, -delante.z * 3 * r.rapidez() * 5);
                if (polvo && azar.nextInt(2) == 0)
                    l.addParticle(ParticleTypes.POOF, p.x, r.getY() + 0.2, p.z, -delante.x * r.rapidez() * 0.4, 0.04, -delante.z * r.rapidez() * 0.4);
            }
        }
    }

    /** El zumbido de los seis motores, más agudo cuanto más corre. */
    private static class Motor extends AbstractTickableSoundInstance {

        private final RoverEntity r;

        Motor(RoverEntity r) {
            super(EspacioRegistro.SON_ROVER.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.r = r;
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
            if (r.isRemoved() || !r.isVehicle() || r.getEnergia() <= 0) {
                r.getPersistentData().putBoolean(RODADA + "suena", false);
                stop();
                return;
            }
            x = r.getX();
            y = r.getY();
            z = r.getZ();
            float v = Mth.clamp(Math.abs(r.rapidez()) / 0.4f, 0, 1.6f);
            volume += (0.12f + 0.5f * v - volume) * 0.15f;
            pitch += (0.65f + 0.6f * v - pitch) * 0.15f;
        }
    }

    // ------------------------------------------------------------------ la pantalla

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        RoverEntity r = mio();
        if (r == null || mc.options.hideGui)
            return;
        int w = 150, alto = 70, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFFE8EEF2);
        g.fill(x, y, x + w, y + alto, 0xE00C1018);
        g.fill(x, y, x + w, y + 12, 0xFFD08A1E);
        g.drawString(mc.font, r.getDisplayName(), x + 5, y + 2, 0xFFFFFFFF, false);
        String v = Math.round(Math.abs(r.rapidez()) * 72) + " km/h";
        g.drawString(mc.font, v, x + w - 5 - mc.font.width(v), y + 2, 0xFFFFFFFF, false);
        int e = r.getEnergia();
        fila(g, mc, x, y + 16, w, "Batería", Math.round(100f * e / RoverEntity.CAPACIDAD) + " %" + (r.alSol() && e < RoverEntity.CAPACIDAD ? "  sol" : ""), (float) e / RoverEntity.CAPACIDAD,
                e > RoverEntity.CAPACIDAD / 8 ? 0xFFFFC83C : 0xFFE04838);
        int a = r.getAire();
        fila(g, mc, x, y + 34, w, "Aire", Oxigeno.reloj(a), (float) a / RoverEntity.AIRE, a > 120 ? 0xFF59D8FF : 0xFFE04838);
        String t = "[" + mc.options.keyJump.getTranslatedKeyMessage().getString() + "] impulso  [" + mc.options.keyShift.getTranslatedKeyMessage().getString() + "] bajar";
        g.drawString(mc.font, mc.font.plainSubstrByWidth(t, w - 8), x + 5, y + 57, 0xFFB8C8D0, false);
    }

    private static void fila(GuiGraphics g, Minecraft mc, int x, int y, int w, String nombre, String valor, float lleno, int color) {
        g.drawString(mc.font, nombre, x + 5, y, 0xFFB8C8D0, false);
        g.drawString(mc.font, valor, x + w - 5 - mc.font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x + 5, y + 10, x + w - 5, y + 14, 0xFF26343E);
        g.fill(x + 5, y + 10, x + 5 + Math.round((w - 10) * lleno), y + 14, color);
    }
}
