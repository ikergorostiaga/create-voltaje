package com.voltaje.enjambre.client;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Forma;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.level.Level;

/** La forma de una criatura: se dibuja la criatura de verdad, pero hecha de chapas de nanites y con las juntas encendidas. */
public final class Disfraz {

    private static final ResourceLocation CHAPA = VoltajeEnjambre.rl("textures/entity/chapa.png"), JUNTAS = VoltajeEnjambre.rl("textures/entity/juntas.png");
    /** El muñeco que hace de cada jugador. */
    private static final Map<LivingEntity, LivingEntity> MUNECOS = new java.util.WeakHashMap<>();
    /** Los de las pantallas, uno por criatura. */
    private static final Map<String, LivingEntity> MUESTRAS = new HashMap<>();

    private Disfraz() {
    }

    static void olvidar() {
        MUNECOS.clear();
        MUESTRAS.clear();
    }

    @Nullable
    private static LivingEntity crear(Forma f, Level l) {
        try {
            if (f.tipo.create(l) instanceof LivingEntity e) {
                e.setSilent(true);
                if (e instanceof Mob m)
                    m.setNoAi(true);
                return e;
            }
        } catch (RuntimeException | LinkageError x) {
            // no se puede: se queda con el cuerpo de siempre
        }
        return null;
    }

    @Nullable
    public static LivingEntity muestra(Forma f, Level l) {
        LivingEntity e = MUESTRAS.get(f.id);
        if (e == null || e.level() != l)
            MUESTRAS.put(f.id, e = crear(f, l));
        return e;
    }

    @Nullable
    private static LivingEntity muneco(LivingEntity p, Forma f) {
        LivingEntity e = MUNECOS.get(p);
        if (e == null || e.getType() != f.tipo || e.level() != p.level()) {
            e = crear(f, p.level());
            if (e == null)
                return null;
            MUNECOS.put(p, e);
            copiar(p, e);
        }
        return e;
    }

    /** El muñeco hace lo mismo que el jugador. */
    private static void copiar(LivingEntity p, LivingEntity e) {
        e.tickCount = p.tickCount;
        e.setPos(p.getX(), p.getY(), p.getZ());
        e.xo = e.xOld = p.xo;
        e.yo = e.yOld = p.yo;
        e.zo = e.zOld = p.zo;
        e.setYRot(p.getYRot());
        e.yRotO = p.yRotO;
        e.setXRot(p.getXRot());
        e.xRotO = p.xRotO;
        e.yBodyRot = p.yBodyRot;
        e.yBodyRotO = p.yBodyRotO;
        e.yHeadRot = p.yHeadRot;
        e.yHeadRotO = p.yHeadRotO;
        e.setOnGround(p.onGround());
        e.hurtTime = p.hurtTime;
        e.hurtDuration = p.hurtDuration;
        e.deathTime = p.deathTime;
        e.attackAnim = p.attackAnim;
        e.oAttackAnim = p.oAttackAnim;
        e.swinging = p.swinging;
        e.setDeltaMovement(p.getDeltaMovement());
        e.setShiftKeyDown(p.isShiftKeyDown());
        e.setSprinting(p.isSprinting());
    }

    public static void tick(LivingEntity p, Cuerpo c) {
        Forma f = c.forma(p.level());
        if (f == null) {
            MUNECOS.remove(p);
            return;
        }
        LivingEntity e = muneco(p, f);
        if (e == null)
            return;
        // los peces miran si están en el agua para no tumbarse
        if (f.sabe(Forma.NADA))
            e.baseTick();
        copiar(p, e);
        double dx = p.getX() - p.xo, dz = p.getZ() - p.zo;
        e.walkAnimation.update(Math.min(1, (float) Math.sqrt(dx * dx + dz * dz) * 4), 0.4f);
        boolean aire = !p.onGround();
        if (e instanceof Bat x) {
            x.setResting(false);
            x.flyAnimationState.startIfStopped(x.tickCount);
        } else if (e instanceof Chicken x) {
            x.oFlap = x.flap;
            x.oFlapSpeed = x.flapSpeed;
            x.flapSpeed = Mth.clamp(x.flapSpeed + (aire ? 1.2f : -0.3f), 0, 1);
            x.flap += aire ? 1.6f : 0;
        } else if (e instanceof Parrot x) {
            x.oFlap = x.flap;
            x.oFlapSpeed = x.flapSpeed;
            x.flapSpeed = Mth.clamp(x.flapSpeed + (aire ? 1.2f : -0.3f), 0, 1);
            x.flap += aire ? 1.8f : 0;
        }
    }

