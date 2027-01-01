package com.voltaje.heroe.client;

import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Un jugador con traje: se esconde lo que el traje tapa, se cambia de postura y, si vuela deprisa, se tumba. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID, value = Dist.CLIENT)
public final class JugadorCliente {

    private static final NonNullList<ItemStack> ARMADURA = NonNullList.withSize(4, ItemStack.EMPTY);
    private static boolean dentro = false;

    private JugadorCliente() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void antes(RenderLivingEvent.Pre<?, ?> event) {
        dentro = false;
        if (!(event.getEntity() instanceof AbstractClientPlayer p) || !(event.getRenderer().getModel() instanceof PlayerModel<?> m))
            return;
        Puesto x = Puesto.si(p);
        if (x == null || !x.lleva() || p.isInvisible())
            return;
        float pt = event.getPartialTick(), k = x.montaje(pt);
        // lo que ya tapa el traje no se dibuja, para que no asome
        if (k >= Pieza.CASCO.encaja()) {
            m.hat.visible = false;
            if (k >= 1 && x.visera < 0.02f)
                m.head.visible = false;
        }
        if (k >= Pieza.TORSO.encaja())
            m.body.visible = m.jacket.visible = false;
        if (k >= Pieza.ANTEBRAZO_D.encaja())
            m.rightArm.visible = m.rightSleeve.visible = false;
        if (k >= Pieza.ANTEBRAZO_I.encaja())
            m.leftArm.visible = m.leftSleeve.visible = false;
        if (k >= Pieza.MUSLO_D.encaja())
            m.rightLeg.visible = m.rightPants.visible = false;
        if (k >= Pieza.MUSLO_I.encaja())
            m.leftLeg.visible = m.leftPants.visible = false;
        dentro = true;
        var arm = p.getInventory().armor;
        for (int i = 0; i < 4; i++) {
            ARMADURA.set(i, arm.get(i));
            arm.set(i, ItemStack.EMPTY);
        }
        Poses.Postura q = Poses.de(p, pt);
        m.crouching = q.aterriza > 0.4f || m.crouching && !x.volando && q.vuelo < 0.1f;
        m.swimAmount = 0;
        m.rightArmPose = m.leftArmPose = Poses.TRAJE.getValue();
        Poses.pendiente = true;
        event.getPoseStack().pushPose();
        TrajeCapa.inclinar(event.getPoseStack(), p, q, pt);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void despues(RenderLivingEvent.Post<?, ?> event) {
        if (!dentro || !(event.getEntity() instanceof AbstractClientPlayer p))
            return;
        dentro = false;
        event.getPoseStack().popPose();
        for (int i = 0; i < 4; i++)
            p.getInventory().armor.set(i, ARMADURA.get(i));
        if (event.getRenderer().getModel() instanceof PlayerModel<?> m)
            m.setAllVisible(true);
    }
}
