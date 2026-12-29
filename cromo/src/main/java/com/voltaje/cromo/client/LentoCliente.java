package com.voltaje.cromo.client;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cerebro;
import com.voltaje.cromo.cuerpo.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** La cámara lenta por fuera: lo que vuela va despacio y suave, los sonidos se vuelven graves y el que corre deja una estela de neón. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class LentoCliente {

    /** Una silueta de la estela: dónde estaba y en qué postura. */
    private record Fantasma(Vec3 pos, float cuerpo, float cabeza, float mira, float anda, float cuanto, boolean agachado, int desde) {
    }

    private static final int VIDA = 16;
    private static final Map<AbstractClientPlayer, ArrayDeque<Fantasma>> ESTELAS = new HashMap<>();
    /** Lo que vuela, frenado: de dónde a dónde va en estos cuatro ticks. */
    private static final Map<Entity, Vec3[]> PASOS = new WeakHashMap<>();
    private static final ResourceLocation NEON = VoltajeCromo.rl("textures/entity/estela.png");
    private static int reloj = 0;
    /** Lo metida que está la pantalla en la cámara lenta. */
    static float dentro = 0, dentroAntes = 0;

    private LentoCliente() {
    }

    // ------------------------------------------------------------------ lo que vuela

    /** Las flechas, los objetos y demás los mueve también este juego: hacen un tick de cada cuatro, repartido para que no vayan a saltos. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void antes(EntityTickEvent.Pre event) {
        Entity x = event.getEntity();
        // a los seres vivos los mueve el servidor, que ya los frena
        if (!x.level().isClientSide || x instanceof LivingEntity)
            return;
        if (Cerebro.freno(x) == null) {
            Vec3[] v = PASOS.remove(x);
            if (v != null)
                x.setPos(v[1]);
            return;
        }
        Vec3[] v = PASOS.get(x);
        int k = reloj % Cerebro.FRENO;
        if (k == 0 || v == null) {
            if (v != null)
                x.setPos(v[1]);
            return;
        }
        event.setCanceled(true);
        Vec3 q = v[0].lerp(v[1], (k + 1) / (double) Cerebro.FRENO);
        x.setPos(q);
    }

    @SubscribeEvent
    public static void despues(EntityTickEvent.Post event) {
        Entity x = event.getEntity();
        if (!x.level().isClientSide || x instanceof LivingEntity || Cerebro.freno(x) == null)
            return;
        Vec3 a = new Vec3(x.xo, x.yo, x.zo), b = x.position();
        PASOS.put(x, new Vec3[] { a, b });
        x.setPos(a.lerp(b, (reloj % Cerebro.FRENO + 1) / (double) Cerebro.FRENO));
    }

    // ------------------------------------------------------------------ la estela

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            ESTELAS.clear();
            PASOS.clear();
            dentro = dentroAntes = 0;
            return;
        }
        if (mc.isPaused())
            return;
        reloj++;
        Cuerpo yo = Cuerpo.si(mc.player);
        dentroAntes = dentro;
        dentro = Mth.clamp(dentro + (yo != null && yo.lento > 0 ? 0.2f : -0.12f), 0, 1);
        for (AbstractClientPlayer p : mc.level.players()) {
            Cuerpo c = Cuerpo.si(p);
            if (c == null || c.lento <= 0 || reloj % 2 != 0 || p.isInvisible())
                continue;
            ArrayDeque<Fantasma> l = ESTELAS.computeIfAbsent(p, k -> new ArrayDeque<>());
            if (l.isEmpty() || l.peekLast().pos.distanceToSqr(p.position()) > 0.3)
                l.add(new Fantasma(p.position(), p.yBodyRot, p.yHeadRot, p.getXRot(), p.walkAnimation.position(), p.walkAnimation.speed(), p.isCrouching(), reloj));
        }
        for (Iterator<ArrayDeque<Fantasma>> i = ESTELAS.values().iterator(); i.hasNext();) {
            ArrayDeque<Fantasma> l = i.next();
            while (!l.isEmpty() && reloj - l.peekFirst().desde > VIDA)
                l.pollFirst();
            if (l.isEmpty())
                i.remove();
        }
    }

    /** Del verde al cian, al rosa y al amarillo, según se apaga. */
    private static final float[][] COLORES = { { 0.2f, 1, 0.75f }, { 0.15f, 0.75f, 1 }, { 1, 0.2f, 0.85f }, { 1, 0.75f, 0.2f } };

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ESTELAS.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (var par : ESTELAS.entrySet()) {
            AbstractClientPlayer p = par.getKey();
            if (!(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r))
                continue;
            boolean mia = p == mc.player && mc.options.getCameraType().isFirstPerson();
            PlayerModel<AbstractClientPlayer> m = r.getModel();
            for (Fantasma f : par.getValue()) {
                float edad = (reloj - f.desde + pt) / VIDA;
                // en primera persona, los que tienes encima no se dibujan
                if (edad >= 1 || mia && f.pos.distanceToSqr(p.position()) < 2.2)
                    continue;
                // los que quedan entre la cámara y tú deslumbran: se apagan al acercarse
                double lejos = f.pos.add(0, 1, 0).distanceTo(cam);
                // y los que aún te rozan te taparían: la estela empieza a un paso de ti
                float luz = (1 - edad) * 0.42f * (float) (Mth.clamp((lejos - 1.6) / 3, 0, 1) * Mth.clamp((f.pos.distanceTo(p.getPosition(pt)) - 0.6) / 1.4, 0, 1)), k = edad * (COLORES.length - 1);
                if (luz < 0.01f)
                    continue;
                int i = Math.min(COLORES.length - 2, (int) k);
                float[] a = COLORES[i], b = COLORES[i + 1];
                float q = k - i;
                int color = 0xFF000000 | (int) (255 * luz * Mth.lerp(q, a[0], b[0])) << 16 | (int) (255 * luz * Mth.lerp(q, a[1], b[1])) << 8 | (int) (255 * luz * Mth.lerp(q, a[2], b[2]));
                ms.pushPose();
                ms.translate(f.pos.x - cam.x, f.pos.y - cam.y, f.pos.z - cam.z);
                ms.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180 - f.cuerpo));
                ms.scale(-0.9375f, -0.9375f, 0.9375f);
                ms.translate(0, -1.501f, 0);
                m.young = false;
                m.riding = false;
                m.attackTime = 0;
                m.swimAmount = 0;
                m.crouching = f.agachado;
                m.setAllVisible(true);
                m.prepareMobModel(p, f.anda, f.cuanto, 0);
                m.setupAnim(p, f.anda, Math.min(1, f.cuanto), p.tickCount, Mth.wrapDegrees(f.cabeza - f.cuerpo), f.mira);
                m.renderToBuffer(ms, buffers.getBuffer(RenderType.eyes(NEON)), 0xF000F0, OverlayTexture.NO_OVERLAY, color);
                ms.popPose();
            }
        }
        buffers.endBatch(RenderType.eyes(NEON));
    }

    /** El mundo se abre un poco al acelerar. */
    @SubscribeEvent
    public static void vista(ComputeFovModifierEvent event) {
        if (dentro > 0)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + 0.1f * dentro));
    }

    // ------------------------------------------------------------------ los sonidos

    @SubscribeEvent
    public static void sonido(PlaySoundEvent event) {
        SoundInstance s = event.getSound();
        LocalPlayer p = Minecraft.getInstance().player;
        if (s == null || p == null || dentro < 0.3f || s instanceof TickableSoundInstance || s instanceof Grave || s.isLooping())
            return;
        SoundSource f = s.getSource();
        if (f == SoundSource.MASTER || f == SoundSource.MUSIC || f == SoundSource.RECORDS || f == SoundSource.VOICE || s.getLocation().getNamespace().equals(VoltajeCromo.MOD_ID))
            return;
        event.setSound(new Grave(s));
    }

    /** El mismo sonido, casi una octava más abajo. */
    private record Grave(SoundInstance s) implements SoundInstance {

        @Override
        public ResourceLocation getLocation() {
            return s.getLocation();
        }

        @Override
        @Nullable
        public WeighedSoundEvents resolve(SoundManager m) {
            return s.resolve(m);
        }

        @Override
        public Sound getSound() {
            return s.getSound();
        }

        @Override
        public SoundSource getSource() {
            return s.getSource();
        }

        @Override
        public boolean isLooping() {
            return s.isLooping();
        }

        @Override
        public boolean isRelative() {
            return s.isRelative();
        }

        @Override
        public int getDelay() {
            return s.getDelay();
        }

        @Override
        public float getVolume() {
            return s.getVolume();
        }

        @Override
        public float getPitch() {
            return s.getPitch() * 0.56f;
        }

        @Override
        public double getX() {
            return s.getX();
        }

        @Override
        public double getY() {
            return s.getY();
        }

        @Override
        public double getZ() {
            return s.getZ();
        }

        @Override
        public Attenuation getAttenuation() {
            return s.getAttenuation();
        }
    }
}
