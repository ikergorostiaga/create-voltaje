package com.voltaje.espacio.venus;

import java.util.Map;
import java.util.WeakHashMap;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.asteroides.NaveMineraEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;
import com.voltaje.espacio.red.Red;
import com.voltaje.espacio.rover.RoverEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * El calor de Venus: el cuerpo se va calentando (de 0 a 100) según los grados que haya y lo que se lleve puesto. A tope, el traje se
 * derrite y uno se abrasa. Con el traje espacial normal se aguanta medio minuto en el llano; blindado, algo más de uno; y con las cuatro
 * piezas térmicas, diez. Se enfría en un sitio con aire, dentro de un vehículo cerrado o por encima de las nubes. Y en las nubes, el ácido.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Calor {

    /** Los segundos que se aguanta en el llano con cada cosa. */
    public static final int NADA = 4, TRAJE = 32, BLINDADO = 80, TERMICO = 600;
    public static final ResourceKey<DamageType> DANO = ResourceKey.create(Registries.DAMAGE_TYPE, VoltajeEspacio.rl("calor_venus")),
            ACIDO = ResourceKey.create(Registries.DAMAGE_TYPE, VoltajeEspacio.rl("acido_venus"));
    private static final EquipmentSlot[] PIEZAS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static final Map<Player, Float> CALOR = new WeakHashMap<>();
    /** Lo que ha dicho el servidor, en el juego del jugador. */
    private static float visto = 0;

    private Calor() {
    }

    public static boolean termico(ItemStack s) {
        return s.getOrDefault(EspacioRegistro.TERMICO.get(), false);
    }

    private static boolean todas(LivingEntity v, java.util.function.Predicate<ItemStack> que) {
        for (EquipmentSlot h : PIEZAS)
            if (!que.test(v.getItemBySlot(h)))
                return false;
        return true;
    }

    /** Los segundos que aguanta en el llano con lo que lleva. */
    public static int aguanta(LivingEntity v) {
        if (!Oxigeno.trajeEntero(v))
            return NADA;
        return todas(v, Calor::termico) ? TERMICO : todas(v, s -> TrajeEspacialItem.blindado(s) || termico(s)) ? BLINDADO : TRAJE;
    }

    /** Si está a cubierto: dentro de algo cerrado, o donde llegue el aire de una máquina. */
    public static boolean refugiado(LivingEntity v) {
        Entity m = v.getRootVehicle();
        return m instanceof CoheteLunarEntity || m instanceof GondolaEntity || m instanceof RoverEntity r && r.conAire() || m instanceof NaveMineraEntity n && n.conAire()
                || Oxigeno.ZONAS.en(v.level(), v.getEyePosition()) != null;
    }

    public static float de(Player p) {
        return CALOR.getOrDefault(p, 0f);
    }

    public static void poner(Player p, float calor) {
        CALOR.put(p, Math.clamp(calor, 0, 100));
        if (p instanceof ServerPlayer s && s.connection != null)
            PacketDistributor.sendToPlayer(s, new Red.Calor(de(p)));
    }

    /** Lo que dice el servidor. */
    public static void ver(float calor) {
        visto = calor;
    }

    public static float visto() {
        return visto;
    }

    /** Lo que sube (o baja, si es menos de 0) por segundo. */
    public static float ritmo(LivingEntity v) {
        if (refugiado(v))
            return -9;
        int g = Venus.grados(v.getY());
        if (g <= 60)
            return -5;
        float f = (g - 60) / 405f;
        if (v.hasEffect(MobEffects.FIRE_RESISTANCE))
            f *= 0.6f;
        BlockPos b = v.blockPosition();
        if (v.isInLava() || v.level().getBlockState(b.below()).is(Venus.ARDE))
            f *= 1.8f;
        return 100f / aguanta(v) * f;
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0)
            return;
        if (!Venus.es(p.level())) {
            if (de(p) > 0)
                poner(p, 0);
            return;
        }
        segundo(p);
    }

    /** Un segundo de Venus: el calor y el ácido. */
    public static void segundo(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (p.isCreative() || p.isSpectator() || !p.isAlive()) {
            if (de(p) > 0)
                poner(p, 0);
            return;
        }
        float antes = de(p), ahora = Math.clamp(antes + ritmo(p), 0, 100);
        if (ahora != antes)
            poner(p, ahora);
        if (Venus.grados(p.getY()) > 400 && Oxigeno.trajeEntero(p) && p.onGround())
            Logro.dar(p, "suelo_venus");
        if (ahora >= 100) {
            boolean entero = Oxigeno.trajeEntero(p);
            p.displayClientMessage(Component.literal(entero ? "¡El traje se está derritiendo!" : "¡Te abrasas!").withStyle(ChatFormatting.RED), true);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7f, 0.6f);
            level.sendParticles(ParticleTypes.LAVA, p.getX(), p.getY() + 1, p.getZ(), 4, 0.25, 0.5, 0.25, 0);
            for (EquipmentSlot h : PIEZAS)
                if (!p.getItemBySlot(h).isEmpty())
                    p.getItemBySlot(h).hurtAndBreak(10, p, h);
            p.igniteForSeconds(2);
            p.hurt(p.damageSources().source(DANO), entero ? 3 : 6);
        } else if (ahora >= 75 && antes < 75) {
            p.displayClientMessage(Component.literal("El traje no aguanta más: busca sombra fría, una góndola o sube").withStyle(ChatFormatting.GOLD), true);
            p.playNotifySound(EspacioRegistro.SON_POCO_AIRE.get(), SoundSource.PLAYERS, 0.8f, 0.7f);
        }
        acido(p, level);
    }

    /** Dentro de las nubes. El traje entero lo para, pero se va picando; el térmico y el blindado, ni eso. */
    private static void acido(ServerPlayer p, ServerLevel level) {
        if (!Venus.enNubes(level, p.getEyeY()) || refugiado(p) || !level.canSeeSky(BlockPos.containing(p.getEyePosition())))
            return;
        if (aguanta(p) >= BLINDADO)
            return;
        for (EquipmentSlot h : PIEZAS)
            if (!p.getItemBySlot(h).isEmpty())
                p.getItemBySlot(h).hurtAndBreak(2, p, h);
        level.sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 1, p.getZ(), 8, 0.3, 0.6, 0.3, 0.01);
        if (!Oxigeno.trajeEntero(p)) {
            p.hurt(p.damageSources().source(ACIDO), 2);
            p.displayClientMessage(Component.literal("¡Las nubes son de ácido!").withStyle(ChatFormatting.YELLOW), true);
        }
    }
}
