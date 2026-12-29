package com.voltaje.defensa.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.arma.ArmaItem;
import com.voltaje.defensa.arma.ArmaPayload;
import com.voltaje.defensa.arma.TipoArma;
import com.voltaje.defensa.arma.TiroPayload;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.torreta.AsientoTorretaEntity;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

/** Las armas de mano en el juego del jugador: disparar, apuntar, el retroceso, las estelas de las balas y el contador. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class ArmasCliente {

    private record Estela(Vec3 desde, Vec3 hasta, long nace) {
    }

    private static final List<Estela> ESTELAS = new ArrayList<>();
    private static int espera = 0;
    private static boolean apretado = false, clic = false;
    /** De 0 (en la cadera) a 1 (apuntando), el golpe del retroceso, y lo que baja el arma al recargar. */
    private static float apunta, apuntaAntes, golpe, golpeAntes, recarga, recargaAntes;
    private static int marca = -100;
    private static boolean marcaMuerte;
    private static int reloj = 0;

    /** El arma que lleva en la mano, si puede usarla (no va conduciendo ni en una torreta). */
    private static ArmaItem arma() {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isSpectator() || !(p.getMainHandItem().getItem() instanceof ArmaItem a) || p.getVehicle() instanceof AsientoTorretaEntity
                || p.getVehicle() instanceof VehiculoBlindado v && v.lleva(p))
            return null;
        return a;
    }

    @SubscribeEvent
    public static void alHacerClic(InputEvent.InteractionKeyMappingTriggered event) {
        if (arma() == null)
            return;
        if (event.isAttack()) {
            clic = true;
            event.setSwingHand(false);
            event.setCanceled(true);
        } else if (event.isUseItem() && event.getHand() == InteractionHand.OFF_HAND) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused())
            return;
        reloj++;
        ESTELAS.removeIf(e -> reloj - e.nace > 3);
        apuntaAntes = apunta;
        golpeAntes = golpe;
        recargaAntes = recarga;
        golpe *= 0.55f;
        if (espera > 0)
            espera--;
        LocalPlayer p = mc.player;
        ArmaItem a = arma();
        boolean recargando = a != null && p.getCooldowns().isOnCooldown(a);
        recarga += ((recargando ? 1 : 0) - recarga) * 0.3f;
        boolean mira = a != null && mc.screen == null && !recargando && mc.options.keyUse.isDown();
        apunta += ((mira ? 1 : 0) - apunta) * 0.45f;
        if (a == null) {
            clic = apretado = false;
            while (Teclas.RECARGAR.consumeClick()) {
                // sin un arma en la mano no hace nada
            }
            return;
        }
        while (Teclas.RECARGAR.consumeClick())
            PacketDistributor.sendToServer(new ArmaPayload(ArmaPayload.RECARGA));
        boolean ahora = mc.screen == null && (mc.options.keyAttack.isDown() || clic);
        if (ahora && espera <= 0 && !recargando && (a.tipo.seguido || !apretado || clic)) {
            if (ArmaItem.balas(p.getMainHandItem()) > 0) {
                PacketDistributor.sendToServer(new ArmaPayload(mira ? ArmaPayload.DISPARA_APUNTANDO : ArmaPayload.DISPARA));
                espera = a.tipo.cadencia;
                golpe = 1;
                float r = a.tipo.retroceso * (mira ? 0.6f : 1);
                p.setXRot(Mth.clamp(p.getXRot() - r * 0.45f, -90, 90));
                p.setYRot(p.getYRot() + (p.getRandom().nextFloat() - 0.5f) * r * 0.5f);
                p.playSound(a.tipo.sonido(), a.tipo == TipoArma.ESCOPETA ? 1.2f : 0.9f, 0.95f + p.getRandom().nextFloat() * 0.1f);
            } else if (!apretado || clic) {
                espera = 6;
                PacketDistributor.sendToServer(new ArmaPayload(ArmaPayload.RECARGA));
            }
        }
        apretado = ahora;
        clic = false;
    }

    // ------------------------------------------------------------------ lo que llega del servidor

    public static void tiro(TiroPayload msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(msg.quien()) instanceof LivingEntity e))
            return;
        Vec3 boca = boca(e, TipoArma.values()[Mth.clamp(msg.arma(), 0, TipoArma.values().length - 1)]);
        for (Vec3 fin : msg.fines())
            ESTELAS.add(new Estela(boca, fin, reloj));
        boolean plasma = msg.arma() == TipoArma.PLASMA.ordinal();
        if (!plasma)
            mc.level.addParticle(ParticleTypes.SMOKE, boca.x, boca.y, boca.z, 0, 0.02, 0);
        if (e != mc.player || !mc.options.getCameraType().isFirstPerson())
            for (int i = 0; i < 3; i++)
                mc.level.addParticle(plasma ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, boca.x, boca.y, boca.z, 0, 0, 0);
    }

    public static void impacto(boolean muerto) {
        marca = reloj;
        marcaMuerte = muerto;
        Player p = Minecraft.getInstance().player;
        if (p != null)
            p.playSound(muerto ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_HAT.value(), muerto ? 0.25f : 0.5f, muerto ? 2f : 1.6f);
    }

    /** Más o menos, dónde está la punta del arma del que dispara. */
    private static Vec3 boca(LivingEntity e, TipoArma t) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 d = e.getViewVector(1), lado = d.cross(new Vec3(0, 1, 0));
        lado = lado.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : lado.normalize();
        Vec3 arriba = lado.cross(d);
        boolean propia = e == mc.player && mc.options.getCameraType().isFirstPerson();
        double k = propia ? 1 - apunta : 1;
        return e.getEyePosition().add(d.scale(t == TipoArma.PISTOLA ? 0.9 : 1.25)).add(lado.scale(0.3 * k)).add(arriba.scale(propia ? -0.22 + 0.08 * apunta : -0.25));
    }

    @SubscribeEvent
    public static void estelas(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ESTELAS.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        ms.pushPose();
        ms.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ms.last().pose();
        for (Estela e : ESTELAS) {
            float edad = (reloj - e.nace + pt) / 3;
            if (edad >= 1)
                continue;
            // la bala corre: se ve un trozo que va del arma al blanco
            Vec3 d = e.hasta.subtract(e.desde);
            Vec3 a = e.desde.add(d.scale(Math.min(1, edad * 1.1))), b = e.desde.add(d.scale(Math.min(1, edad * 1.1 + 0.45)));
            Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), m, a, b, 0.011f, 1f, 0.88f, 0.5f, 0.75f * (1 - edad));
            Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), m, a, b, 0.028f, 1f, 0.6f, 0.2f, 0.22f * (1 - edad));
        }
        buffer.endBatch(RenderType.lightning());
        ms.popPose();
    }

    // ------------------------------------------------------------------ la vista

    @SubscribeEvent
    public static void zoom(ComputeFovModifierEvent event) {
        ArmaItem a = arma();
        if (a != null)
            event.setNewFovModifier(event.getNewFovModifier() * (1 - a.tipo.zoom * apunta));
    }

    /** El golpe del retroceso mueve la vista un instante. */
    @SubscribeEvent
    public static void vista(ViewportEvent.ComputeCameraAngles event) {
        ArmaItem a = arma();
        if (a == null || golpe < 0.01f)
            return;
        float g = Mth.lerp((float) event.getPartialTick(), golpeAntes, golpe) * a.tipo.retroceso * 0.5f;
        event.setPitch(event.getPitch() - g);
    }

    /** Camuflado y agachado no se le ve, ni el nombre. */
    @SubscribeEvent
    public static void jugador(RenderPlayerEvent.Pre event) {
        if (Camuflaje.invisible(event.getEntity()))
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ cómo se coge y lo que sale en la pantalla

    @EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class Registro {

        @SubscribeEvent
        public static void capas(RegisterGuiLayersEvent event) {
            event.registerAbove(VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "arma"), ArmasCliente::dibujar);
        }

        @SubscribeEvent
        public static void manos(RegisterClientExtensionsEvent event) {
            event.registerItem(new Manos(), DefensaItems.PISTOLA.get(), DefensaItems.FUSIL.get(), DefensaItems.ESCOPETA.get(), DefensaItems.TRABUCO.get(), DefensaItems.LANZACOHETES.get(),
                    DefensaItems.FUSIL_PLASMA.get());
        }
    }

    private static class Manos implements IClientItemExtensions {

        /** Los demás te ven con el arma levantada, apuntando a donde miras. */
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand mano, ItemStack s) {
            return mano == InteractionHand.MAIN_HAND ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack ms, LocalPlayer p, HumanoidArm brazo, ItemStack s, float pt, float saca, float gesto) {
            int lado = brazo == HumanoidArm.RIGHT ? 1 : -1;
            float a = Mth.lerp(pt, apuntaAntes, apunta), g = Mth.lerp(pt, golpeAntes, golpe), r = Mth.lerp(pt, recargaAntes, recarga);
            TipoArma t = s.getItem() instanceof ArmaItem i ? i.tipo : TipoArma.PISTOLA;
            float fuerza = Math.min(1.6f, t.retroceso * 0.4f + 0.4f);
            ms.translate(lado * Mth.lerp(a, 0.5f, 0f), Mth.lerp(a, -0.5f, t == TipoArma.LANZACOHETES ? -0.5f : t == TipoArma.PLASMA ? -0.345f : -0.385f) - saca * 0.6f - r * 0.22f, Mth.lerp(a, -0.72f, -0.62f) + g * 0.09f * fuerza);
            ms.mulPose(Axis.XP.rotationDegrees(g * 5 * fuerza * (1 - a * 0.6f) - r * 28));
            ms.mulPose(Axis.ZP.rotationDegrees(lado * r * 24));
            // en la cadera, el cañón converge un poco hacia el centro
            ms.mulPose(Axis.YP.rotationDegrees(lado * 4 * (1 - a)));
            return true;
        }
    }

    private static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui)
            return;
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        int edad = reloj - marca;
        if (edad < 6) {
            // la cruz de "le has dado"
            int c = (marcaMuerte ? 0xFF5040 : 0xFFFFFF) | (255 - edad * 36) << 24, k = marcaMuerte ? 6 : 5;
            for (int i = 3; i < 3 + k; i++) {
                g.fill(cx - i - 1, cy - i - 1, cx - i, cy - i, c);
                g.fill(cx + i, cy - i - 1, cx + i + 1, cy - i, c);
                g.fill(cx - i - 1, cy + i, cx - i, cy + i + 1, c);
                g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, c);
            }
        }
        ArmaItem a = arma();
        if (a == null || mc.player == null)
            return;
        ItemStack s = mc.player.getMainHandItem();
        int quedan = ArmaItem.balas(s), reserva = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack m = mc.player.getInventory().getItem(i);
            if (m.is(a.tipo.municion()))
                reserva += m.getCount() * a.tipo.porCaja;
        }
        boolean recargando = mc.player.getCooldowns().isOnCooldown(a);
        int x = cx + 100, y = g.guiHeight() - 24;
        String n = recargando ? "···" : String.valueOf(quedan), resto = "/ " + (a.tipo == TipoArma.PLASMA ? String.valueOf(a.tipo.cargador) : mc.player.isCreative() ? "∞" : String.valueOf(reserva));
        int w = 26 + mc.font.width(n) + 4 + mc.font.width(resto) + 4;
        g.fill(x - 1, y - 1, x + w + 1, y + 21, 0xFF3FD8E8);
        g.fill(x, y, x + w, y + 20, 0xE00C141C);
        g.renderItem(new ItemStack(a.tipo.municion()), x + 3, y + 2);
        g.drawString(mc.font, n, x + 23, y + 6, quedan == 0 && !recargando ? 0xFFFF6A5A : 0xFFFFFFFF, false);
        g.drawString(mc.font, resto, x + 27 + mc.font.width(n), y + 6, 0xFF9FB8C4, false);
        // las balas del cargador, una rayita cada una
        int total = a.tipo.cargador, ancho = w - 26;
        for (int i = 0; i < total && total <= 30; i++) {
            int bx = x + 23 + i * ancho / total;
            g.fill(bx, y + 16, bx + Math.max(1, ancho / total - (total > 10 ? 0 : 1)), y + 18, i < quedan ? 0xFFF0B030 : 0xFF33424C);
        }
    }
}
