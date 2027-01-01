package com.voltaje.espacio.oxigeno;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.Zonas;
import com.voltaje.espacio.asteroides.NaveMineraEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.europa.BatiscafoEntity;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.espacio.rover.RoverEntity;
import com.voltaje.espacio.venus.GondolaEntity;
import com.voltaje.espacio.venus.MantaEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * El aire. En la Luna y en Marte no hay: hace falta el traje espacial entero con aire en la mochila, o estar donde llegue el aire de un generador
 * de oxígeno. Sin él se gastan las burbujas de siempre, y luego se ahoga uno. El traje también vale debajo del agua.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Oxigeno {

    /** Los segundos de aire que caben en un traje y en una bombona. */
    public static final int TRAJE = 900, BOMBONA = 600;
    /** Adonde llega el aire de los generadores: su habitación, o una burbuja si están al aire libre. */
    public static final Zonas ZONAS = new Zonas();

    private Oxigeno() {
    }

    /** Si en ese sitio se respira sin traje. */
    public static boolean hayAire(Level level, Vec3 p) {
        return !Astro.sinAire(level) || ZONAS.en(level, p) != null;
    }

    /** Si ahí donde tiene la cabeza le hace falta el aire del traje. */
    public static boolean loNecesita(LivingEntity v) {
        if (v.getRootVehicle() instanceof CoheteLunarEntity || v.getRootVehicle() instanceof GondolaEntity || v.getRootVehicle() instanceof RoverEntity r && r.conAire() || v.getRootVehicle() instanceof BatiscafoEntity b && b.conAire()
                || v.getRootVehicle() instanceof NaveMineraEntity n && n.conAire())
            return false;
        return !hayAire(v.level(), v.getEyePosition()) || v.isEyeInFluid(FluidTags.WATER);
    }

    /** El traje de Voltaje: Héroe, con la visera cerrada, trae su propio aire y no se acaba. */
    public static boolean airePropio(LivingEntity v) {
        return v.getTags().contains("voltaje_aire_propio");
    }

    public static boolean trajeEntero(LivingEntity v) {
        if (airePropio(v))
            return true;
        for (EquipmentSlot h : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
            if (!(v.getItemBySlot(h).getItem() instanceof TrajeEspacialItem))
                return false;
        return true;
    }

    public static int aire(ItemStack s) {
        return s.getOrDefault(EspacioRegistro.OXIGENO.get(), 0);
    }

    public static void poner(ItemStack s, int segundos) {
        s.set(EspacioRegistro.OXIGENO.get(), Math.max(0, segundos));
    }

    /** El aire de la mochila del traje que lleva puesto, o -1 si no la lleva. */
    public static int aireDe(LivingEntity v) {
        if (airePropio(v))
            return TRAJE;
        ItemStack s = v.getItemBySlot(EquipmentSlot.CHEST);
        return s.getItem() instanceof TrajeEspacialItem ? aire(s) : -1;
    }

    /** Mete aire en el traje y en las bombonas que lleve. Dice si ha metido algo. */
    public static boolean rellenar(Player p, int segundos) {
        ItemStack t = p.getItemBySlot(EquipmentSlot.CHEST);
        if (t.getItem() instanceof TrajeEspacialItem && aire(t) < TRAJE) {
            poner(t, Math.min(TRAJE, aire(t) + segundos));
            return true;
        }
        for (ItemStack s : p.getInventory().items)
            if (s.getItem() instanceof BombonaItem && aire(s) < BOMBONA) {
                poner(s, Math.min(BOMBONA, aire(s) + segundos));
                return true;
            }
        return false;
    }

    // ------------------------------------------------------------------ respirar

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alRespirar(LivingBreatheEvent event) {
        LivingEntity v = event.getEntity();
        boolean sinAire = Astro.sinAire(v.level());
        // los monstruos y los robots no respiran, y las mantas viven en el aire de Venus
        if (v instanceof MantaEntity || !(v instanceof Player) && !(sinAire && (v instanceof Animal || v instanceof AbstractVillager)))
            return;
        if (!loNecesita(v)) {
            // también en el rover por debajo del agua
            if (sinAire || v.isEyeInFluid(FluidTags.WATER))
                event.setCanBreathe(true);
            return;
        }
        if (v instanceof Player && trajeEntero(v) && aireDe(v) > 0) {
            event.setCanBreathe(true);
            return;
        }
        if (!sinAire)
            return;
        event.setCanBreathe(v instanceof Player p && (p.isCreative() || p.isSpectator()));
        event.setConsumeAirAmount(2);
    }

    /** Cada segundo, el traje gasta aire si hace falta, y avisa cuando queda poco. */
    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 20 != 0 || p.isCreative() || p.isSpectator() || !p.isAlive() || airePropio(p) || !trajeEntero(p) || !loNecesita(p))
            return;
        ItemStack s = p.getItemBySlot(EquipmentSlot.CHEST);
        int antes = aire(s);
        if (antes <= 0)
            return;
        poner(s, antes - 1);
        if (antes == 121 || antes == 61 || antes == 31 || antes == 1) {
            p.displayClientMessage(Component.literal(antes == 1 ? "¡El traje se ha quedado sin aire!" : "Queda poco aire en el traje: " + (antes - 1) + " segundos")
                    .withStyle(antes > 61 ? ChatFormatting.GOLD : ChatFormatting.RED), true);
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_POCO_AIRE.get(), SoundSource.PLAYERS, 0.8f, antes > 61 ? 1 : 1.25f);
        }
    }

    /** El aire, como en un reloj: 14:35. */
    public static String reloj(int segundos) {
        return segundos / 60 + ":" + (segundos % 60 < 10 ? "0" : "") + segundos % 60;
    }
}
