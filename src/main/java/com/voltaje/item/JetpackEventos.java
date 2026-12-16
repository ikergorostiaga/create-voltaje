package com.voltaje.item;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Da (o quita) el vuelo a quien lleve puesto el jetpack con energía. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class JetpackEventos {

    private static final ResourceLocation VUELO = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "jetpack");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide)
            return;
        AttributeInstance vuelo = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (vuelo == null)
            return;

        ItemStack pecho = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean puesto = pecho.getItem() instanceof JetpackItem;
        boolean puede = puesto && ObjetoConEnergia.energia(pecho) > 0;
        boolean tiene = vuelo.hasModifier(VUELO);

        if (puede && !tiene) {
            vuelo.addTransientModifier(new AttributeModifier(VUELO, 1.0, AttributeModifier.Operation.ADD_VALUE));
        } else if (!puede && tiene) {
            vuelo.removeModifier(VUELO);
            if (!player.isCreative() && !player.isSpectator() && player.getAbilities().flying && !player.mayFly()) {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }

        // Gasta energía y echa fuego mientras vuela (en creativo no gasta)
        if (puede && player.getAbilities().flying && !player.isCreative() && !player.isSpectator()) {
            int coste = VoltajeConfig.get(VoltajeConfig.JETPACK_FE_PER_TICK);
            ObjetoConEnergia.setEnergia(pecho, Math.max(0, ObjetoConEnergia.energia(pecho) - coste));
            player.fallDistance = 0;
            if (player.level() instanceof ServerLevel server && player.tickCount % 2 == 0) {
                Vec3 atras = Vec3.directionFromRotation(0, player.yBodyRot).scale(-0.3);
                double x = player.getX() + atras.x, y = player.getY() + 0.7, z = player.getZ() + atras.z;
                server.sendParticles(ParticleTypes.FLAME, x, y, z, 2, 0.08, 0.05, 0.08, 0.01);
                server.sendParticles(ParticleTypes.SMOKE, x, y - 0.2, z, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }
    }
}
