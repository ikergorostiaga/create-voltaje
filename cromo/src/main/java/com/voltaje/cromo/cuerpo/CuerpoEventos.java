package com.voltaje.cromo.cuerpo;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo.Puesto;
import com.voltaje.cromo.red.CuerpoPayload;
import com.voltaje.cromo.red.EfectoPayload;
import com.voltaje.cromo.red.EnergiaPayload;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que hacen los implantes, tick a tick y cuando pasa algo. Todo lo decide el servidor. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class CuerpoEventos {

    public static final int FE_CORAZON = 5_000, FE_GOLPE = 50, FE_SALTO = 30, FE_CAIDA = 20, FE_COMIDA = 500, FE_PARED = 10;
    /** Lo que sube el impulso del salto para llegar 1, 2 y 3 bloques más alto. */
    private static final double[] IMPULSO = { 0.15, 0.29, 0.40 };

    private CuerpoEventos() {
    }

    public static int feNanobots(Calidad c) {
        return new int[] { 300, 200, 100 }[c.ordinal()];
    }

    public static int feCamuflaje(Calidad c) {
        return new int[] { 3_000, 2_500, 2_000 }[c.ordinal()];
    }

    public static int feSupersalto(Calidad c) {
        return new int[] { 500, 400, 300 }[c.ordinal()];
    }

    // ------------------------------------------------------------------ cada tick

    @SubscribeEvent
    public static void jugador(PlayerTickEvent.Post event) {
        Cuerpo c = Cuerpo.si(event.getEntity());
        if (c != null)
            tick(event.getEntity(), c);
    }

    /** Los que no son jugadores: un monstruo también puede llevar implantes. */
    @SubscribeEvent
    public static void otros(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity e && !(e instanceof Player)) {
            Cuerpo c = Cuerpo.si(e);
            if (c != null)
                tick(e, c);
            if (e.level() instanceof ServerLevel server) {
                Armas.volar(server, e);
                if (e instanceof Mob m)
                    Cerebro.enloquecer(server, m);
            }
        }
    }

    private static void tick(LivingEntity e, Cuerpo c) {
        boolean escondido = c.camuflaje > 0;
        int lento = c.lento, furia = c.furia, frito = c.frito;
        c.contar();
        Cerebro.apuntar(e, c);
        if (!(e.level() instanceof ServerLevel server) || !e.isAlive())
            return;
        if (escondido && c.camuflaje == 0)
            destapar(e, c);
        if (e.tickCount % 10 == 0) {
            atributos(e, c);
            if (c.camuflaje > 0)
                perderDeVista(server, e);
        }
        if (e.tickCount % 20 == 0)
            cadaSegundo(server, e, c);
        curar(server, e, c);
        Armas.tick(server, e, c);
        Cerebro.tick(server, e, c, lento, furia);
        if (e instanceof Player p)
            Psicosis.tick(server, p, c);
        if (frito > 0 && c.frito == 0)
            c.avisar();
        if (c.pared != Cuerpo.PARED_NO) {
            e.resetFallDistance();
            if (!c.gastar(FE_PARED) || c.activo(Implante.PIERNAS_TITANIO) == null || e.onGround()) {
                c.pared = Cuerpo.PARED_NO;
                c.avisar();
            }
        }
        contarlo(e, c);
    }

    /** Se lo cuenta a quien haga falta: entero si ha cambiado algo, o solo la batería a su dueño. */
    private static void contarlo(LivingEntity e, Cuerpo c) {
        if (c.cambiado) {
            c.cambiado = false;
            c.energiaContada = c.energia();
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new CuerpoPayload(e.getId(), c.guardar()));
        } else if (c.energia() != c.energiaContada && e.tickCount % 10 == 0 && e instanceof ServerPlayer p) {
            c.energiaContada = c.energia();
            PacketDistributor.sendToPlayer(p, new EnergiaPayload(c.energia()));
        }
    }

    private static void cadaSegundo(ServerLevel server, LivingEntity e, Cuerpo c) {
        // la columna saca energía de los pasos
        Vec3 aqui = e.position();
        Puesto columna = c.puesto(Implante.COLUMNA_BATERIA);
        if (columna != null && c.antes != null && !e.isPassenger()) {
            double d = c.antes.distanceTo(aqui);
            if (d > 1.5 && d < 40)
                c.cargar(Math.round(columna.valor(1)), false);
        }
        c.antes = aqui;

        Puesto ojo = c.activo(Implante.OJO_NOCTURNO);
        if (ojo != null) {
            c.gastar(Implante.OJO_NOCTURNO.gasto(ojo.calidad));
            MobEffectInstance ya = e.getEffect(MobEffects.NIGHT_VISION);
            if (ya == null || !ya.isInfiniteDuration() && ya.getDuration() < 300)
                e.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, true, false, false));
            if (ojo.calidad.ordinal() >= 1)
                e.removeEffect(MobEffects.BLINDNESS);
            if (ojo.calidad.ordinal() >= 2)
                e.removeEffect(MobEffects.DARKNESS);
        } else
            apagarVision(e);

        Puesto tactico = c.activo(Implante.OJO_TACTICO);
        if (tactico != null)
            c.gastar(Implante.OJO_TACTICO.gasto(tactico.calidad));

        // los pulmones solo gastan donde hacen falta
        Puesto pulmones = c.activo(Implante.BRANQUIAS);
        if (pulmones != null && (c.sinAire || e.isEyeInFluid(FluidTags.WATER)))
            c.gastar(Implante.BRANQUIAS.gasto(pulmones.calidad));
        c.sinAire = false;

        if (e instanceof Player p)
            comer(server, p, c);
    }

    /** Quita la visión nocturna si la había puesto el ojo (la de una poción sí se ve en el inventario). */
    private static void apagarVision(LivingEntity e) {
        MobEffectInstance ya = e.getEffect(MobEffects.NIGHT_VISION);
        if (ya != null && ya.isAmbient() && !ya.isVisible() && !ya.showIcon())
            e.removeEffect(MobEffects.NIGHT_VISION);
    }

    // ------------------------------------------------------------------ atributos

    private static void atributos(LivingEntity e, Cuerpo c) {
        Puesto resorte = c.activo(Implante.PIERNAS_RESORTE), titanio = c.activo(Implante.PIERNAS_TITANIO), piel = c.activo(Implante.PIEL_BLINDADA),
                pulmones = c.activo(Implante.BRANQUIAS);
        if (c.energia() < FE_SALTO)
            resorte = null;
        if (c.energia() < FE_GOLPE)
            piel = null;
        atributo(e, Attributes.JUMP_STRENGTH, "salto", resorte != null ? IMPULSO[resorte.calidad.ordinal()] : titanio != null ? IMPULSO[0] : 0, Operation.ADD_VALUE);
        atributo(e, Attributes.SAFE_FALL_DISTANCE, "caida", resorte != null ? resorte.valor(1) : 0, Operation.ADD_VALUE);
        atributo(e, Attributes.ARMOR, "piel", piel != null ? piel.valor(0) : 0, Operation.ADD_VALUE);
        atributo(e, Attributes.ARMOR_TOUGHNESS, "piel", piel != null ? piel.valor(1) : 0, Operation.ADD_VALUE);
        atributo(e, Attributes.KNOCKBACK_RESISTANCE, "piel", piel != null ? piel.valor(2) : 0, Operation.ADD_VALUE);
        atributo(e, NeoForgeMod.SWIM_SPEED, "branquias", pulmones != null ? pulmones.valor(0) : 0, Operation.ADD_MULTIPLIED_BASE);
    }

    static void atributo(LivingEntity e, Holder<Attribute> cual, String nombre, double cuanto, Operation como) {
        AttributeInstance a = e.getAttribute(cual);
        if (a == null)
            return;
        ResourceLocation id = VoltajeCromo.rl(nombre);
        AttributeModifier ya = a.getModifier(id);
        if (cuanto == 0) {
            if (ya != null)
                a.removeModifier(id);
        } else if (ya == null || ya.amount() != cuanto)
            a.addOrUpdateTransientModifier(new AttributeModifier(id, cuanto, como));
    }

    /** Al quitar un implante o quedarse sin nada: que no le quede puesto lo que daba. */
    public static void repasar(LivingEntity e, Cuerpo c) {
        atributos(e, c);
        Armas.atributos(e, c);
        if (c.activo(Implante.OJO_NOCTURNO) == null)
            apagarVision(e);
        c.avisar();
    }

    // ------------------------------------------------------------------ comer, curar

    private static void comer(ServerLevel server, Player p, Cuerpo c) {
        Puesto digestor = c.activo(Implante.DIGESTOR);
        if (digestor == null || p.isCreative() || p.isSpectator())
            return;
        FoodData hambre = p.getFoodData();
        int falta = 20 - hambre.getFoodLevel();
        if (falta <= 0)
            return;
        float extra = digestor.valor(0);
        var inv = p.getInventory();
        int mejor = -1;
        float peor = Float.MAX_VALUE;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            FoodProperties f = s.isEmpty() ? null : s.getFoodProperties(p);
            // las que se comen sin hambre (manzanas doradas y así) se guardan para cuando las quiera el jugador
            if (f == null || f.canAlwaysEat() || f.nutrition() <= 0)
                continue;
            // sin tirar comida: solo si cabe entera, salvo que ya corra prisa
            if (f.nutrition() * extra > falta && hambre.getFoodLevel() > 12)
                continue;
            float valor = f.nutrition() + f.saturation();
            if (valor < peor) {
                peor = valor;
                mejor = i;
            }
        }
        if (mejor >= 0) {
            ItemStack s = inv.getItem(mejor);
            FoodProperties f = s.getFoodProperties(p);
            hambre.eat(new FoodProperties(Math.round(f.nutrition() * extra), f.saturation() * extra, false, 1.6f, Optional.empty(), List.of()));
            ItemStack plato = f.usingConvertsTo().map(ItemStack::copy).orElse(ItemStack.EMPTY);
            s.shrink(1);
            if (!plato.isEmpty() && !p.addItem(plato))
                p.drop(plato, false);
        } else if (digestor.calidad == Calidad.LEGENDARIO && c.energia() >= FE_COMIDA + 1000 && falta >= 2) {
            c.gastar(FE_COMIDA);
            hambre.eat(new FoodProperties(1, 0.6f, false, 1.6f, Optional.empty(), List.of()));
        } else
            return;
        server.playSound(null, p.blockPosition(), CromoRegistro.SON_DIGESTOR.get(), SoundSource.PLAYERS, 0.35f, 0.95f + p.getRandom().nextFloat() * 0.1f);
    }

    private static void curar(ServerLevel server, LivingEntity e, Cuerpo c) {
        Puesto nano = c.activo(Implante.NANOBOTS);
        if (nano == null || e.getHealth() >= e.getMaxHealth())
            return;
        int cada = Math.round(nano.valor(0));
        boolean combate = e.tickCount - e.getLastHurtByMobTimestamp() < 100 && e.getLastHurtByMob() != null;
        if (combate) {
            if (nano.calidad == Calidad.COMUN)
                return;
            if (nano.calidad == Calidad.RARO)
                cada *= 2;
        }
        if (e.tickCount % cada != 0 || !c.gastar(feNanobots(nano.calidad)))
            return;
        e.heal(1);
        server.sendParticles(ParticleTypes.GLOW, e.getX(), e.getY() + e.getBbHeight() * 0.55, e.getZ(), 4, 0.28, 0.4, 0.28, 0.02);
    }

    // ------------------------------------------------------------------ las piernas

    @SubscribeEvent
    public static void alSaltar(LivingEvent.LivingJumpEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel server))
            return;
        Cuerpo c = Cuerpo.si(e);
        if (c == null || c.activo(Implante.PIERNAS_RESORTE) == null || !c.gastar(FE_SALTO))
            return;
        server.sendParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + 0.05, e.getZ(), 4, 0.2, 0, 0.2, 0.02);
        server.playSound(null, e.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.18f, 1.9f);
    }

    /** El supersalto lo hace el juego de cada jugador; aquí se cobra y lo ven los demás. */
    public static void supersalto(ServerPlayer p) {
        Cuerpo c = Cuerpo.si(p);
        Puesto t = c == null ? null : c.activo(Implante.PIERNAS_TITANIO);
        if (t == null || !c.gastar(feSupersalto(t.calidad)))
            return;
        ServerLevel server = p.serverLevel();
        BlockState suelo = p.getBlockStateOn();
        if (!suelo.isAir())
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, suelo), p.getX(), p.getY() + 0.1, p.getZ(), 40, 0.5, 0.05, 0.5, 0.2);
        EfectoPayload.enviar(p, EfectoPayload.SUPERSALTO, 0);
        server.playSound(null, p.blockPosition(), CromoRegistro.SON_SUPERSALTO.get(), SoundSource.PLAYERS, 1, 1);
    }

    @SubscribeEvent
    public static void alCaer(LivingFallEvent event) {
        LivingEntity e = event.getEntity();
        Cuerpo c = Cuerpo.si(e);
        float d = event.getDistance();
        if (c == null || d < 3 || c.activo(Implante.PIERNAS_TITANIO) == null || !(e.level() instanceof ServerLevel server))
            return;
        if (!c.gastar(Math.round(FE_CAIDA * Math.min(d, 100))))
            return;
        event.setCanceled(true);
        if (d < 5)
            return;
        // cae como un héroe: grieta, polvo y un empujón a los monstruos de alrededor
        float fuerza = Math.min(1, d / 20);
        BlockState suelo = e.getBlockStateOn();
        if (!suelo.isAir())
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, suelo), e.getX(), e.getY() + 0.1, e.getZ(), 30 + Math.round(60 * fuerza), 0.9, 0.1, 0.9, 0.25);
        EfectoPayload.enviar(e, EfectoPayload.CAIDA, Math.round(d));
        server.playSound(null, e.blockPosition(), CromoRegistro.SON_CAIDA.get(), SoundSource.PLAYERS, 0.6f + 0.5f * fuerza, 1.15f - 0.3f * fuerza);
        double r = 2.5 + 2.5 * fuerza;
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(r, 1.5, r),
                x -> x != e && x.isAlive() && !(x instanceof Player) && !x.isAlliedTo(e))) {
            Vec3 v = x.position().subtract(e.position());
            if (!(x instanceof net.minecraft.world.entity.monster.Enemy))
                continue;
            x.hurt(server.damageSources().mobAttack(e), 2 + 6 * fuerza);
            x.knockback(0.6 + 0.8 * fuerza, -v.x, -v.z);
        }
    }

    // ------------------------------------------------------------------ los pulmones y los ojos

    /** Después de que cada mundo diga si hay aire o no. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alRespirar(LivingBreatheEvent event) {
        if (event.canBreathe())
            return;
        Cuerpo c = Cuerpo.si(event.getEntity());
        if (c == null || c.activo(Implante.BRANQUIAS) == null)
            return;
        c.sinAire = true;
        event.setCanBreathe(true);
    }

    @SubscribeEvent
    public static void alCegar(MobEffectEvent.Applicable event) {
        MobEffectInstance x = event.getEffectInstance();
        if (x == null || !x.is(MobEffects.BLINDNESS) && !x.is(MobEffects.DARKNESS))
            return;
        Puesto ojo = Cuerpo.activo(event.getEntity(), Implante.OJO_NOCTURNO);
        if (ojo != null && ojo.calidad.ordinal() >= (x.is(MobEffects.DARKNESS) ? 2 : 1))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    // ------------------------------------------------------------------ la piel

    @SubscribeEvent
    public static void alRecibir(LivingDamageEvent.Post event) {
        LivingEntity e = event.getEntity();
        // si el escondido pega, se le ve
        if (event.getSource().getEntity() instanceof LivingEntity quien && quien != e) {
            Cuerpo suyo = Cuerpo.si(quien);
            if (suyo != null && suyo.camuflaje > 0) {
                suyo.camuflaje = 0;
                destapar(quien, suyo);
            }
        }
        Cuerpo c = Cuerpo.si(e);
        if (c == null || event.getNewDamage() <= 0 || event.getSource().is(DamageTypeTags.BYPASSES_ARMOR) || c.activo(Implante.PIEL_BLINDADA) == null
                || !(e.level() instanceof ServerLevel server) || c.energia() < FE_GOLPE)
            return;
        c.consumir(Math.round(FE_GOLPE * event.getNewDamage()));
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 8, 0.3, 0.4, 0.3, 0.25);
        server.playSound(null, e.blockPosition(), CromoRegistro.SON_PLACA.get(), SoundSource.PLAYERS, 0.5f, 0.9f + e.getRandom().nextFloat() * 0.3f);
    }

    /** Enciende el camuflaje. Dice si ha podido. */
    public static boolean camuflar(LivingEntity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null ? null : c.puesto(Implante.CAMUFLAJE);
        if (p == null || p.recarga > 0 || !(e.level() instanceof ServerLevel server) || !c.gastar(feCamuflaje(p.calidad)))
            return false;
        c.camuflaje = Math.round(p.valor(0) * 20);
        p.recarga = c.camuflaje + Math.round(p.valor(1) * 20);
        c.avisar();
        perderDeVista(server, e);
        EfectoPayload.enviar(e, EfectoPayload.CAMUFLAJE, 1);
        server.playSound(null, e.blockPosition(), CromoRegistro.SON_CAMUFLAJE.get(), SoundSource.PLAYERS, 0.8f, 1);
        return true;
    }

    private static void destapar(LivingEntity e, Cuerpo c) {
        c.avisar();
        EfectoPayload.enviar(e, EfectoPayload.CAMUFLAJE, 0);
        e.level().playSound(null, e.blockPosition(), CromoRegistro.SON_CAMUFLAJE_FIN.get(), SoundSource.PLAYERS, 0.8f, 1);
    }

    private static boolean escondido(@Nullable Entity e) {
        Cuerpo c = Cuerpo.si(e);
        return c != null && c.camuflaje > 0;
    }

    /** Los que ya iban a por él lo pierden. */
    private static void perderDeVista(ServerLevel server, LivingEntity e) {
        for (Mob m : server.getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(48), m -> m.getTarget() == e)) {
            m.setTarget(null);
            m.setLastHurtByMob(null);
            m.getNavigation().stop();
            m.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            m.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
        }
    }

    @SubscribeEvent
    public static void alApuntar(LivingChangeTargetEvent event) {
        if (escondido(event.getNewAboutToBeSetTarget()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void alMirar(LivingEvent.LivingVisibilityEvent event) {
        if (escondido(event.getEntity()))
            event.modifyVisibility(0);
    }

    // ------------------------------------------------------------------ el segundo corazón

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void alMorir(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        Cuerpo c = Cuerpo.si(e);
        if (c == null || !(e.level() instanceof ServerLevel server) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        Puesto p = c.activo(Implante.SEGUNDO_CORAZON);
        if (p == null || p.recarga > 0 || !c.gastar(FE_CORAZON))
            return;
        event.setCanceled(true);
        p.recarga = Math.round(p.valor(1) * 20);
        c.avisar();
        e.setHealth(Math.max(1, e.getMaxHealth() * p.valor(0)));
        e.clearFire();
        e.resetFallDistance();
        e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 3, true, false, false));
        e.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false, false));
        // el arranque suelta una descarga que aparta a los que lo estaban matando
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(4), x -> x != e && x instanceof net.minecraft.world.entity.monster.Enemy)) {
            x.hurt(server.damageSources().mobAttack(e), 4);
            x.knockback(1.4, e.getX() - x.getX(), e.getZ() - x.getZ());
        }
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + 1.2, e.getZ(), 60, 0.4, 0.6, 0.4, 0.6);
        EfectoPayload.enviar(e, EfectoPayload.CORAZON, 0);
        server.playSound(null, e.blockPosition(), CromoRegistro.SON_CORAZON.get(), SoundSource.PLAYERS, 1, 1);
    }

    // ------------------------------------------------------------------ que todos lo sepan

    @SubscribeEvent
    public static void alVer(PlayerEvent.StartTracking event) {
        Cuerpo c = Cuerpo.si(event.getTarget());
        if (c != null && !c.vacio() && event.getEntity() instanceof ServerPlayer p)
            PacketDistributor.sendToPlayer(p, new CuerpoPayload(event.getTarget().getId(), c.guardar()));
    }

    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        avisar(event.getEntity());
    }

    @SubscribeEvent
    public static void alRenacer(PlayerEvent.PlayerRespawnEvent event) {
        Cuerpo c = Cuerpo.si(event.getEntity());
        if (c != null) {
            c.camuflaje = 0;
            c.pared = Cuerpo.PARED_NO;
            c.lento = c.furia = c.caza = c.salva = c.psicosis = c.frito = c.subidaTotal = 0;
            c.agarrado = -1;
        }
        avisar(event.getEntity());
    }

    @SubscribeEvent
    public static void alViajar(PlayerEvent.PlayerChangedDimensionEvent event) {
        avisar(event.getEntity());
    }

    private static void avisar(Player p) {
        Cuerpo c = Cuerpo.si(p);
        if (c != null)
            c.avisar();
    }
}
