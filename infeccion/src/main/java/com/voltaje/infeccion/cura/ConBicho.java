package com.voltaje.infeccion.cura;

import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Un objeto que se usa en un ser vivo antes que nada: un aldeano, si no, abriría su tienda. */
public interface ConBicho {

    InteractionResult usarEn(ItemStack s, Player p, LivingEntity e);

    @EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID)
    final class Avisos {

        private Avisos() {
        }

        @SubscribeEvent
        public static void alTocar(PlayerInteractEvent.EntityInteract event) {
            ItemStack s = event.getItemStack();
            if (!(s.getItem() instanceof ConBicho c) || !(event.getTarget() instanceof LivingEntity e) || event.getEntity().getCooldowns().isOnCooldown(s.getItem()))
                return;
            InteractionResult r = c.usarEn(s, event.getEntity(), e);
            if (r != InteractionResult.PASS) {
                event.setCanceled(true);
                event.setCancellationResult(r);
            }
        }
    }
}
