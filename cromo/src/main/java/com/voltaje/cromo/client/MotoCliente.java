package com.voltaje.cromo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.moto.MotoEntity;
import com.voltaje.cromo.red.OrdenPayload;

import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** La moto vista por el jugador: la tecla del turbo, el ruido, la postura, la cámara y el velocímetro. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class MotoCliente {

    private static final String SUENA = VoltajeCromo.MOD_ID + "_suena";
    private static boolean pedido = false;
    private static float cabeza, cabezaAntes;

    private MotoCliente() {
    }

    private static MotoEntity mia() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof MotoEntity m ? m : null;
    }

    /** Si el que conduce es este jugador y pulsa la tecla de saltar. Cuando cambia, se entera el servidor. */
    public static boolean turbo(MotoEntity m, LivingEntity piloto) {
        boolean si = piloto instanceof LocalPlayer p && p.input.jumping && m.getEnergia() >= MotoEntity.GASTO_TURBO;
        if (si != pedido || si != m.turbo() && m.tickCount % 10 == 0) {
            if (si && !pedido)
                m.level().playLocalSound(m.getX(), m.getY(), m.getZ(), CromoRegistro.SON_MOTO_TURBO.get(), SoundSource.NEUTRAL, 0.9f, 1, false);
            pedido = si;
            CromoTeclas.orden(OrdenPayload.TURBO, si ? 1 : 0, 0);
        }
        return si;
    }

    /** El brazo está en el manillar: solo se ve la mano si lleva algo. */
    @SubscribeEvent
    public static void mano(net.neoforged.neoforge.client.event.RenderHandEvent event) {
        if (mia() != null && event.getItemStack().isEmpty())
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        MotoEntity m = mia();
        if (m != null)
            event.setDistance(Math.max(event.getDistance(), 5 + Math.abs(m.rapidez()) * 1.6f));
    }

    /** Desde encima, el mundo se ladea en las curvas. */
    @SubscribeEvent
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        MotoEntity m = mia();
        if (m != null)
            event.setRoll(event.getRoll() + m.tumbada((float) event.getPartialTick()) * (Minecraft.getInstance().options.getCameraType().isFirstPerson() ? 0.4f : 0.15f));
    }

    @SubscribeEvent
    public static void vista(ComputeFovModifierEvent event) {
        MotoEntity m = mia();
        if (m != null && event.getPlayer() == Minecraft.getInstance().player)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + 0.2f * Mth.clamp(Math.abs(m.rapidez()) - 0.3f, 0, 1.3f)));
    }

    // ------------------------------------------------------------------ los que van montados

    /** Se tumban con ella; el que conduce, además, echado hacia delante. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alDibujar(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (!(e.getVehicle() instanceof MotoEntity m) || PacienteCliente.enPantalla)
            return;
        float pt = event.getPartialTick(), yaw = m.getViewYRot(pt);
        // se puede mirar hacia atrás, pero el cuello del muñeco no da la vuelta entera: se le pone un tope solo mientras se dibuja
        cabeza = e.yHeadRot;
        cabezaAntes = e.yHeadRotO;
        e.yHeadRot = tope(cabeza, e.yBodyRot);
        e.yHeadRotO = tope(cabezaAntes, e.yBodyRotO);
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        Vec3 suelo = m.getPosition(pt).subtract(e.getPosition(pt));
        ms.translate(suelo.x, suelo.y, suelo.z);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        inclinar(m, pt, ms);
        ms.mulPose(Axis.YP.rotationDegrees(yaw));
        ms.translate(-suelo.x, -suelo.y, -suelo.z);
        boolean conduce = m.getFirstPassenger() == e;
        ms.translate(0, 0.6, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.mulPose(Axis.XP.rotationDegrees(conduce ? 24 : 10));
        ms.mulPose(Axis.YP.rotationDegrees(yaw));
        ms.translate(0, -0.6, 0);
        if (event.getRenderer().getModel() instanceof HumanoidModel<?> h) {
            HumanoidModel.ArmPose manos = (conduce ? PosesCromo.MOTO : PosesCromo.DETRAS).getValue();
            if (!(e instanceof com.voltaje.cromo.gente.PandilleroEntity) || e.getMainHandItem().isEmpty())
                h.rightArmPose = manos;
            h.leftArmPose = manos;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alAcabar(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity e = event.getEntity();
        if (e.getVehicle() instanceof MotoEntity && !PacienteCliente.enPantalla) {
            event.getPoseStack().popPose();
            e.yHeadRot = cabeza;
            e.yHeadRotO = cabezaAntes;
        }
    }

    private static float tope(float cabeza, float cuerpo) {
        return cuerpo + Mth.clamp(Mth.wrapDegrees(cabeza - cuerpo), -80, 80);
    }

    /** Lo que se mueve la moto entera, con el origen en el suelo y mirando hacia delante. */
    static void inclinar(MotoEntity m, float pt, PoseStack ms) {
        ms.translate(0, m.bache(pt), 0);
        ms.mulPose(Axis.ZP.rotationDegrees(m.tumbada(pt)));
        ms.translate(0, MotoEntity.RADIO_RUEDA, MotoEntity.EJE_DETRAS);
        ms.mulPose(Axis.XP.rotationDegrees(-m.morro(pt)));
        ms.translate(0, -MotoEntity.RADIO_RUEDA, -MotoEntity.EJE_DETRAS);
    }

    // ------------------------------------------------------------------ cada tick

    /** Lo llama la moto en cada tick. */
    public static void efectos(MotoEntity m) {
        Minecraft mc = Minecraft.getInstance();
        Level l = m.level();
        if (l != mc.level)
            return;
        var datos = m.getPersistentData();
        if (m.encendida() && !datos.getBoolean(SUENA)) {
            datos.putBoolean(SUENA, true);
            mc.getSoundManager().play(new Motor(m));
        }
        float v = Math.abs(m.rapidez());
        if (!m.onGround() || v < 0.05f)
            return;
        BlockState st = l.getBlockState(BlockPos.containing(m.getX(), m.getY() - 0.1, m.getZ()));
        float rad = m.getYRot() * Mth.DEG_TO_RAD, tumba = m.tumbada(1);
        Vec3 delante = new Vec3(-Mth.sin(rad), 0, Mth.cos(rad)), lado = new Vec3(Mth.cos(rad), 0, Mth.sin(rad)), rueda = m.position().add(delante.scale(MotoEntity.EJE_DETRAS));
        if (st.getRenderShape() != RenderShape.INVISIBLE && l.random.nextFloat() < v * 1.6f)
            l.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), rueda.x, rueda.y + 0.15, rueda.z, -delante.x * v * 3, 1.2, -delante.z * v * 3);
        // muy tumbada, los bajos rozan el suelo
        if (Math.abs(tumba) > 30 && l.random.nextInt(2) == 0) {
            Vec3 p = m.position().add(lado.scale(-0.34 * Math.signum(tumba)));
            for (int i = 0; i < 3; i++)
                l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.06, p.z, -delante.x * v * 0.8 + (l.random.nextDouble() - 0.5) * 0.2, 0.12, -delante.z * v * 0.8 + (l.random.nextDouble() - 0.5) * 0.2);
        }
        if (m.turbo())
            for (int i = -1; i <= 1; i += 2) {
                Vec3 p = m.position().add(delante.scale(-1.15)).add(lado.scale(0.16 * i));
                l.addParticle(ParticleTypes.END_ROD, p.x, p.y + 0.5, p.z, -delante.x * 0.1, 0.01, -delante.z * 0.1);
            }
    }

    /** El silbido eléctrico: más agudo cuanto más corre, y más fuerte con el turbo. */
    private static class Motor extends AbstractTickableSoundInstance {

        private final MotoEntity m;

        Motor(MotoEntity m) {
            super(CromoRegistro.SON_MOTO_MOTOR.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.m = m;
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
            if (m.isRemoved() || !m.encendida()) {
                m.getPersistentData().putBoolean(SUENA, false);
                stop();
                return;
            }
            x = m.getX();
            y = m.getY();
            z = m.getZ();
            float v = Math.min(1.7f, Math.abs(m.rapidez()));
            volume += (0.22f + v * 0.4f + (m.turbo() ? 0.2f : 0) - volume) * 0.2f;
            pitch += (0.55f + v * 0.75f - pitch) * 0.25f;
        }
    }

    // ------------------------------------------------------------------ el velocímetro

    /** Un arco de neón que se llena con la velocidad, los km/h en el medio y la batería debajo. */
    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        MotoEntity m = mia();
        if (m == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen())
            return;
        float v = Math.abs(m.rapidez());
        int color = 0xFF000000 | m.luces(), cx = g.guiWidth() - 52, cy = g.guiHeight() - 46;
        PoseStack ms = g.pose();
        int n = 28;
        for (int i = 0; i < n; i++) {
            float f = i / (float) (n - 1);
            boolean lleno = f * MotoEntity.TURBO_VELOCIDAD < v + 0.01f && v > 0.02f, rojo = f > MotoEntity.VELOCIDAD / MotoEntity.TURBO_VELOCIDAD;
            ms.pushPose();
            ms.translate(cx, cy, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(-120 + 240 * f));
            int c = lleno ? rojo ? 0xFFFFFFFF : color : rojo ? 0x60FFFFFF : 0x50000000 | color & 0xFFFFFF;
            g.fill(-1, -40, 1, lleno ? -31 : -34, c);
            ms.popPose();
        }
        Font f = mc.font;
        String kmh = String.valueOf(Math.round(v * 72));
        ms.pushPose();
        ms.translate(cx, cy - 11, 0);
        ms.scale(2, 2, 1);
        g.drawString(f, kmh, -f.width(kmh) / 2, 0, 0xFFFFFFFF, true);
        ms.popPose();
        g.drawCenteredString(f, "km/h", cx, cy + 7, 0xFF9FB4C4);
        // la batería
        float llena = m.getEnergia() / (float) MotoEntity.CAPACIDAD;
        g.fill(cx - 25, cy + 19, cx + 25, cy + 24, 0xB0060A10);
        g.fill(cx - 24, cy + 20, cx - 24 + Math.round(48 * llena), cy + 23, llena < 0.15f ? 0xFFFF4040 : color);
        boolean parpadea = (int) (Util.getMillis() / 120) % 2 == 0;
        String t = m.getEnergia() <= 0 ? "SIN BATERÍA" : m.turbo() ? "TURBO" : "Espacio: turbo";
        if (m.getFirstPassenger() == mc.player)
            g.drawCenteredString(f, t, cx, cy + 28, m.getEnergia() <= 0 ? 0xFFFF5050 : m.turbo() ? parpadea ? 0xFFFFFFFF : color : 0xFF7F93A3);
    }
}
