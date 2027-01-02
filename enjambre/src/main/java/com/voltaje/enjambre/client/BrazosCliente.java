package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Los brazos de nanites en primera persona: con la mano vacía, el suyo ({@link Postura#desdeDentro}); con un mapa o en la otra mano, colocado como el de siempre. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class BrazosCliente {

    /** La última vez que se dibujó la garra y desde cuándo se ve seguida. */
    private static float ultima = 0, desde = 0;

    private BrazosCliente() {
    }

    private static void brazo(PoseStack ms, MultiBufferSource b, int luz, CuerpoDibujo.Vista v, boolean derecho) {
        Anatomia.cielo(null);
        Anatomia.miembro(ms, b.getBuffer(Celulas.tipo()), luz, OverlayTexture.NO_OVERLAY, derecho ? Anatomia.Miembro.BRAZO_D : Anatomia.Miembro.BRAZO_I, v);
    }

    /** El brazo en reposo, y también cuando sujeta un mapa o da un puñetazo. */
    @SubscribeEvent
    public static void reposo(RenderArmEvent event) {
        Cuerpo c = Cuerpo.alien(event.getPlayer());
        if (c == null)
            return;
        event.setCanceled(true);
        if (c.nucleo > 0 || c.charco > 0.05f)
            return;
        boolean der = event.getArm() == HumanoidArm.RIGHT;
        float pt = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        ms.translate(der ? -5 / 16f : 5 / 16f, 2 / 16f, 0);
        ms.mulPose(Axis.ZP.rotation(der ? 0.05f : -0.05f));
        CuerpoDibujo.Vista v = CuerpoDibujo.Vista.de(c, event.getPlayer(), pt);
        v.codoD = v.codoI = 0;
        v.punoD = v.punoI = 0.35f + 0.08f * Mth.sin(v.tiempo * 0.06f);
        brazo(ms, event.getMultiBufferSource(), event.getPackedLight(), v, der);
        ms.popPose();
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && p.getVehicle() instanceof CapsulaEntity) {
            event.setCanceled(true);
            return;
        }
        Cuerpo c = Cuerpo.alien(p);
        if (c == null)
            return;
        if (c.nucleo > 0 || c.charco > 0.05f) {
            event.setCanceled(true);
            return;
        }
        boolean principal = event.getHand() == InteractionHand.MAIN_HAND;
        if (!principal || p.getMainArm() != HumanoidArm.RIGHT || p.isScoping())
            return;
        // con algo en la mano se ve la mano con ello, menos al dar el martillazo; los mapas a dos manos, tampoco
        if (!event.getItemStack().isEmpty() && c.golpe <= 0)
            return;
        event.setCanceled(true);
        if (p.isInvisible())
            return;
        float pt = event.getPartialTick();
        CuerpoDibujo.Vista v = CuerpoDibujo.Vista.de(c, p, pt);
        Postura.Datos d = PosturaCapa.datos(c, p, v.tiempo, pt);
        d.tajo = event.getSwingProgress();
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        // sube al soltar lo que se llevaba; lo del juego no vale, porque también baja la mano cada vez que se pega
        float ahora = p.tickCount + pt;
        if (ahora < ultima - 1 || ahora - ultima > 4)
            desde = ahora;
        ultima = ahora;
        float falta = 1 - Math.min(1, (ahora - desde) / 6);
        Postura.desdeDentro(ms, v, d, falta * falta);
        brazo(ms, event.getMultiBufferSource(), event.getPackedLight(), v, true);
        float luz = Math.max(v.come, v.tira);
        if (c.golpe <= 0 && luz > 0.02f) {
            Anatomia.hastaLaMano(ms, Anatomia.Miembro.BRAZO_D, v);
            ms.translate(0, 0.12, 0);
            float r = (v.color >> 16 & 255) / 255f, g = (v.color >> 8 & 255) / 255f, z = (v.color & 255) / 255f;
            LuzEnjambre.cruz(event.getMultiBufferSource().getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.28f * luz * (0.9f + 0.1f * Mth.sin(v.tiempo)), r, g, z, 0.7f * luz);
        }
        ms.popPose();
    }
}
