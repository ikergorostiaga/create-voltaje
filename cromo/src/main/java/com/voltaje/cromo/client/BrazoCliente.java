package com.voltaje.cromo.client;

import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;

/** El brazo en primera persona, también con su cromo. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class BrazoCliente {

    private BrazoCliente() {
    }

    @SubscribeEvent
    public static void dibujar(RenderArmEvent event) {
        AbstractClientPlayer p = event.getPlayer();
        Cuerpo c = Cuerpo.si(p);
        if (c == null || c.vacio() || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r))
            return;
        if (c.camuflaje > 0) {
            event.setCanceled(true);
            return;
        }
        // el modelo, colocado como lo va a colocar el juego un momento después
        PlayerModel<AbstractClientPlayer> m = r.getModel();
        m.attackTime = 0;
        m.crouching = false;
        m.swimAmount = 0;
        m.setupAnim(p, 0, 0, 0, 0, 0);
        m.rightArm.xRot = m.leftArm.xRot = 0;
        CromoCapa.brazo(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), p, m, p.getSkin().model() == PlayerSkin.Model.SLIM, event.getArm(),
                Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    }
}
