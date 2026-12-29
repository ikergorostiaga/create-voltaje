package com.voltaje.cromo.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.sillon.AsientoSillonEntity;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Las posturas de los que llevan cromo: tumbados en el sillón y ladeados al correr por la pared. Y el que está camuflado, que casi no se ve. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class PacienteCliente {

    /** Lo que se inclina el sillón, y dónde van los pies desde el centro del bloque de los pies: hacia la cabecera y hacia arriba. */
    static final float CUESTA = 22.5f * Mth.DEG_TO_RAD;
    static final double PIES = -6.2 / 16, ALTO = 9.3 / 16;

    /** Mientras se dibuja la muñeca de la pantalla del cuerpo: de pie y sin camuflar. */
    static boolean enPantalla = false;
    private static boolean dentro = false, girado = false;

    private PacienteCliente() {
    }

    /** Un punto del cuerpo tumbado, en el mundo: a {@code largo} bloques de los pies y {@code encima} de la espalda. */
    static Vec3 punto(SillonBlockEntity s, double largo, double lado, double encima) {
        Direction d = s.hacia(), r = d.getClockWise();
        double c = Math.cos(CUESTA), i = Math.sin(CUESTA);
        double fondo = PIES + largo * c - encima * i, alto = ALTO + largo * i + encima * c;
        return Vec3.atBottomCenterOf(s.getBlockPos()).add(d.getStepX() * fondo + r.getStepX() * lado, alto, d.getStepZ() * fondo + r.getStepZ() * lado);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void antes(RenderLivingEvent.Pre<?, ?> event) {
        if (dentro || enPantalla)
            return;
        LivingEntity e = event.getEntity();
        Cuerpo c = Cuerpo.si(e);
        if (c != null && c.camuflaje > 0 && e instanceof AbstractClientPlayer p && CamufladoRenderer.puede(p)) {
            event.setCanceled(true);
            dentro = true;
            try {
                CamufladoRenderer.dibujar(p, c, event.getPartialTick(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
            } finally {
                dentro = false;
            }
            return;
        }
        PoseStack ms = event.getPoseStack();
        float pt = event.getPartialTick();
        if (e.getVehicle() instanceof AsientoSillonEntity a && a.sillon() != null) {
            SillonBlockEntity s = a.sillon();
            Direction d = s.hacia();
            Vec3 pies = punto(s, 0, 0, 0), aqui = new Vec3(Mth.lerp(pt, e.xo, e.getX()), Mth.lerp(pt, e.yo, e.getY()), Mth.lerp(pt, e.zo, e.getZ()));
            girar(ms);
            ms.translate(pies.x - aqui.x, pies.y - aqui.y, pies.z - aqui.z);
            // de pie es hacia arriba; tumbado, hacia la cabecera y un poco hacia arriba
            float k = Mth.cos(CUESTA);
            ms.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(d.getStepX() * k, Mth.sin(CUESTA), d.getStepZ() * k)));
        } else if (c != null && c.pared != Cuerpo.PARED_NO) {
            girar(ms);
            float yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
            ms.mulPose(Axis.YP.rotationDegrees(-yaw));
            if (c.pared == Cuerpo.PARED_FRENTE)
                ms.mulPose(Axis.XP.rotationDegrees(-28));
            else
                ms.mulPose(Axis.ZP.rotationDegrees(c.pared == Cuerpo.PARED_DERECHA ? -24 : 24));
            ms.mulPose(Axis.YP.rotationDegrees(yaw));
        }
    }

    private static void girar(PoseStack ms) {
        ms.pushPose();
        girado = true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void despues(RenderLivingEvent.Post<?, ?> event) {
        if (girado && !dentro) {
            event.getPoseStack().popPose();
            girado = false;
        }
    }
}
