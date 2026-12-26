package com.voltaje.espacio.client;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.europa.BatiscafoEntity;
import com.voltaje.espacio.europa.Europa;
import com.voltaje.espacio.europa.LeviatanEntity;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** El batiscafo visto por el jugador: las teclas de subir y bajar, el arpón, las burbujas, el ruido y los datos con su sónar. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class BatiscafoCliente {

    private static final String SUENA = VoltajeEspacio.MOD_ID + "_batiscafo";
    /** El radio del sónar en pantalla. */
    private static final int RADAR = 34;

    private BatiscafoCliente() {
    }

    private static BatiscafoEntity mio() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof BatiscafoEntity b ? b : null;
    }

    /** 1 para subir y -1 para bajar, si el que conduce es este jugador. */
    public static int vertical(LivingEntity piloto) {
        return piloto instanceof LocalPlayer p ? (p.input.jumping ? 1 : 0) - (Minecraft.getInstance().options.keySprint.isDown() ? 1 : 0) : 0;
    }

    /** Le pide al servidor que funda el hielo que no le deja pasar. */
    public static void fundir(BatiscafoEntity b, Vec3 lado, int sube) {
        b.calor = 8;
        PacketDistributor.sendToServer(new Red.Batiscafo(b.getId(), BatiscafoEntity.FUNDE, new Vec3(lado.x, sube, lado.z)));
    }

    /** Clic izquierdo: el arpón. */
    @SubscribeEvent
    public static void alPulsar(InputEvent.InteractionKeyMappingTriggered event) {
        BatiscafoEntity b = mio();
        if (b == null || !event.isAttack())
            return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (b.getFirstPassenger() == Minecraft.getInstance().player)
            PacketDistributor.sendToServer(new Red.Batiscafo(b.getId(), BatiscafoEntity.DISPARA, Vec3.ZERO));
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        if (mio() != null)
            event.setDistance(Math.max(event.getDistance(), 7));
    }

    /** Lo llama el batiscafo en cada tick, con lo que se ha movido. */
    public static void efectos(BatiscafoEntity b, double dx, double dy, double dz) {
        Minecraft mc = Minecraft.getInstance();
        Level l = b.level();
        if (l != mc.level)
            return;
        var datos = b.getPersistentData();
        if (b.isVehicle() && b.getEnergia() > 0 && !datos.getBoolean(SUENA)) {
            datos.putBoolean(SUENA, true);
            mc.getSoundManager().play(new Motor(b));
        }
        if (!b.isInWater())
            return;
        RandomSource r = l.random;
        float rad = b.getYRot() * Mth.DEG_TO_RAD;
        double v = Math.sqrt(dx * dx + dy * dy + dz * dz);
        // las burbujas de las cuatro hélices
        for (int lado = -1; lado <= 1; lado += 2) {
            if (r.nextDouble() < v * 6) {
                Vec3 p = b.position().add(new Vec3(1.28 * lado, 0.56, -1.6).yRot(-rad));
                l.addParticle(ParticleTypes.BUBBLE, p.x + r.nextGaussian() * 0.12, p.y + r.nextGaussian() * 0.12, p.z + r.nextGaussian() * 0.12, -dx * 0.8, -dy * 0.8 + 0.02, -dz * 0.8);
            }
            if (Math.abs(dy) > 0.02 && r.nextBoolean()) {
                Vec3 p = b.position().add(new Vec3(1.28 * lado, 0.5, 0.4).yRot(-rad));
                l.addParticle(ParticleTypes.BUBBLE, p.x, p.y, p.z, 0, -Math.signum(dy) * 0.25, 0);
            }
        }
        // el agua de su alrededor, llena de motas que brillan en los focos
        if (b.faros() && r.nextInt(3) == 0) {
            Vec3 p = b.position().add(new Vec3(r.nextGaussian() * 2.5, 1.2 + r.nextGaussian(), 3 + r.nextDouble() * 6).yRot(-rad));
            l.addParticle(ParticleTypes.UNDERWATER, p.x, p.y, p.z, 0, 0, 0);
        }
        if (b.roto() && r.nextInt(2) == 0)
            l.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, b.getX() + r.nextGaussian() * 0.4, b.getY() + 1.8, b.getZ() + r.nextGaussian() * 0.4, 0, 0.2, 0);
    }

    /** El ronroneo de los motores debajo del agua. */
    private static class Motor extends AbstractTickableSoundInstance {

        private final BatiscafoEntity b;

        Motor(BatiscafoEntity b) {
            super(EspacioRegistro.SON_BATISCAFO.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.b = b;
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
            if (b.isRemoved() || !b.isVehicle() || b.getEnergia() <= 0) {
                b.getPersistentData().putBoolean(SUENA, false);
                stop();
                return;
            }
            x = b.getX();
            y = b.getY();
            z = b.getZ();
            float v = Mth.clamp(b.rapidez() / 0.34f, 0, 1.4f);
            volume += (0.16f + 0.42f * v - volume) * 0.12f;
            pitch += (0.7f + 0.5f * v - pitch) * 0.12f;
        }
    }

    // ------------------------------------------------------------------ la pantalla

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        BatiscafoEntity b = mio();
        if (b == null || mc.options.hideGui)
            return;
        float pt = delta.getGameTimeDeltaPartialTick(false);
        int w = 166, alto = 98, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFFE8EEF2);
        g.fill(x, y, x + w, y + alto, 0xE00A1220);
        g.fill(x, y, x + w, y + 12, 0xFF1E78B4);
        g.drawString(mc.font, b.getDisplayName(), x + 5, y + 2, 0xFFFFFFFF, false);
        String v = Math.round(b.rapidez() * 72) + " km/h";
        g.drawString(mc.font, v, x + w - 5 - mc.font.width(v), y + 2, 0xFFFFFFFF, false);
        int e = b.getEnergia(), c = b.getVida(), a = b.getAire();
        fila(g, mc, x, y + 16, w, "Batería", Math.round(100f * e / BatiscafoEntity.CAPACIDAD) + " %" + (b.sobreFumarola() && e < BatiscafoEntity.CAPACIDAD ? "  fumarola" : ""), (float) e / BatiscafoEntity.CAPACIDAD,
                e > BatiscafoEntity.CAPACIDAD / 8 ? 0xFFFFC83C : 0xFFE04838);
        fila(g, mc, x, y + 34, w, "Casco", c > 0 ? c + " %" : "¡Roto!", c / (float) BatiscafoEntity.CASCO, c > 35 ? 0xFF6FD08A : 0xFFE04838);
        fila(g, mc, x, y + 52, w, "Aire", Oxigeno.reloj(a), (float) a / BatiscafoEntity.AIRE, a > 120 ? 0xFF59D8FF : 0xFFE04838);
        double hondo = Europa.es(b.level()) ? Europa.hondura(b.level(), b.getY()) : b.isInWater() ? Math.max(0, b.level().getSeaLevel() - b.getY()) : 0;
        g.drawString(mc.font, "Hondura", x + 5, y + 71, 0xFFB8C8D0, false);
        String h = Math.round(hondo) + " m";
        g.drawString(mc.font, h, x + w - 5 - mc.font.width(h), y + 71, 0xFFFFFFFF, false);
        String t = mc.options.keyJump.getTranslatedKeyMessage().getString() + ": sube   " + mc.options.keySprint.getTranslatedKeyMessage().getString() + ": baja";
        g.drawString(mc.font, mc.font.plainSubstrByWidth(t, w - 8), x + 5, y + 84, 0xFFB8C8D0, false);
        radar(g, mc, b, x + w - RADAR - 2, y - RADAR - 8, pt);
    }

    private static void fila(GuiGraphics g, Minecraft mc, int x, int y, int w, String nombre, String valor, float lleno, int color) {
        g.drawString(mc.font, nombre, x + 5, y, 0xFFB8C8D0, false);
        g.drawString(mc.font, valor, x + w - 5 - mc.font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x + 5, y + 10, x + w - 5, y + 14, 0xFF26343E);
        g.fill(x + 5, y + 10, x + 5 + Math.round((w - 10) * lleno), y + 14, color);
    }

    /** El sónar: lo que hay alrededor, con el morro hacia arriba. Rojo, lo que muerde; más claro si está por encima y con raya si está por debajo. */
    private static void radar(GuiGraphics g, Minecraft mc, BatiscafoEntity b, int cx, int cy, float pt) {
        disco(g, cx, cy, RADAR + 2, 0xFFE8EEF2);
        disco(g, cx, cy, RADAR + 1, 0xFF0A1220);
        boolean anda = b.getEnergia() > 0 && b.isInWater();
        disco(g, cx, cy, RADAR, anda ? 0xFF06281E : 0xFF10161C);
        if (!anda)
            return;
        aro(g, cx, cy, RADAR / 2, 0xFF125A3E);
        aro(g, cx, cy, RADAR, 0xFF1C8A5C);
        g.fill(cx - RADAR, cy, cx + RADAR, cy + 1, 0xFF0F4632);
        g.fill(cx, cy - RADAR, cx + 1, cy + RADAR, 0xFF0F4632);
        // la raya que da vueltas, con su estela
        float giro = (b.tickCount + pt) * 0.09f;
        for (int k = 0; k < 14; k++) {
            float a = giro - k * 0.045f;
            int color = 14 - k << 4 << 24 | 0x38FF9C;
            for (int d = 2; d < RADAR; d += 1) {
                int px = cx + Math.round(Mth.sin(a) * d), py = cy - Math.round(Mth.cos(a) * d);
                g.fill(px, py, px + 1, py + 1, color);
            }
        }
        float rad = b.getYRot() * Mth.DEG_TO_RAD;
        for (var e : b.level().getEntities(b, b.getBoundingBox().inflate(BatiscafoEntity.SONAR), q -> q instanceof LivingEntity v && v.isAlive() && q.isInWater() && q.getVehicle() != b)) {
            Vec3 d = e.getPosition(pt).subtract(b.getPosition(pt));
            double lado = -(d.x * Mth.cos(rad) + d.z * Mth.sin(rad)), delante = -Mth.sin(rad) * d.x + Mth.cos(rad) * d.z, lejos = Math.sqrt(lado * lado + delante * delante);
            if (lejos > BatiscafoEntity.SONAR)
                continue;
            int px = cx + (int) Math.round(lado / BatiscafoEntity.SONAR * RADAR), py = cy - (int) Math.round(delante / BatiscafoEntity.SONAR * RADAR), t = e instanceof LeviatanEntity ? 3 : 1;
            // se enciende al pasarle la raya por encima y se va apagando
            float hace = Mth.positiveModulo(giro - (float) Mth.atan2(lado, delante), Mth.TWO_PI) / Mth.TWO_PI;
            int fuerza = 255 - Math.round(hace * 150);
            int color = fuerza << 24 | (e instanceof Enemy ? 0xFF5040 : 0x9CE8FF);
            g.fill(px - t, py - t, px + t + 1, py + t + 1, color);
            if (Math.abs(d.y) > 6)
                g.fill(px - t, d.y > 0 ? py - t - 2 : py + t + 2, px + t + 1, d.y > 0 ? py - t - 1 : py + t + 3, color);
        }
        g.fill(cx - 1, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
        int f = fondo(b);
        if (f >= 0) {
            String s = "Fondo a " + f + " m";
            g.drawString(mc.font, s, cx - RADAR - 8 - mc.font.width(s), cy + RADAR - 8, 0xFF9CE8D0, true);
        }
    }

    /** Lo que hay hasta el fondo, en metros, o -1 si no se llega a ver. (El juego del jugador solo conoce la altura del hielo de arriba.) */
    private static int fondo(BatiscafoEntity b) {
        BlockPos.MutableBlockPos p = b.blockPosition().mutable();
        for (int n = 0; n < 160 && p.getY() >= b.level().getMinBuildHeight(); n++, p.move(0, -1, 0))
            if (b.level().getBlockState(p).blocksMotion())
                return n;
        return -1;
    }

    private static void disco(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int y = -r; y <= r; y++) {
            int w = (int) Math.sqrt(r * r - y * y + 0.5);
            g.fill(cx - w, cy + y, cx + w + 1, cy + y + 1, color);
        }
    }

    private static void aro(GuiGraphics g, int cx, int cy, int r, int color) {
        int n = r * 7;
        for (int i = 0; i < n; i++) {
            float a = Mth.TWO_PI * i / n;
            int x = cx + Math.round(Mth.sin(a) * r), y = cy + Math.round(Mth.cos(a) * r);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }
}
