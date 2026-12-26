package com.voltaje.client;

import java.util.EnumMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.genetica.Cuerpo;
import com.voltaje.genetica.Gen;
import com.voltaje.genetica.QuimeraEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.Wolf;

/**
 * Dibuja una quimera con el modelo de verdad del bicho que le da el cuerpo, la piel mezclada con los colores del otro y las piezas
 * de su gen encima. Para eso hace falta tener uno de mentira de cada, que nunca sale al mundo.
 */
public class QuimeraRenderer extends EntityRenderer<QuimeraEntity> {

    private static final Map<Gen, PartialModel> PIEZAS = new EnumMap<>(Gen.class);
    private static final PartialModel ALA = parte("ala"), ALA2 = parte("ala2"), SILLA = parte("silla");

    static {
        for (Gen g : Gen.values())
            if (g != Gen.ALAS)
                PIEZAS.put(g, parte(g.id()));
    }

    /** Lo que hace falta para dibujar una: el bicho de mentira, su modelo y la piel. */
    private record Molde(LivingEntity bicho, EntityModel<LivingEntity> modelo, MezclaPieles.Piel piel) {
    }

    private static final Object SIN_MOLDE = new Object();

    public QuimeraRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    /** Para que se carguen los modelos de las piezas al arrancar. */
    public static void preparar() {
    }

