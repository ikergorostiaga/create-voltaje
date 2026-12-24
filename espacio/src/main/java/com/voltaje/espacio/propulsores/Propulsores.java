package com.voltaje.espacio.propulsores;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.gravedad.Gravedad;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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

/** Volar con los propulsores montados en la mochila espacial: cuatro chorros de gas que gastan energía. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Propulsores {

    public static final int CAPACIDAD = 400_000, ENTRADA = 20_000;
    /** Lo que gastan en cada tick de vuelo, con poca gravedad y con la de la Tierra. */
    private static final int POCO = 25, MUCHO = 100;
    private static final ResourceLocation VUELO = VoltajeEspacio.rl("propulsores");

    private Propulsores() {
    }

    /** Si esa mochila los lleva montados. */
    public static boolean tiene(ItemStack mochila) {
        return mochila.getItem() instanceof TrajeEspacialItem && mochila.getOrDefault(EspacioRegistro.PROPULSORES.get(), false);
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        AttributeInstance vuelo = p.level().isClientSide ? null : p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (vuelo == null)
            return;
        ItemStack mochila = p.getItemBySlot(EquipmentSlot.CHEST);
        int energia = tiene(mochila) ? ObjetoConEnergia.energia(mochila) : 0;
        boolean habia = vuelo.hasModifier(VUELO);
        if (energia > 0 && !habia)
            vuelo.addTransientModifier(new AttributeModifier(VUELO, 1, AttributeModifier.Operation.ADD_VALUE));
        else if (energia <= 0 && habia) {
            vuelo.removeModifier(VUELO);
            if (!p.isCreative() && !p.isSpectator() && p.getAbilities().flying && !p.mayFly()) {
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
            }
        }
        if (energia <= 0 || !p.getAbilities().flying || p.isSpectator() || !(p.level() instanceof ServerLevel server))
            return;
        p.fallDistance = 0;
        if (!p.isCreative())
            ObjetoConEnergia.setEnergia(mochila, Math.max(0, energia - (Gravedad.en(server, p.position()) < 0.5 ? POCO : MUCHO)));
        if (p.tickCount % 2 == 0)
            chorros(server, p);
        if (p.tickCount % 14 == 0)
            server.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_PROPULSOR.get(), SoundSource.PLAYERS, 0.35f, 0.95f + p.getRandom().nextFloat() * 0.1f);
        if (p.tickCount % 20 == 0 && p instanceof ServerPlayer sp)
            Logro.dar(sp, "propulsores");
    }

    /** Un soplo de gas por cada una de las cuatro esquinas de la mochila. */
    private static void chorros(ServerLevel server, Player p) {
        Vec3 atras = Vec3.directionFromRotation(0, p.yBodyRot).scale(-1), lado = new Vec3(-atras.z, 0, atras.x);
        for (int x = -1; x <= 1; x += 2)
            for (int y = 0; y < 2; y++) {
                if (p.getRandom().nextBoolean())
                    continue;
                Vec3 d = p.position().add(atras.scale(0.42)).add(lado.scale(0.42 * x)).add(0, y == 0 ? 0.75 : 1.4, 0);
                server.sendParticles(ParticleTypes.POOF, d.x, d.y, d.z, 0, atras.x * 0.5 + lado.x * x * 0.4, y == 0 ? -1 : 0.25, atras.z * 0.5 + lado.z * x * 0.4, 0.16);
            }
    }
}