    // ------------------------------------------------------------------ el dibujo

    /** Lo dibuja en los pies del jugador. Si no se puede, dice que no. */
    static boolean dibujar(LivingEntity p, Cuerpo c, Forma f, PoseStack ms, MultiBufferSource b, int luz, float pt) {
        LivingEntity e = muneco(p, f);
        if (e == null)
            return false;
        // dentro del inventario el juego gira al jugador a mano: que el muñeco gire igual
        e.yBodyRot = p.yBodyRot;
        e.yBodyRotO = p.yBodyRotO;
        e.yHeadRot = p.yHeadRot;
        e.yHeadRotO = p.yHeadRotO;
        e.setXRot(p.getXRot());
        e.xRotO = p.xRotO;
        float t = c.cambia + pt, k = Mth.clamp(t / 9, 0, 1), talla = f.escala * (k < 1 ? 0.25f + 0.75f * k + 0.25f * Mth.sin(k * Mth.PI) : 1);
        ms.pushPose();
        ms.scale(talla, talla, talla);
        cuerpo(e, ms, b, luz, pt, c.color, c.piel());
        ms.popPose();
        if (t < 18)
            EfectosCliente.remolino(b.getBuffer(Celulas.tipo()), ms.last(), f.medida.width() * 0.6f + 0.1f + t * 0.03f, f.medida.height(), 110, 1 - t / 18, p.tickCount + pt, c.color, luz);
        return true;
    }

    /** La criatura, tres veces: la suya apagada, las chapas encima y las juntas encendidas. */
    @SuppressWarnings("unchecked")
    public static <E extends LivingEntity> void cuerpo(E e, PoseStack ms, MultiBufferSource b, int luz, float pt, int color, @Nullable Materia piel) {
        EntityRenderer<E> r = (EntityRenderer<E>) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
        float yaw = Mth.rotLerp(pt, e.yRotO, e.getYRot());
        int chapa = piel == null ? 0xFFFFFF : piel.color;
        r.render(e, yaw, pt, ms, t -> new Tinte(b.getBuffer(t), suyo(t) ? 0x9AA8B8 : 0xFFFFFF, 1, 1), luz);
        r.render(e, yaw, pt, ms, t -> suyo(t) ? new Tinte(b.getBuffer(RenderType.entityTranslucent(CHAPA)), chapa, 1, 2) : NADA, luz);
        r.render(e, yaw, pt, ms, t -> suyo(t) ? new Tinte(b.getBuffer(RenderType.eyes(JUNTAS)), color, 0.75f + 0.25f * Mth.sin((e.tickCount + pt) * 0.13f), 2) : NADA, luz);
    }

    /** ¿Es el cuerpo de la criatura, y no sus ojos, su nombre o un brillo? */
    private static boolean suyo(RenderType t) {
        if (t.format() != DefaultVertexFormat.NEW_ENTITY)
            return false;
        String s = t.toString();
        return !s.contains("eyes") && !s.contains("glint") && !s.contains("swirl") && !s.contains("emissive") && !s.contains("item") && !s.contains("outline");
    }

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

    /** Pinta lo mismo con otro color y con el dibujo más o menos repetido. */
    private record Tinte(VertexConsumer a, int color, float fuerza, float veces) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            a.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int al) {
            a.setColor((int) (r * (color >> 16 & 255) / 255 * fuerza), (int) (g * (color >> 8 & 255) / 255 * fuerza), (int) (b * (color & 255) / 255 * fuerza), al);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            a.setUv(u * veces, v * veces);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            a.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            a.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            a.setNormal(x, y, z);
            return this;
        }
    }
}
