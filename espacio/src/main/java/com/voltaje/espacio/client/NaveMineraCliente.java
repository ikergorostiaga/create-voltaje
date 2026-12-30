package com.voltaje.espacio.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.asteroides.NaveMineraEntity;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.math.Axis;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;

/** La nave minera vista por el jugador: el gatillo, los ruidos, las chispas, los datos y el escáner que ve los minerales por dentro de la roca. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class NaveMineraCliente {

    private static final String SUENA = VoltajeEspacio.MOD_ID + "_nave", ZUMBA = VoltajeEspacio.MOD_ID + "_laser";
    /** Los bloques que mira el escáner hacia cada lado. */
    private static final int ESCANER = 22, MAXIMO = 260;

    /** Un mineral que ha encontrado, y cuándo lo vio. */
    private record Hallazgo(BlockPos pos, Block que, int color) {
    }

    private static List<Hallazgo> hallazgos = List.of(), buscando = new ArrayList<>();
    private static BlockPos centro = BlockPos.ZERO;
    private static int capa = -1, desde = 0;
    private static boolean apretado = false;

    private NaveMineraCliente() {
    }

    private static NaveMineraEntity mia() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof NaveMineraEntity n ? n : null;
    }

    /** 1 para subir y -1 para bajar, si el que conduce es este jugador. */
    public static int vertical(LivingEntity piloto) {
        return piloto instanceof LocalPlayer p ? (p.input.jumping ? 1 : 0) - (Minecraft.getInstance().options.keySprint.isDown() ? 1 : 0) : 0;
    }

    /** Dentro de la nave, el clic izquierdo no pega ni pica: enciende los láseres. */
    @SubscribeEvent
    public static void alPulsar(InputEvent.InteractionKeyMappingTriggered event) {
        if (mia() == null || !event.isAttack())
            return;
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        NaveMineraEntity n = mia();
        boolean si = n != null && mc.screen == null && mc.options.keyAttack.isDown();
        if (si != apretado) {
            apretado = si;
            if (n != null)
                PacketDistributor.sendToServer(new Red.Gatillo(n.getId(), si));
        }
        if (n == null || n.getEnergia() <= 0) {
            if (!hallazgos.isEmpty())
                hallazgos = List.of();
            capa = -1;
            return;
        }
        escanear(mc.level, n);
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        if (mia() != null)
            event.setDistance(Math.max(event.getDistance(), 9));
    }

    // ------------------------------------------------------------------ el piloto

    private static float cabeza, cabezaAntes;

    /** El piloto se inclina con la nave, alrededor de sus ojos (que es lo que ya se ha movido con ella). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alDibujar(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof NaveMineraEntity n))
            return;
        float pt = event.getPartialTick(), yaw = n.getViewYRot(pt), pitch = Mth.lerp(pt, n.xRotO, n.getXRot());
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(0, e.getEyeHeight(), 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.mulPose(Axis.XP.rotationDegrees(pitch));
        ms.mulPose(Axis.ZP.rotationDegrees(n.ladeo(pt)));
        ms.mulPose(Axis.YP.rotationDegrees(yaw));
        ms.translate(0, -e.getEyeHeight(), 0);
        // la cabeza ya no tiene que agacharse lo que se ha inclinado la nave
        cabeza = e.getXRot();
        cabezaAntes = e.xRotO;
        e.setXRot(cabeza - pitch);
        e.xRotO = cabezaAntes - pitch;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alAcabar(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof NaveMineraEntity))
            return;
        event.getPoseStack().popPose();
        e.setXRot(cabeza);
        e.xRotO = cabezaAntes;
    }

    // ------------------------------------------------------------------ el escáner

    /** Dos capas por tick, de abajo arriba: en poco más de un segundo ha mirado todo lo de alrededor. */
    private static void escanear(Level l, NaveMineraEntity n) {
        if (capa < 0) {
            if (n.tickCount - desde < 24)
                return;
            desde = n.tickCount;
            centro = n.blockPosition();
            capa = 0;
            buscando = new ArrayList<>();
        }
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int k = 0; k < 2 && capa <= ESCANER * 2; k++, capa++) {
            int y = centro.getY() - ESCANER + capa, dy = capa - ESCANER;
            if (l.isOutsideBuildHeight(y))
                continue;
            for (int x = -ESCANER; x <= ESCANER; x++)
                for (int z = -ESCANER; z <= ESCANER; z++) {
                    if (x * x + z * z + dy * dy > ESCANER * ESCANER)
                        continue;
                    BlockState st = l.getBlockState(p.set(centro.getX() + x, y, centro.getZ() + z));
                    if (!st.isAir() && st.is(Tags.Blocks.ORES))
                        buscando.add(new Hallazgo(p.immutable(), st.getBlock(), color(st, l, p)));
                }
        }
        if (capa > ESCANER * 2) {
            BlockPos c = centro;
            buscando.sort((a, b) -> Double.compare(a.pos.distSqr(c), b.pos.distSqr(c)));
            hallazgos = buscando.size() > MAXIMO ? List.copyOf(buscando.subList(0, MAXIMO)) : buscando;
            capa = -1;
        }
    }

    private static int color(BlockState st, Level l, BlockPos p) {
        String n = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
        String[] claves = { "iridio", "platino", "diam", "oro", "gold", "litio", "titanio", "wolframio", "uranio", "cristal", "esmerald", "emerald", "redstone", "lapis", "cobre", "copper", "olivino", "hier", "iron", "hematites" };
        int[] colores = { 0xE85CFF, 0xC8F0FF, 0x4CF0F0, 0xFFD23C, 0xFFD23C, 0xF0A8FF, 0x9CC8E8, 0x8890A8, 0x6CFF4C, 0x3CE8FF, 0x2CE86C, 0x2CE86C, 0xFF3C30, 0x3C64FF, 0xF08C4C, 0xF08C4C, 0xA8D83C, 0xE8C8A8, 0xE8C8A8, 0xE8A088 };
        for (int i = 0; i < claves.length; i++)
            if (n.contains(claves[i]))
                return colores[i];
        int c = st.getMapColor(l, p).col;
        return c == 0 ? 0xFFFFFF : c;
    }

    /** Las cajas de colores, que se ven a través de todo. Parpadean al pasar la onda del escáner y se apagan con la distancia. */
    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || hallazgos.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        NaveMineraEntity n = mia();
        if (n == null || mc.level == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 c = event.getCamera().getPosition(), yo = n.getPosition(pt).add(0, 1, 0);
        PoseStack ms = event.getPoseStack();
        var buffer = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffer.getBuffer(Luz.LINEAS);
        float onda = (n.tickCount - desde + pt) * 1.1f;
        for (Hallazgo h : hallazgos) {
            double d = Math.sqrt(h.pos.getCenter().distanceToSqr(yo));
            float a = (float) Mth.clamp(1.15 - d / ESCANER, 0.12, 0.8), cerca = Math.max(0, 1 - Math.abs((float) d - onda) / 3);
            a = Math.min(1, a + cerca * 0.8f);
            double t = 0.24 + cerca * 0.12, x = h.pos.getX() + 0.5 - c.x, y = h.pos.getY() + 0.5 - c.y, z = h.pos.getZ() + 0.5 - c.z;
            LevelRenderer.renderLineBox(ms, vc, x - t, y - t, z - t, x + t, y + t, z + t, (h.color >> 16 & 255) / 255f, (h.color >> 8 & 255) / 255f, (h.color & 255) / 255f, a);
        }
        buffer.endBatch(Luz.LINEAS);
    }

    // ------------------------------------------------------------------ los efectos

    /** Lo llama la nave en cada tick, con lo que se ha movido. */
    public static void efectos(NaveMineraEntity n, double dx, double dy, double dz) {
        Minecraft mc = Minecraft.getInstance();
        Level l = n.level();
        if (l != mc.level)
            return;
        var datos = n.getPersistentData();
        if (n.isVehicle() && n.getEnergia() > 0 && !datos.getBoolean(SUENA)) {
            datos.putBoolean(SUENA, true);
            mc.getSoundManager().play(new Ruido(n, false));
        }
        if (n.tira() && !datos.getBoolean(ZUMBA)) {
            datos.putBoolean(ZUMBA, true);
            mc.getSoundManager().play(new Ruido(n, true));
        }
        RandomSource r = l.random;
        if (n.tira() && n.getControllingPassenger() != null) {
            HitResult h = n.apunta(n.getControllingPassenger(), 1);
            if (h.getType() != HitResult.Type.MISS) {
                Vec3 p = h.getLocation();
                for (int i = 0; i < 3; i++)
                    l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, r.nextGaussian() * 0.5, r.nextGaussian() * 0.5, r.nextGaussian() * 0.5);
                if (r.nextInt(3) == 0)
                    l.addParticle(ParticleTypes.LAVA, p.x, p.y, p.z, 0, 0, 0);
                l.addParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, r.nextGaussian() * 0.04, r.nextGaussian() * 0.04, r.nextGaussian() * 0.04);
            }
        }
        if (n.roto() && r.nextInt(2) == 0)
            l.addParticle(ParticleTypes.LARGE_SMOKE, n.getX() + r.nextGaussian() * 0.6, n.getY() + 1.4, n.getZ() + r.nextGaussian() * 0.6, 0, 0.02, 0);
    }

    /** El motor (que se oye por dentro, porque fuera no hay aire) o el zumbido de los láseres. */
    private static class Ruido extends AbstractTickableSoundInstance {

        private final NaveMineraEntity n;
        private final boolean laser;

        Ruido(NaveMineraEntity n, boolean laser) {
            super(sonido(laser), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.n = n;
            this.laser = laser;
            looping = true;
            volume = 0.01f;
            tick();
        }

        private static SoundEvent sonido(boolean laser) {
            return laser ? EspacioRegistro.SON_LASER_NAVE.get() : EspacioRegistro.SON_NAVE.get();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            if (n.isRemoved() || !n.isVehicle() || n.getEnergia() <= 0 || laser && !n.tira()) {
                n.getPersistentData().putBoolean(laser ? ZUMBA : SUENA, false);
                stop();
                return;
            }
            x = n.getX();
            y = n.getY();
            z = n.getZ();
            float v = Mth.clamp(n.rapidez() / 0.62f, 0, 1.4f);
            volume += ((laser ? 0.55f : 0.14f + 0.4f * v) - volume) * (laser ? 0.4f : 0.12f);
            pitch += ((laser ? 1 : 0.7f + 0.55f * v) - pitch) * 0.12f;
        }
    }

    // ------------------------------------------------------------------ la pantalla

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        NaveMineraEntity n = mia();
        if (n == null || mc.options.hideGui)
            return;
        int w = 166, alto = 98, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        marco(g, x, y, w, alto, 0xFFC8900C);
        g.drawString(mc.font, n.getDisplayName(), x + 5, y + 2, 0xFFFFFFFF, false);
        String v = Math.round(n.rapidez() * 72) + " km/h";
        g.drawString(mc.font, v, x + w - 5 - mc.font.width(v), y + 2, 0xFFFFFFFF, false);
        int e = n.getEnergia(), c = n.getVida(), a = n.getAire(), b = n.getCarga();
        fila(g, mc, x, y + 16, w, "Batería", Math.round(100f * e / NaveMineraEntity.CAPACIDAD) + " %", (float) e / NaveMineraEntity.CAPACIDAD, e > NaveMineraEntity.CAPACIDAD / 8 ? 0xFFFFC83C : 0xFFE04838);
        fila(g, mc, x, y + 34, w, "Casco", c > 0 ? c + " %" : "¡Roto!", c / (float) NaveMineraEntity.CASCO, c > 35 ? 0xFF6FD08A : 0xFFE04838);
        fila(g, mc, x, y + 52, w, "Aire", Oxigeno.reloj(a), (float) a / NaveMineraEntity.AIRE, a > 180 ? 0xFF59D8FF : 0xFFE04838);
        fila(g, mc, x, y + 70, w, "Bodega", b + " / " + NaveMineraEntity.HUECOS, (float) b / NaveMineraEntity.HUECOS, b < NaveMineraEntity.HUECOS - 4 ? 0xFFE8A050 : 0xFFE04838);
        String t = "↑ " + mc.options.keyJump.getTranslatedKeyMessage().getString() + "   ↓ " + mc.options.keySprint.getTranslatedKeyMessage().getString();
        g.drawString(mc.font, mc.font.plainSubstrByWidth(t, w - 8), x + 5, y + 87, 0xFFB8C8D0, false);
        if (n.pesa())
            aviso(g, mc, "Demasiada gravedad: aquí no vuela");
        lista(g, mc, n, x, y, w);
    }

    /** Lo que ha encontrado el escáner: cuánto hay de cada cosa y lo lejos que está lo más cercano. */
    private static void lista(GuiGraphics g, Minecraft mc, NaveMineraEntity n, int x, int abajo, int w) {
        Map<Block, int[]> cuenta = new HashMap<>();
        for (Hallazgo h : hallazgos) {
            int d = (int) Math.round(Math.sqrt(h.pos.distToCenterSqr(n.position())));
            int[] q = cuenta.computeIfAbsent(h.que, k -> new int[] { 0, 999, h.color });
            q[0]++;
            q[1] = Math.min(q[1], d);
        }
        List<Map.Entry<Block, int[]>> l = new ArrayList<>(cuenta.entrySet());
        // primero lo más raro: lo que menos hay
        l.sort((a, b) -> Integer.compare(a.getValue()[0], b.getValue()[0]));
        int filas = Math.min(6, Math.max(1, l.size())), alto = 16 + filas * 11, y = abajo - alto - 6;
        marco(g, x, y, w, alto, 0xFF7A2C9C);
        g.drawString(mc.font, "Escáner", x + 5, y + 2, 0xFFFFFFFF, false);
        if (l.isEmpty()) {
            g.drawString(mc.font, "No hay minerales cerca", x + 5, y + 16, 0xFFB8C8D0, false);
            return;
        }
        for (int i = 0; i < filas; i++) {
            int[] q = l.get(i).getValue();
            int fy = y + 15 + i * 11;
            g.fill(x + 5, fy + 1, x + 11, fy + 7, 0xFF000000 | q[2]);
            String m = q[1] + " m", s = corto(l.get(i).getKey().getName().getString()) + " ×" + q[0];
            g.drawString(mc.font, m, x + w - 5 - mc.font.width(m), fy, 0xFFFFFFFF, false);
            g.drawString(mc.font, mc.font.plainSubstrByWidth(s, w - 26 - mc.font.width(m)), x + 15, fy, 0xFFD8E4EA, false);
        }
    }

    /** "Mena de oro de asteroide" no cabe: "Oro". */
    private static String corto(String s) {
        s = s.replace("Mena de ", "").replace(" de asteroide", "");
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static void aviso(GuiGraphics g, Minecraft mc, String s) {
        int w = mc.font.width(s) + 12, x = (g.guiWidth() - w) / 2;
        g.fill(x, 28, x + w, 42, 0xD0200808);
        g.drawString(mc.font, s, x + 6, 31, 0xFFFF9070, false);
    }

    private static void marco(GuiGraphics g, int x, int y, int w, int alto, int titulo) {
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFFE8EEF2);
        g.fill(x, y, x + w, y + alto, 0xE00A1220);
        g.fill(x, y, x + w, y + 12, titulo);
    }

    private static void fila(GuiGraphics g, Minecraft mc, int x, int y, int w, String nombre, String valor, float lleno, int color) {
        g.drawString(mc.font, nombre, x + 5, y, 0xFFB8C8D0, false);
        g.drawString(mc.font, valor, x + w - 5 - mc.font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x + 5, y + 10, x + w - 5, y + 14, 0xFF26343E);
        g.fill(x + 5, y + 10, x + 5 + Math.round((w - 10) * lleno), y + 14, color);
    }
}
