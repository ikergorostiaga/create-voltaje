package com.voltaje.infeccion.mal;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.bicho.MutadoEntity;
import com.voltaje.infeccion.foco.Transformar;
import com.voltaje.infeccion.red.Red;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

/** Cómo va la enfermedad: sube sola, da síntomas (y algo de fuerza), y al final convierte. */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID)
public final class Enfermedad {

    /** Los animales y la gente que se pueden contagiar. */
    public static final TagKey<EntityType<?>> CONTAGIABLE = TagKey.create(Registries.ENTITY_TYPE, VoltajeInfeccion.rl("contagiable"));
    public static final ResourceKey<DamageType> MUTACION = ResourceKey.create(Registries.DAMAGE_TYPE, VoltajeInfeccion.rl("mutacion"));
    public static final DustParticleOptions VERDE = new DustParticleOptions(new Vector3f(0.45f, 0.75f, 0.15f), 1.1f), VENENO = new DustParticleOptions(new Vector3f(0.55f, 0.1f, 0.35f), 1.2f);

    private Enfermedad() {
    }

    public static boolean puede(LivingEntity e) {
        if (e instanceof Player p)
            return !p.isCreative() && !p.isSpectator();
        return !(e instanceof Mutado) && e.getType().is(CONTAGIABLE);
    }

    /** Si algo le tapa la boca: la máscara de gas, o el traje antirradiación o un casco espacial. */
    public static boolean respiraBien(LivingEntity e) {
        var casco = e.getItemBySlot(EquipmentSlot.HEAD);
        // el traje de Voltaje: Héroe, con la visera cerrada, trae su propio aire
        return casco.is(InfeccionItems.MASCARA.get()) || casco.is(InfeccionItems.TAPA_LA_BOCA) || e.getTags().contains("voltaje_aire_propio");
    }

    /** Las esporas: a quien respira bien no le hacen nada. */
    public static void esporas(LivingEntity e, float cuanto) {
        if (respiraBien(e)) {
            if (e.tickCount % 40 == 0 && e.getItemBySlot(EquipmentSlot.HEAD).is(InfeccionItems.MASCARA.get()))
                e.getItemBySlot(EquipmentSlot.HEAD).hurtAndBreak(1, e, EquipmentSlot.HEAD);
        } else if (Contagio.sumar(e, cuanto) && e.tickCount % 60 == 0 && e instanceof Player)
            toser(e);
    }

    public static void toser(LivingEntity e) {
        e.level().playSound(null, e.getX(), e.getEyeY(), e.getZ(), InfeccionRegistro.SON_TOS.get(), SoundSource.PLAYERS, 0.9f, 0.9f + e.getRandom().nextFloat() * 0.2f);
        if (e.level() instanceof ServerLevel l) {
            var d = e.getLookAngle();
            l.sendParticles(VERDE, e.getX() + d.x * 0.4, e.getEyeY() - 0.1, e.getZ() + d.z * 0.4, 6, 0.12, 0.08, 0.12, 0.01);
        }
    }

