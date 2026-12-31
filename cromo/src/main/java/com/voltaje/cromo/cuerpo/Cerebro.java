package com.voltaje.cromo.cuerpo;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.compat.TorretasCompat;
import com.voltaje.cromo.cuerpo.Cuerpo.Puesto;
import com.voltaje.cromo.red.EfectoPayload;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Los implantes del cerebro: la cámara lenta, la furia y el hackeo. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Cerebro {

    public static final int FE_ACELERADOR = 4_000, FE_BERSERKER = 4_000, FE_HACKEO = 2_500;
    /** Los ticks entre hackeo y hackeo, y a cuántos bloques llega la cámara lenta. */
    public static final int RECARGA_HACKEO = 160, RADIO_LENTO = 24;
    /** En cámara lenta el mundo hace uno de cada tantos ticks. */
    public static final int FRENO = 4;

    /** Los que tienen el mundo frenado ahora, para no buscarlos con cada bicho. Uno en cada lado: en un jugador solo corren los dos a la vez. */
    private static final Map<LivingEntity, Boolean> FRENANDO = new WeakHashMap<>(), FRENANDO_CLIENTE = new WeakHashMap<>();

    private static final class Hackeado {
        int quedan, contagios;
        final UUID quien;

        Hackeado(int quedan, int contagios, UUID quien) {
            this.quedan = quedan;
            this.contagios = contagios;
            this.quien = quien;
        }
    }

    private static final Map<Mob, Hackeado> HACKEADOS = new WeakHashMap<>();

    private Cerebro() {
    }

    // ------------------------------------------------------------------ cada tick del que los lleva

    static void tick(ServerLevel server, LivingEntity e, Cuerpo c, int lentoAntes, int furiaAntes) {
        if (lentoAntes > 0 && c.lento == 0) {
            c.avisar();
            Armas.sonar(e, CromoRegistro.SON_LENTO_FIN.get(), 0.9f, 1);
            EfectoPayload.enviar(e, EfectoPayload.LENTO, 0);
        }
        if (furiaAntes > 0 && c.furia == 0) {
            c.avisar();
            // el bajón
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 0));
            if (e instanceof Player p)
                p.causeFoodExhaustion(12);
            EfectoPayload.enviar(e, EfectoPayload.FURIA, 0);
        }
        Puesto f = c.furia > 0 ? c.puesto(Implante.BERSERKER) : null;
        CuerpoEventos.atributo(e, Attributes.ATTACK_DAMAGE, "furia", f == null ? 0 : f.valor(2), Operation.ADD_MULTIPLIED_TOTAL);
        CuerpoEventos.atributo(e, Attributes.MOVEMENT_SPEED, "furia", f == null ? 0 : 0.25, Operation.ADD_MULTIPLIED_TOTAL);
        CuerpoEventos.atributo(e, Attributes.ATTACK_SPEED, "furia", f == null ? 0 : 0.35, Operation.ADD_MULTIPLIED_TOTAL);
        CuerpoEventos.atributo(e, Attributes.KNOCKBACK_RESISTANCE, "furia", f == null ? 0 : 0.5, Operation.ADD_VALUE);
        // en cámara lenta él va un poco más deprisa
        CuerpoEventos.atributo(e, Attributes.MOVEMENT_SPEED, "lento", c.lento > 0 ? 0.3 : 0, Operation.ADD_MULTIPLIED_TOTAL);
        CuerpoEventos.atributo(e, Attributes.ATTACK_SPEED, "lento", c.lento > 0 ? 0.5 : 0, Operation.ADD_MULTIPLIED_TOTAL);
        // los demás jugadores no se pueden parar: van pesados
        if (c.lento > 0 && c.lento % 5 == 0)
            for (Player p : server.getEntitiesOfClass(Player.class, e.getBoundingBox().inflate(RADIO_LENTO), p -> p != e && p.isAlive() && !p.isSpectator() && !p.isCreative())) {
                Cuerpo suyo = Cuerpo.si(p);
                if (suyo == null || suyo.lento <= 0)
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 3, true, false, false));
            }
        if (c.subidaTotal > 0)
            subir(server, e, c);
    }

    // ------------------------------------------------------------------ la cámara lenta

    public static boolean acelerar(LivingEntity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null || c.frito > 0 ? null : c.puesto(Implante.ACELERADOR);
        if (p == null || p.recarga > 0 || !(e.level() instanceof ServerLevel) || !c.gastar(FE_ACELERADOR))
            return false;
        c.lento = Math.round(p.valor(0) * 20);
        p.recarga = c.lento + Math.round(p.valor(1) * 20);
        c.avisar();
        Armas.sonar(e, CromoRegistro.SON_LENTO.get(), 1, 1);
        EfectoPayload.enviar(e, EfectoPayload.LENTO, 1);
        com.voltaje.cromo.LogrosCromo.dar(e, "camara_lenta");
        return true;
    }

    /** Lo llama cada cuerpo en su tick, en los dos lados. */
    static void apuntar(LivingEntity e, Cuerpo c) {
        Map<LivingEntity, Boolean> m = e.level().isClientSide ? FRENANDO_CLIENTE : FRENANDO;
        if (c.lento > 0)
            m.put(e, true);
        else if (!m.isEmpty())
            m.remove(e);
    }

    /** Quién tiene frenado a ese, o null. Los que se mueven solos (Create) y los que lleva un jugador no se tocan. */
    @Nullable
    public static LivingEntity freno(Entity x) {
        Map<LivingEntity, Boolean> m = x.level().isClientSide ? FRENANDO_CLIENTE : FRENANDO;
        if (m.isEmpty() || !(x instanceof Mob || x instanceof Projectile || x instanceof ItemEntity || x instanceof ExperienceOrb || x instanceof FallingBlockEntity || x instanceof PrimedTnt))
            return null;
        if (x.getControllingPassenger() instanceof Player)
            return null;
        LivingEntity quien = null;
        for (LivingEntity e : m.keySet()) {
            if (e.level() != x.level() || !e.isAlive() || e.distanceToSqr(x) > RADIO_LENTO * RADIO_LENTO)
                continue;
            // el que va rápido, lo suyo y lo que lanza no se frenan
            if (x == e || x instanceof Projectile p && p.getOwner() == e || x == e.getVehicle() || Cuerpo.si(x) != null && Cuerpo.si(x).lento > 0)
                return null;
            quien = e;
        }
        return quien;
    }

    /** En el servidor, tres de cada cuatro ticks no pasan. En el cliente lo hace {@code LentoCliente}, para que además se vea suave. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alPasar(EntityTickEvent.Pre event) {
        Entity x = event.getEntity();
        if (x.level().isClientSide || FRENANDO.isEmpty() || x.level().getGameTime() % FRENO == 0 || freno(x) == null)
            return;
        event.setCanceled(true);
        // para él no ha pasado el tiempo
        x.tickCount--;
    }

    // ------------------------------------------------------------------ la furia

    public static boolean enfurecer(LivingEntity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null || c.frito > 0 ? null : c.puesto(Implante.BERSERKER);
        if (p == null || p.recarga > 0 || !(e.level() instanceof ServerLevel) || !c.gastar(FE_BERSERKER))
            return false;
        c.furia = Math.round(p.valor(0) * 20);
        p.recarga = c.furia + Math.round(p.valor(1) * 20);
        c.avisar();
        e.removeEffect(MobEffects.WEAKNESS);
        e.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        Armas.sonar(e, CromoRegistro.SON_FURIA.get(), 1, 1);
        EfectoPayload.enviar(e, EfectoPayload.FURIA, 1);
        return true;
    }

    @SubscribeEvent
    public static void alDanar(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity e) || e == event.getEntity() || event.getNewDamage() <= 0)
            return;
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null || c.furia <= 0 ? null : c.puesto(Implante.BERSERKER);
        if (p != null)
            e.heal(event.getNewDamage() * p.valor(3));
    }

    /** Cada muerte alarga la furia un poco. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alMatar(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity e))
            return;
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null || c.furia <= 0 ? null : c.puesto(Implante.BERSERKER);
        if (p != null) {
            c.furia = Math.min(Math.round(p.valor(0) * 20), c.furia + 30);
            c.avisar();
        }
    }

    // ------------------------------------------------------------------ el hackeo

    public static boolean hackeado(@Nullable Entity e) {
        return e instanceof Mob m && HACKEADOS.containsKey(m);
    }

    /** Si eso se puede hackear, y si no, por qué. Vale en los dos lados. */
    @Nullable
    public static String pega(LivingEntity e, @Nullable LivingEntity x, BlockPos bloque) {
        if (x != null) {
            if (x instanceof Player)
                return Armas.vale(e, x) ? null : "No puedes hackear a ese jugador";
            if (!(x instanceof Mob))
                return "Eso no tiene cerebro que hackear";
            return x.getMaxHealth() > 200 ? "Su mente es demasiado fuerte" : null;
        }
        return bloqueHackeable(e.level(), bloque) ? null : "Mira a un monstruo, una torreta, un cajero o una puerta de hierro";
    }

    public static boolean bloqueHackeable(Level level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.getBlock() instanceof DoorBlock d && !d.type().canOpenByHand() || s.getBlock() instanceof TrapDoorBlock && s.is(net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR)
                || ModList.get().isLoaded("voltaje_defensa") && TorretasCompat.torreta(level, pos) || s.getBlock() instanceof com.voltaje.cromo.ciudad.bloque.CajeroBlock;
    }

    /** El bloque hackeable al que mira, o null. Vale en los dos lados. */
    @Nullable
    public static BlockPos bloqueMirado(LivingEntity e, double alcance) {
        Vec3 ojo = e.getEyePosition();
        BlockHitResult r = e.level().clip(new ClipContext(ojo, ojo.add(e.getLookAngle().scale(alcance)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, e));
        return r.getType() == HitResult.Type.BLOCK && bloqueHackeable(e.level(), r.getBlockPos()) ? r.getBlockPos() : null;
    }

    /** Empieza a subir el virus a lo que mira. Dice si ha empezado. */
    public static boolean hackear(LivingEntity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null || c.frito > 0 ? null : c.puesto(Implante.CUBIERTA_HACKEO);
        if (p == null || p.recarga > 0 || c.subidaTotal > 0 || !(e.level() instanceof ServerLevel))
            return false;
        double alcance = p.valor(0);
        LivingEntity x = Armas.mirado(e, alcance, 0.35);
        BlockPos b = x != null ? BlockPos.ZERO : bloqueMirado(e, alcance);
        if (x == null && b == null || pega(e, x, b) != null || !c.gastar(FE_HACKEO))
            return false;
        c.subida = 0;
        c.subidaA = x == null ? -1 : x.getId();
        c.subidaBloque = b;
        c.subidaTotal = tarda(x);
        p.recarga = RECARGA_HACKEO;
        c.avisar();
        Armas.sonar(e, CromoRegistro.SON_HACKEO.get(), 0.7f, 1);
        // -2: a un bloque
        EfectoPayload.enviar(e, EfectoPayload.SUBIENDO, x == null ? -2 : x.getId());
        return true;
    }

    /** Los ticks que tarda en subir el virus: más cuanto más fuerte es. Vale en los dos lados. */
    public static int tarda(@Nullable LivingEntity x) {
        return x == null ? 24 : Math.clamp(Math.round(12 + x.getMaxHealth() * 0.45f), 16, 70);
    }

    private static void subir(ServerLevel server, LivingEntity e, Cuerpo c) {
        Puesto p = c.puesto(Implante.CUBIERTA_HACKEO);
        Entity x = c.subidaA < 0 ? null : server.getEntity(c.subidaA);
        Vec3 donde = c.subidaA < 0 ? Vec3.atCenterOf(c.subidaBloque) : x == null ? null : x.position();
        boolean corta = p == null || c.frito > 0 || donde == null || x != null && (!x.isAlive() || !e.hasLineOfSight(x)) || donde.distanceTo(e.position()) > p.valor(0) + 6;
        if (corta) {
            c.subidaTotal = 0;
            if (p != null)
                p.recarga = 40;
            c.avisar();
            Armas.sonar(e, CromoRegistro.SON_HACKEO_FALLO.get(), 0.7f, 1);
            EfectoPayload.enviar(e, EfectoPayload.SUBIENDO, -1);
            return;
        }
        if (++c.subida < c.subidaTotal)
            return;
        c.subidaTotal = 0;
        c.avisar();
        com.voltaje.cromo.LogrosCromo.dar(e, "hackeo");
        int dura = Math.round(p.valor(1) * 20);
        Armas.sonar(e, CromoRegistro.SON_HACKEADO.get(), 0.9f, 1);
        if (x instanceof Player otro)
            freir(otro, dura / 3);
        else if (x instanceof Mob m)
            infectar(server, m, dura, Math.round(p.valor(2)), e.getUUID());
        else if (x == null) {
            BlockState s = server.getBlockState(c.subidaBloque);
            if (s.getBlock() instanceof DoorBlock d)
                d.setOpen(e, server, s, c.subidaBloque, !d.isOpen(s));
            else if (s.getBlock() instanceof TrapDoorBlock) {
                server.setBlock(c.subidaBloque, s.cycle(TrapDoorBlock.OPEN), Block.UPDATE_ALL);
                server.playSound(null, c.subidaBloque, net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
            } else if (s.getBlock() instanceof com.voltaje.cromo.ciudad.bloque.CajeroBlock)
                com.voltaje.cromo.ciudad.bloque.CajeroBlock.hackear(server, c.subidaBloque, e);
            else if (ModList.get().isLoaded("voltaje_defensa"))
                TorretasCompat.apagar(server, c.subidaBloque, dura * 2);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, donde.x, donde.y, donde.z, 24, 0.4, 0.4, 0.4, 0.2);
        }
    }

    /** A un jugador se le apaga todo el cromo un rato. */
    public static void freir(LivingEntity x, int ticks) {
        Cuerpo c = Cuerpo.si(x);
        x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        if (c != null) {
            c.frito = Math.max(c.frito, ticks);
            c.camuflaje = c.lento = c.furia = 0;
            c.agarrado = -1;
            CuerpoEventos.repasar(x, c);
        }
        EfectoPayload.enviar(x, EfectoPayload.FRITO, ticks);
    }

    public static void infectar(ServerLevel server, Mob m, int ticks, int contagios, UUID quien) {
        HACKEADOS.put(m, new Hackeado(ticks, contagios, quien));
        olvidar(m);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX(), m.getY() + m.getBbHeight() * 0.7, m.getZ(), 18, 0.3, 0.3, 0.3, 0.2);
        EfectoPayload.enviar(m, EfectoPayload.HACKEADO, ticks);
    }

    private static void olvidar(Mob m) {
        m.setTarget(null);
        m.setLastHurtByMob(null);
        m.getNavigation().stop();
        m.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        m.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
    }

    /** Cada tick de un hackeado: busca pelea entre los suyos y, si puede, los contagia. */
    static void enloquecer(ServerLevel server, Mob m) {
        if (HACKEADOS.isEmpty())
            return;
        Hackeado h = HACKEADOS.get(m);
        if (h == null)
            return;
        if (--h.quedan <= 0 || !m.isAlive()) {
            HACKEADOS.remove(m);
            olvidar(m);
            EfectoPayload.enviar(m, EfectoPayload.HACKEADO, 0);
            return;
        }
        if (h.quedan % 8 != 0)
            return;
        LivingEntity ya = m.getTarget();
        if (ya == null || !ya.isAlive() || ya instanceof Player || ya.distanceTo(m) > 24) {
            LivingEntity x = server.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(18, 6, 18), o -> o != m && o.isAlive() && o instanceof Enemy).stream()
                    // antes a los que siguen bien; si están todos hackeados, entre ellos
                    .min(Comparator.comparingDouble(o -> m.distanceToSqr(o) + (hackeado(o) ? 1000 : 0))).orElse(null);
            if (x != null) {
                m.setTarget(x);
                m.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, x, 200);
                if (x instanceof Mob otro && (hackeado(otro) || !(otro.getTarget() instanceof Player))) {
                    otro.setTarget(m);
                    otro.setLastHurtByMob(m);
                }
            }
        }
        if (h.contagios > 0 && h.quedan % 24 == 0) {
            List<Mob> cerca = server.getEntitiesOfClass(Mob.class, m.getBoundingBox().inflate(6, 3, 6), x -> x != m && x.isAlive() && x instanceof Enemy && !hackeado(x) && x.getMaxHealth() <= 200);
            if (!cerca.isEmpty()) {
                h.contagios--;
                Mob x = cerca.get(m.getRandom().nextInt(cerca.size()));
                infectar(server, x, h.quedan, 0, h.quien);
                Vec3 a = m.getBoundingBox().getCenter(), b = x.getBoundingBox().getCenter();
                for (int i = 0; i <= 12; i++) {
                    Vec3 v = a.lerp(b, i / 12.0);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.x, v.y, v.z, 1, 0.03, 0.03, 0.03, 0);
                }
                Armas.sonar(x, CromoRegistro.SON_HACKEADO.get(), 0.5f, 1.4f);
            }
        }
    }

    /** Mientras está hackeado no va a por ningún jugador. */
    @SubscribeEvent
    public static void alApuntar(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof Player && hackeado(event.getEntity()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void alVer(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Mob m && event.getEntity() instanceof ServerPlayer p) {
            Hackeado h = HACKEADOS.get(m);
            if (h != null)
                PacketDistributor.sendToPlayer(p, new EfectoPayload(m.getId(), EfectoPayload.HACKEADO, h.quedan));
        }
    }
}
