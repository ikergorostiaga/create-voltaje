package com.voltaje.cromo.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** El ojo táctico: el zoom con su rueda, y las siluetas de enemigos y cofres detrás de las paredes. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class OjoCliente {

    /** Los aumentos que ha elegido con la rueda, y los de ahora (se acerca y se aleja suave). */
    private static float elegido = 4, aumento = 1, aumentoAntes = 1;
    private static boolean mirando = false;
    private static final List<BlockPos> COFRES = new ArrayList<>();
    private static final List<LivingEntity> SERES = new ArrayList<>();
    @Nullable
    static LivingEntity blanco;

    private OjoCliente() {
    }

    static boolean mirando() {
        return mirando;
    }

    static float aumento(float pt) {
        return Mth.lerp(pt, aumentoAntes, aumento);
    }

    static float elegido() {
        return elegido;
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Cuerpo.Puesto ojo = p == null || mc.level == null || !p.isAlive() ? null : Cuerpo.activo(p, Implante.OJO_TACTICO);
        aumentoAntes = aumento;
        if (ojo == null) {
            mirando = false;
            aumento = 1;
            blanco = null;
            SERES.clear();
            COFRES.clear();
            return;
        }
        boolean quiere = CromoTeclas.ZOOM.isDown() && mc.screen == null && !p.isScoping();
        float tope = ojo.valor(1);
        if (quiere != mirando) {
            mirando = quiere;
            p.playSound(CromoRegistro.SON_ZOOM.get(), 0.35f, quiere ? 1.1f : 0.85f);
        }
        elegido = Mth.clamp(elegido, 1.5f, tope);
        aumento = Mth.lerp(0.45f, aumento, mirando ? elegido : 1);
        if (Math.abs(aumento - 1) < 0.01f && !mirando)
            aumento = 1;
        double r = ojo.valor(0);
        SERES.clear();
        for (Entity e : mc.level.getEntities(p, p.getBoundingBox().inflate(r), e -> e instanceof LivingEntity && !(e instanceof ArmorStand) && e.isAlive() && !e.isSpectator()))
            if ((e instanceof Enemy || mirando) && e.distanceToSqr(p) <= r * r) {
                // al camuflado no lo encuentra ni el ojo
                Cuerpo c = Cuerpo.si(e);
                if (c == null || c.camuflaje <= 0)
                    SERES.add((LivingEntity) e);
            }
        blanco = mirando ? apuntado(p, r) : null;
        if (!mirando)
            COFRES.clear();
        else if (p.tickCount % 10 == 0 || COFRES.isEmpty())
            cofres(mc, p, r);
    }

    /** El que está más cerca del centro de la mira. */
    @Nullable
    private static LivingEntity apuntado(LocalPlayer p, double r) {
        Vec3 ojo = p.getEyePosition(), mira = p.getViewVector(1);
        LivingEntity mejor = null;
        double cuanto = 0.985 + 0.012 * Math.min(1, elegido / 12);
        for (LivingEntity e : SERES) {
            Vec3 v = e.getBoundingBox().getCenter().subtract(ojo);
            double c = v.normalize().dot(mira);
            if (c > cuanto) {
                cuanto = c;
                mejor = e;
            }
        }
        return mejor;
    }

    private static void cofres(Minecraft mc, LocalPlayer p, double r) {
        COFRES.clear();
        BlockPos aqui = p.blockPosition();
        int c0 = SectionPos.blockToSectionCoord(aqui.getX() - (int) r), c1 = SectionPos.blockToSectionCoord(aqui.getX() + (int) r), d0 = SectionPos.blockToSectionCoord(aqui.getZ() - (int) r),
                d1 = SectionPos.blockToSectionCoord(aqui.getZ() + (int) r);
        for (int x = c0; x <= c1; x++)
            for (int z = d0; z <= d1; z++) {
                LevelChunk chunk = mc.level.getChunkSource().getChunk(x, z, false);
                if (chunk == null)
                    continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (COFRES.size() < 256 && be instanceof Container c && c.getContainerSize() >= 18 && be.getBlockPos().distSqr(aqui) <= r * r)
                        COFRES.add(be.getBlockPos());
            }
    }

    // ------------------------------------------------------------------ el zoom

    @SubscribeEvent
    public static void vista(ViewportEvent.ComputeFov event) {
        float a = aumento((float) event.getPartialTick());
        if (a > 1.001f)
            event.setFOV(event.getFOV() / a);
    }

    /** De cerca, el ratón va más despacio. */
    @SubscribeEvent
    public static void raton(CalculatePlayerTurnEvent event) {
        if (aumento > 1.05f)
            event.setMouseSensitivity(event.getMouseSensitivity() / Math.sqrt(aumento));
    }

    @SubscribeEvent
    public static void rueda(InputEvent.MouseScrollingEvent event) {
        if (!mirando)
            return;
        elegido = event.getScrollDeltaY() > 0 ? elegido * 1.25f : elegido / 1.25f;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        if (aumento > 1.3f)
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ a través de las paredes

    /** Recibe cualquier dibujo y se queda solo con la forma, de un color. */
    private record Silueta(VertexConsumer vc, float r, float g, float b) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vc.addVertex(x, y, z).setColor(r, g, b, 1f);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    /** Para lo que no es cuerpo (nombres, sombras, líneas): no se dibuja. */
    private static final VertexConsumer NADA = new VertexConsumer() {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    };

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || SERES.isEmpty() && COFRES.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float t = mc.level.getGameTime() % 1000 + pt, late = 0.85f + 0.15f * Mth.sin(t * 0.25f);
        for (LivingEntity e : SERES) {
            if (e.isRemoved())
                continue;
            boolean malo = e instanceof Enemy, amigo = e instanceof Player;
            float r = (malo ? 0.75f : 0.1f) * late, g = (malo ? 0.06f : amigo ? 0.6f : 0.4f) * late, b = (malo ? 0.22f : amigo ? 0.25f : 0.55f) * late;
            VertexConsumer silueta = new Silueta(buffers.getBuffer(LuzCromo.DETRAS), r * 0.5f, g * 0.5f, b * 0.5f);
            MultiBufferSource todo = tipo -> cuerpo(tipo) ? silueta : NADA;
            double x = Mth.lerp(pt, e.xo, e.getX()) - cam.x, y = Mth.lerp(pt, e.yo, e.getY()) - cam.y, z = Mth.lerp(pt, e.zo, e.getZ()) - cam.z;
            EntityRenderer<? super LivingEntity> renderer = mc.getEntityRenderDispatcher().getRenderer(e);
            ms.pushPose();
            Vec3 mueve = renderer.getRenderOffset(e, pt);
            ms.translate(x + mueve.x, y + mueve.y, z + mueve.z);
            try {
                renderer.render(e, Mth.rotLerp(pt, e.yRotO, e.getYRot()), pt, ms, todo, 0xF000F0);
            } catch (RuntimeException ex) {
                // un modelo raro de otro mod: se queda sin silueta
            }
            ms.popPose();
            if (e == blanco)
                esquinas(buffers.getBuffer(LuzCromo.ENCIMA), ms, e.getBoundingBox().move(-e.getX() + x, -e.getY() + y, -e.getZ() + z).inflate(0.12 + 0.02 * Mth.sin(t * 0.4f)), malo ? 1 : 0.2f,
                        malo ? 0.15f : 0.9f, malo ? 0.35f : 1);
        }
        if (!COFRES.isEmpty()) {
            VertexConsumer vc = buffers.getBuffer(LuzCromo.ENCIMA);
            Matrix4f m = ms.last().pose();
            for (BlockPos p : COFRES) {
                AABB c = new AABB(p).deflate(0.04).move(-cam.x, -cam.y, -cam.z);
                double lejos = Math.sqrt(p.distToCenterSqr(cam));
                float a = (float) Mth.clamp(1.3 - lejos / 64, 0.35, 1) * late;
                LuzCromo.caja(vc, m, c, 1, 0.7f, 0.1f, 0.10f * a);
                LuzCromo.marco(vc, m, c, (float) Math.max(0.012, lejos * 0.0016 / Math.sqrt(aumento)), 1, 0.72f, 0.15f, 0.8f * a);
            }
        }
        buffers.endBatch(LuzCromo.DETRAS);
        buffers.endBatch(LuzCromo.ENCIMA);
    }

    private static boolean cuerpo(RenderType tipo) {
        return tipo.mode() == com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS && tipo.format() == com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY
                && !tipo.toString().contains("shadow") && !tipo.toString().contains("swirl");
    }

    /** Las ocho esquinas del que está en la mira. */
    private static void esquinas(VertexConsumer vc, PoseStack ms, AABB c, float r, float g, float b) {
        Matrix4f m = ms.last().pose();
        double l = Math.min(0.3, Math.min(c.getXsize(), c.getYsize()) * 0.3), f = 0.014;
        for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? c.minX : c.maxX, y = (i & 2) == 0 ? c.minY : c.maxY, z = (i & 4) == 0 ? c.minZ : c.maxZ;
            double sx = (i & 1) == 0 ? l : -l, sy = (i & 2) == 0 ? l : -l, sz = (i & 4) == 0 ? l : -l;
            LuzCromo.caja(vc, m, new AABB(x, y - f, z - f, x + sx, y + f, z + f), r, g, b, 0.9f);
            LuzCromo.caja(vc, m, new AABB(x - f, y, z - f, x + f, y + sy, z + f), r, g, b, 0.9f);
            LuzCromo.caja(vc, m, new AABB(x - f, y - f, z, x + f, y + f, z + sz), r, g, b, 0.9f);
        }
    }
}
