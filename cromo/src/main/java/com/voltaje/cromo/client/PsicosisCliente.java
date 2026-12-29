package com.voltaje.cromo.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Psicosis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Lo que solo ve y oye el que tiene la cabeza llena de cromo: interferencias, voces, gente que no está y, al final, un cuerpo que no obedece. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class PsicosisCliente {

    private static final String[] VOCES = { "NO ERES TÚ", "QUÍTATELO", "DETRÁS DE TI", "MÁS CROMO", "¿QUIÉN CONDUCE?", "NO ESTÁN AHÍ", "TODAVÍA QUEDA CARNE", "ERROR 0x7F: ALMA NO ENCONTRADA" };

    private static int glitch = 0, glitchTotal = 1, voz = 0, siguiente = 0;
    private static float fuerza = 0;
    private static String dice = "";
    /** El que no está: se dibuja a mano, sin meterlo en el mundo. */
    @Nullable
    private static LivingEntity vision;
    private static int visto = 0, dura = 0;
    private static float loca = 0;

    private PsicosisCliente() {
    }

    static void glitch(int ticks, float cuanto) {
        glitch = glitchTotal = Math.max(1, ticks);
        fuerza = cuanto;
    }

    static void calmar() {
        glitch = voz = 0;
        vision = null;
        siguiente = 0;
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            calmar();
            return;
        }
        if (mc.isPaused())
            return;
        if (glitch > 0)
            glitch--;
        if (voz > 0)
            voz--;
        Cuerpo c = Cuerpo.si(p);
        int n = c == null || p.isCreative() || p.isSpectator() ? 0 : c.locura();
        if (vision != null)
            mirar(p);
        if (c != null && c.psicosis > 0)
            arrastrar(p, c);
        if (n == 0) {
            siguiente = 0;
            return;
        }
        RandomSource r = p.getRandom();
        if (siguiente <= 0)
            siguiente = 20 * (n == 1 ? 25 + r.nextInt(35) : n == 2 ? 16 + r.nextInt(24) : 10 + r.nextInt(16));
        if (--siguiente == 0)
            asustar(mc, p, r, n);
    }

    private static void asustar(Minecraft mc, LocalPlayer p, RandomSource r, int n) {
        int que = r.nextInt(5);
        if (que <= 1 && vision == null && aparecer(mc.level, p, r))
            return;
        if (que == 2) {
            // pasos, o algo peor, justo detrás
            Vec3 atras = p.position().subtract(Vec3.directionFromRotation(0, p.getYRot()).scale(2.5));
            SoundEvent s = new SoundEvent[] { SoundEvents.CREEPER_PRIMED, SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ENDERMAN_STARE, SoundEvents.CHEST_OPEN }[r.nextInt(4)];
            mc.level.playLocalSound(atras.x, atras.y, atras.z, s, SoundSource.HOSTILE, 0.8f, 0.9f, false);
            return;
        }
        dice = VOCES[r.nextInt(VOCES.length)];
        voz = 34;
        glitch(10 + 6 * n, 0.35f + 0.2f * n);
        mc.level.playLocalSound(p.getX(), p.getY() + 1.6, p.getZ(), CromoRegistro.SON_SUSURRO.get(), SoundSource.PLAYERS, 0.7f, 0.9f + r.nextFloat() * 0.2f, false);
    }

    /** Pone a alguien a lo lejos, quieto, mirándote. La mitad de las veces eres tú mismo. */
    private static boolean aparecer(ClientLevel level, LocalPlayer p, RandomSource r) {
        for (int i = 0; i < 12; i++) {
            float a = p.getYRot() + (r.nextFloat() - 0.5f) * 90;
            Vec3 v = p.position().add(Vec3.directionFromRotation(0, a).scale(10 + r.nextInt(9)));
            BlockPos b = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(v));
            if (Math.abs(b.getY() - p.getY()) > 6)
                b = BlockPos.containing(v.x, p.getY(), v.z);
            if (!level.getBlockState(b).getCollisionShape(level, b).isEmpty() || level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty())
                continue;
            int cual = r.nextInt(4);
            LivingEntity e = cual < 2 ? new RemotePlayer(level, p.getGameProfile()) : cual == 2 ? EntityType.ENDERMAN.create(level) : EntityType.CREEPER.create(level);
            if (e == null)
                return false;
            Vec3 aqui = Vec3.atBottomCenterOf(b);
            e.setPos(aqui);
            e.setOldPosAndRot();
            if (e instanceof RemotePlayer)
                Cuerpo.de(e).leer(Cuerpo.de(p).guardar());
            vision = e;
            visto = 0;
            dura = 90 + r.nextInt(80);
            level.playLocalSound(aqui.x, aqui.y, aqui.z, CromoRegistro.SON_GLITCH.get(), SoundSource.HOSTILE, 0.7f, 0.8f, false);
            return true;
        }
        return false;
    }

    /** Se va si te acercas, si lo miras un rato o si se cansa. */
    private static void mirar(LocalPlayer p) {
        LivingEntity e = vision;
        Vec3 v = p.getEyePosition().subtract(e.getEyePosition());
        e.tickCount++;
        e.yRotO = e.getYRot();
        e.yBodyRotO = e.yBodyRot;
        e.yHeadRotO = e.yHeadRot;
        float yaw = (float) Math.toDegrees(Mth.atan2(-v.x, v.z));
        e.setYRot(yaw);
        e.yBodyRot = e.yHeadRot = yaw;
        e.setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        if (v.normalize().scale(-1).dot(p.getLookAngle()) > 0.985)
            visto++;
        if (--dura <= 0 || visto > 28 || v.length() < 5 || e.level() != p.level()) {
            vision = null;
            glitch(8, 0.6f);
            p.level().playLocalSound(p.getX(), p.getY() + 1, p.getZ(), CromoRegistro.SON_GLITCH.get(), SoundSource.PLAYERS, 0.6f, 1.3f, false);
        }
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        LivingEntity e = vision;
        if (e == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES)
            return;
        Minecraft mc = Minecraft.getInstance();
        // a veces falla la imagen, como un vídeo malo
        int t = e.tickCount;
        if (t < 6 && t % 2 == 0 || dura < 8 && dura % 2 == 0 || t % 41 < 2)
            return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        double salto = t % 23 < 2 ? 0.12 : 0;
        ms.pushPose();
        mc.getEntityRenderDispatcher().render(e, e.getX() - cam.x + salto, e.getY() - cam.y, e.getZ() - cam.z, e.getYRot(), event.getPartialTick().getGameTimeDeltaPartialTick(false), ms, buffers,
                LevelRenderer.getLightColor(mc.level, e.blockPosition().above()));
        ms.popPose();
        buffers.endBatch();
    }

    // ------------------------------------------------------------------ perder el control

    /** La cámara se va sola hacia el que tenga más cerca. */
    private static void arrastrar(LocalPlayer p, Cuerpo c) {
        LivingEntity x = Psicosis.victima(p, 12);
        loca += 0.13f;
        float yaw, pitch;
        if (x != null) {
            Vec3 v = x.getEyePosition().subtract(p.getEyePosition());
            yaw = (float) Math.toDegrees(Mth.atan2(-v.x, v.z));
            pitch = (float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance()));
        } else {
            yaw = p.getYRot() + 14 * Mth.sin(loca);
            pitch = 10 * Mth.sin(loca * 0.7f);
        }
        p.setYRot(p.getYRot() + Mth.wrapDegrees(yaw - p.getYRot()) * 0.28f + (p.getRandom().nextFloat() - 0.5f) * 5);
        p.setXRot(Mth.clamp(Mth.lerp(0.25f, p.getXRot(), pitch), -80, 80));
        if (p.tickCount % 26 == 0)
            glitch(9, 0.7f);
    }

    /** Y las piernas también van solas: adelante, a trompicones. */
    @SubscribeEvent
    public static void andar(MovementInputUpdateEvent event) {
        Cuerpo c = Cuerpo.si(event.getEntity());
        if (c == null || c.psicosis <= 0)
            return;
        var in = event.getInput();
        LivingEntity x = Psicosis.victima(event.getEntity(), 12);
        boolean cerca = x != null && x.distanceTo(event.getEntity()) < 1.8;
        in.forwardImpulse = cerca ? 0 : 1;
        in.leftImpulse = 0.5f * Mth.sin(loca * 1.7f);
        in.shiftKeyDown = false;
        in.jumping = event.getEntity().horizontalCollision || in.jumping;
        if (!cerca)
            event.getEntity().setSprinting(true);
    }

    // ------------------------------------------------------------------ la pantalla

    static void pantalla(GuiGraphics g, Font f, Cuerpo c, int w, int h, float t) {
        if (c.psicosis > 0) {
            float a = 0.5f + 0.2f * Mth.sin(t * 0.7f);
            g.fillGradient(0, 0, w, h / 3, (int) (150 * a) << 24 | 0xC00020, 0x00C00020);
            g.fillGradient(0, h - h / 3, w, h, 0x00C00020, (int) (150 * a) << 24 | 0xC00020);
            String s = "CIBERPSICOSIS";
            int x = w / 2 - f.width(s), y = h / 4, d = (int) (t / 2) % 5 == 0 ? 3 : 1;
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(2, 2, 1);
            g.drawString(f, s, -d, 0, 0x90FF1E50, false);
            g.drawString(f, s, d, 0, 0x9020E0FF, false);
            g.drawString(f, s, 0, 0, 0xFFFFFFFF, false);
            g.pose().popPose();
        }
        if (glitch > 0) {
            float k = fuerza * Mth.clamp(glitch / (float) glitchTotal + 0.25f, 0, 1);
            RandomSource r = RandomSource.create((long) (t / 2) * 7919L);
            int n = Math.round(20 * k);
            for (int i = 0; i < n; i++) {
                int y = r.nextInt(h), alto = 1 + r.nextInt(5), x = r.nextInt(w) - w / 4, largo = w / 8 + r.nextInt(w / 2);
                int color = new int[] { 0xFF1E78, 0x20E0FF, 0xFFFFFF, 0x101018 }[r.nextInt(4)];
                g.fill(x, y, x + largo, y + alto, (int) ((40 + r.nextInt(110)) * k) << 24 | color);
            }
            for (int y = (int) (t * 3) % 3; y < h; y += 3)
                g.fill(0, y, w, y + 1, (int) (34 * k) << 24);
        }
        if (voz > 0 && !dice.isEmpty()) {
            float a = Mth.clamp(voz / 10f, 0, 1);
            RandomSource r = RandomSource.create((long) (t / 3) * 31L);
            int x = w / 2 - f.width(dice) + r.nextInt(5) - 2, y = h / 3 + r.nextInt(3) - 1, alfa = Math.max(5, (int) (200 * a)) << 24;
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(2, 2, 1);
            g.drawString(f, dice, 1, 0, alfa >>> 1 & 0xFF000000 | 0xFF1E50, false);
            g.drawString(f, dice, 0, 0, alfa | 0xF0E8F0, false);
            g.pose().popPose();
        }
    }
}