    private static PartialModel parte(String n) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/quimera_" + n));
    }

    @Nullable
    private static Molde molde(QuimeraEntity e) {
        if (e.dibujo == null)
            e.dibujo = hacer(e.level(), e.tipoCuerpo(), e.tipoGen());
        return e.dibujo instanceof Molde m ? m : null;
    }

    @SuppressWarnings("unchecked")
    private static Object hacer(net.minecraft.world.level.Level level, EntityType<?> a, EntityType<?> b) {
        try {
            Entity ea = a.create(level), eb = b.create(level);
            var disp = Minecraft.getInstance().getEntityRenderDispatcher();
            if (!(ea instanceof LivingEntity vivo) || eb == null || !(disp.getRenderer(ea) instanceof LivingEntityRenderer<?, ?> ra))
                return SIN_MOLDE;
            ResourceLocation ta = ((EntityRenderer<Entity>) (EntityRenderer<?>) ra).getTextureLocation(ea), tb = ((EntityRenderer<Entity>) disp.getRenderer(eb)).getTextureLocation(eb);
            return new Molde(vivo, (EntityModel<LivingEntity>) ra.getModel(), MezclaPieles.de(ta, tb));
        } catch (RuntimeException ex) {
            com.mojang.logging.LogUtils.getLogger().warn("No se puede dibujar la mezcla de {} y {}: {}", a, b, ex.toString());
            return SIN_MOLDE;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(QuimeraEntity e) {
        Molde m = molde(e);
        return m == null ? ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png") : m.piel.textura();
    }

    @Override
    protected float getShadowRadius(QuimeraEntity e) {
        return Math.min(1.6f, e.getBbWidth() * 0.6f);
    }

    @Override
    public void render(QuimeraEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        Molde m = molde(e);
        if (m != null) {
            ms.pushPose();
            dibujar(e, m, pt, ms, buffer, luz);
            ms.popPose();
        }
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private void dibujar(QuimeraEntity e, Molde m, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        Cuerpo c = e.cuerpo();
        float esc = e.escala(), t = e.tickCount + pt;
        float cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot), cabeza = Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - cuerpo), mira = Mth.lerp(pt, e.xRotO, e.getXRot());
        int capa = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e.hurtTime > 0 || e.deathTime > 0));
        ms.mulPose(Axis.YP.rotationDegrees(180 - cuerpo));
        if (e.deathTime > 0)
            ms.mulPose(Axis.ZP.rotationDegrees(Math.min(1, Mth.sqrt((e.deathTime + pt - 1) / 20f * 1.6f)) * 90));
        ms.scale(esc, esc, esc);
        float alas = Mth.lerp(pt, e.alasAntes, e.alas);
        if (alas > 0) // volando, el cuerpo se inclina hacia donde va
            ms.mulPose(Axis.XP.rotationDegrees(-Mth.clamp(mira, -40, 40) * 0.5f * alas));
        postura(e, m.bicho, cuerpo, cabeza, mira);
        // ---- el cuerpo, igual que lo dibuja el juego
        ms.pushPose();
        ms.scale(-c.dibujo(), -c.dibujo(), c.dibujo());
        ms.translate(0, -1.501, 0);
        float anda = e.isInSittingPose() ? 0 : Math.min(1, e.walkAnimation.speed(pt)), paso = e.walkAnimation.position(pt);
        m.modelo.attackTime = e.getAttackAnim(pt);
        m.modelo.riding = false;
        m.modelo.young = false;
        m.modelo.prepareMobModel(m.bicho, paso, anda, pt);
        m.modelo.setupAnim(m.bicho, paso, anda, balanceo(m.bicho, t, alas), cabeza, mira);
        m.modelo.renderToBuffer(ms, buffer.getBuffer(RenderType.entityCutoutNoCull(m.piel.textura())), luz, capa);
        ms.popPose();
        // ---- y lo que le ha crecido
        ms.pushPose();
        ms.translate(0, c.espalda(), -c.hombros());
        float k = Mth.clamp(c.medio() / 0.3125f, 0.45f, 2.4f);
        ms.scale(k, k, k);
        if (sentado(e, m.bicho))
            ms.mulPose(Axis.XP.rotationDegrees(30));
        piezas(e, m, alas, t, ms, buffer, luz);
        ms.popPose();
        if (e.montura()) {
            ms.pushPose();
            ms.translate(0, c.espalda(), -(c.hombros() - 0.35f) * 0.6f);
            ms.scale(k, k, k);
            poner(SILLA, ms, buffer, luz, 0xFFFFFF);
            ms.popPose();
        }
    }

    private static boolean sentado(QuimeraEntity e, LivingEntity m) {
        return e.isInSittingPose() && m instanceof TamableAnimal;
    }

    private void piezas(QuimeraEntity e, Molde m, float alas, float t, PoseStack ms, MultiBufferSource buffer, int luz) {
        Gen g = e.gen();
        if (g == Gen.ALAS || e.tiene(Gen.ALAS)) {
            // plegadas van hacia atrás y pegadas; abiertas baten, y planeando apenas
            float bate = Mth.sin(t * (e.subir || e.getDeltaMovement().y > 0.1 ? 0.75f : 0.28f)) * (e.subir || e.getDeltaMovement().y > 0.1 ? 34 : 13);
            for (int s = -1; s <= 1; s += 2) {
                ms.pushPose();
                if (s < 0)
                    ms.mulPose(Axis.ZP.rotationDegrees(180));
                ms.translate(4.4 / 16, s * -1 / 16.0, 0);
                ms.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(alas, 62, 6)));
                ms.mulPose(Axis.ZP.rotationDegrees(s * (Mth.lerp(alas, 34 + Mth.sin(t * 0.08f) * 2, 8) + bate * alas)));
                poner(ALA, ms, buffer, luz, m.piel.color());
                ms.translate(12 / 16f, 0, 0);
                ms.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(alas, 38, 8)));
                ms.mulPose(Axis.ZP.rotationDegrees(s * (Mth.lerp(alas, 6, 4) + Mth.sin(t * 0.28f - 0.9f) * 12 * alas)));
                poner(ALA2, ms, buffer, luz, m.piel.color());
                ms.popPose();
            }
        }
        if (g == Gen.ALAS)
            return;
        int brillo = g == Gen.FUEGO || g == Gen.TELETRANSPORTE ? LightTexture.FULL_BRIGHT : luz;
        if (g == Gen.TELETRANSPORTE) {
            ms.translate(0, 2 / 16f + Mth.sin(t * 0.07f) * 0.06f, 2 / 16f);
            ms.mulPose(Axis.YP.rotationDegrees(t * 2.2f % 360));
        }
        poner(PIEZAS.get(g), ms, buffer, brillo, 0xFFFFFF);
    }

    /** Una pieza con su punto (8, 8, 8) aquí. */
    private static void poner(PartialModel p, PoseStack ms, MultiBufferSource buffer, int luz, int color) {
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        VertexConsumer vc = buffer.getBuffer(Sheets.cutoutBlockSheet());
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), vc, null, p.get(), (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, luz,
                OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }

    /** Lo que casi todos los modelos usan como reloj, algunos lo usan para la cola o las alas. */
    private static float balanceo(LivingEntity m, float t, float alas) {
        if (m instanceof Wolf)
            return 0.95f + Mth.sin(t * 0.5f) * 0.05f;
        if (m instanceof Chicken || m instanceof Parrot)
            return alas > 0 ? (Mth.sin(t * 1.4f) + 1) * alas : 0;
        if (m instanceof Squid)
            return 0.3f + Mth.sin(t * 0.1f) * 0.2f;
        return t;
    }

    /** Pone al de mentira igual que está la quimera: algunos modelos se lo preguntan a él. */
    private static void postura(QuimeraEntity e, LivingEntity m, float cuerpo, float cabeza, float mira) {
        m.tickCount = e.tickCount;
        m.yBodyRot = m.yBodyRotO = cuerpo;
        m.yHeadRot = m.yHeadRotO = cuerpo + cabeza;
        m.setYRot(cuerpo);
        m.yRotO = cuerpo;
        m.setXRot(mira);
        m.xRotO = mira;
        m.setOnGround(true);
        m.setDeltaMovement(e.getDeltaMovement());
        m.setPose(Pose.STANDING);
        if (m instanceof TamableAnimal d)
            d.setInSittingPose(e.isInSittingPose());
    }
}
