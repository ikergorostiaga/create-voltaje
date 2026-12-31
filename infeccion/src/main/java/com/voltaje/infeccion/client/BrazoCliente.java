package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;

/** Tu propio brazo, con las venas y, cuando ya estás muy mal, con la garra. */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID, value = Dist.CLIENT)
public final class BrazoCliente {

    private BrazoCliente() {
    }

    @SubscribeEvent
    public static void dibujar(RenderArmEvent event) {
        AbstractClientPlayer p = event.getPlayer();
        float n = EnfermoCliente.nivel(p);
        if (n < 25 || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r))
            return;
        // el modelo, colocado como lo va a colocar el juego un momento después
        PlayerModel<AbstractClientPlayer> m = r.getModel();
        m.attackTime = 0;
        m.crouching = false;
        m.swimAmount = 0;
        m.setupAnim(p, 0, 0, 0, 0, 0);
        m.rightArm.xRot = m.leftArm.xRot = 0;
        BroteCapa.brazo(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), m, n, event.getArm() == HumanoidArm.RIGHT,
                p.tickCount + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    }
}