    /** Se lo cuenta a él y a los que lo ven. */
    public static void avisar(LivingEntity e) {
        if (e instanceof ServerPlayer p && p.connection != null) {
            Contagio c = Contagio.de(p);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Red.Enfermo(p.getId(), c.nivel, c.inmune, c.freno));
        }
    }

    @SubscribeEvent
    public static void cadaTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity e) || !(e.level() instanceof ServerLevel l) || !e.isAlive())
            return;
        // el suelo infectado contagia poco a poco a lo que vive encima
        if (e.tickCount % 20 == 0 && !(e instanceof Mutado) && (e instanceof Player || e.getType().is(CONTAGIABLE)) && e.onGround()) {
            BlockState pisa = e.getBlockStateOn();
            if (pisa.is(Transformar.INFECCION))
                esporas(e, e instanceof Player ? 0.35f : 1.2f);
        }
        Contagio c = Contagio.si(e);
        if (c == null)
            return;
        if (c.inmune > 0 && --c.inmune == 0)
            avisar(e);
        if (c.nivel <= 0)
            return;
        if (c.freno > 0) {
            if (--c.freno == 0)
                avisar(e);
            return;
        }
        if (!puede(e))
            return;
        if (e instanceof ServerPlayer p)
            jugador(l, p, c);
        else {
            // un animal o un aldeano: en unos cuarenta segundos
            c.nivel += 0.125f;
            if (e.tickCount % 9 == 0)
                l.sendParticles(VERDE, e.getX(), e.getY(0.7), e.getZ(), 2, e.getBbWidth() * 0.35, e.getBbHeight() * 0.25, e.getBbWidth() * 0.35, 0);
            if (c.nivel >= 100 && e instanceof Mob m)
                MutadoEntity.convertir(l, m);
        }
    }

    private static void jugador(ServerLevel l, ServerPlayer p, Contagio c) {
        int antes = tramo(c.nivel);
        // unos diez minutos de principio a fin
        c.nivel += c.nivel < 50 ? 1 / 150f : 1 / 100f;
        int ahora = tramo(c.nivel);
        if (ahora != antes || p.tickCount % 40 == 0)
            avisar(p);
        if (ahora > antes)
            subeDeTramo(l, p, ahora);
        if (p.tickCount % 40 == 0) {
            if (c.nivel >= 50)
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, c.nivel >= 75 ? 1 : 0, true, false, false));
            if (c.nivel >= 75) {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, true, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 0, true, false, false));
            }
            if (c.nivel >= 25)
                p.causeFoodExhaustion(c.nivel / 60f);
        }
        if (p.getRandom().nextInt(c.nivel < 50 ? 700 : 400) == 0)
            toser(p);
        if (c.nivel >= 75 && p.getRandom().nextInt(900) == 0)
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 90, 0, true, false, false));
        if (c.nivel >= 100) {
            DamageSource d = l.damageSources().source(MUTACION);
            p.hurt(d, Float.MAX_VALUE);
            // un tótem lo salva por los pelos
            if (p.isAlive()) {
                c.nivel = 40;
                avisar(p);
            }
        }
    }

    private static int tramo(float n) {
        return n < 25 ? 0 : n < 50 ? 1 : n < 75 ? 2 : n < 90 ? 3 : 4;
    }

    private static void subeDeTramo(ServerLevel l, ServerPlayer p, int t) {
        String[] dice = { "", "Te arde la herida. Algo se mueve debajo de tu piel", "Los infectados ya no te miran como a una presa", "Tu brazo ya no parece tuyo", "Estás a punto de convertirte: necesitas la cura ya" };
        p.displayClientMessage(net.minecraft.network.chat.Component.literal(dice[t]).withStyle(t >= 3 ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GREEN), true);
        l.playSound(null, p.blockPosition(), InfeccionRegistro.SON_LATIDO.get(), SoundSource.PLAYERS, 1.5f, 1);
        if (t >= 3)
            l.playSound(null, p.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.PLAYERS, 0.7f, 0.7f);
        if (t == 3)
            LogrosInfeccion.dar(p, "brazo");
    }

    /** Estar enfermo no deja que las heridas se cierren tan deprisa. */
    @SubscribeEvent
    public static void alCurarse(LivingHealEvent event) {
        float n = Contagio.nivel(event.getEntity());
        if (n >= 50 && event.getEntity() instanceof Player)
            event.setAmount(event.getAmount() * 0.6f);
    }

    /** El que muere enfermo se levanta convertido, también los jugadores: con su cara, pero sin sus cosas. */
    @SubscribeEvent
    public static void alMorir(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel l) || e instanceof Mutado)
            return;
        boolean loMata = event.getSource().getEntity() instanceof Mutado;
        if (e instanceof ServerPlayer p) {
            if (Contagio.nivel(p) >= 60 || event.getSource().is(MUTACION)) {
                MutadoEntity.convertir(l, p);
                if (event.getSource().is(MUTACION))
                    LogrosInfeccion.dar(p, "mutado");
            }
        } else if (e instanceof Mob m && e.getType().is(CONTAGIABLE) && (loMata || Contagio.nivel(e) > 0)) {
            // no llega a morir: se levanta ya convertido
            event.setCanceled(true);
            MutadoEntity.convertir(l, m);
        }
    }

    /** Al entrar, al volver de la muerte y al ver a otro, hay que saber cómo está cada uno. */
    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        avisar(event.getEntity());
    }

    @SubscribeEvent
    public static void alVolver(PlayerEvent.PlayerRespawnEvent event) {
        avisar(event.getEntity());
    }

    @SubscribeEvent
    public static void alCambiar(PlayerEvent.PlayerChangedDimensionEvent event) {
        avisar(event.getEntity());
    }

    @SubscribeEvent
    public static void alVer(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer v && event.getEntity() instanceof ServerPlayer yo && Contagio.si(v) != null) {
            Contagio c = Contagio.de(v);
            PacketDistributor.sendToPlayer(yo, new Red.Enfermo(v.getId(), c.nivel, c.inmune, c.freno));
        }
    }
}
