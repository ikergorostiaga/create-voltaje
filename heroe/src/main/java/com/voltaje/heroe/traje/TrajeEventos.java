package com.voltaje.heroe.traje;

import java.util.Map;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.red.Red;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerFlyableFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que hace el traje solo: montarse, dar fuerza, gastar energía, aguantar los golpes y aterrizar a lo grande. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID)
public final class TrajeEventos {

    /** La marca que miran Espacio e Infección para saber que lleva el casco cerrado y con aire. */
    public static final String AIRE = "voltaje_aire_propio";
    public static final int FE_QUIETO = 1, FE_VUELO = 12, FE_RAPIDO = 45, FE_TURBO = 90;
    private static final ResourceLocation ID = VoltajeHeroe.rl("traje");

    /** El alien de Voltaje: Enjambre tampoco respira: si lo es, la marca se le deja. */
    private static void quitarAire(Player p) {
        if (!p.getTags().contains("voltaje_enjambre"))
            p.removeTag(AIRE);
    }

    private TrajeEventos() {
    }

    // ------------------------------------------------------------------ montarse y desmontarse

    static void empieza(ServerPlayer p, Puesto x) {
        if (x.como == Puesto.MALETA)
            Armas.sonar(p, HeroeRegistro.SON_MALETA.get(), 1, 1);
        else if (x.como == Puesto.PLATAFORMA)
            Armas.sonar(p, HeroeRegistro.SON_BRAZO.get(), 1, 1);
    }

    static void acaba(ServerPlayer p, Puesto x) {
        p.getAbilities().flying = false;
        p.onUpdateAbilities();
        Armas.sonar(p, HeroeRegistro.SON_QUITAR.get(), 1, 1);
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        Puesto x = Puesto.si(p);
        if (x == null)
            return;
        if (p.level().isClientSide) {
            enCliente(p, x);
            return;
        }
        if (p instanceof ServerPlayer sp)
            tick(sp, x);
        // FakePlayer también es ServerPlayer: las pruebas pasan por aquí llamando a tick
    }

    private static void enCliente(Player p, Puesto x) {
        if (x.lleva()) {
            if (x.quitando)
                x.fase = Math.max(0, x.fase - 3);
            else if (x.fase < x.total())
                x.fase++;
            if (x.unirrayo > 0 && x.unirrayo < Puesto.CARGA + Puesto.CHORRO)
                x.unirrayo++;
            if (x.aterriza > 0)
                x.aterriza--;
        }
        boolean listo = x.listo(), aire = listo && !x.abierto;
        if (aire != p.getTags().contains(AIRE))
            if (aire)
                p.addTag(AIRE);
            else
                quitarAire(p);
        com.voltaje.heroe.client.TrajeCliente.tick(p, x, listo);
    }

    public static void tick(ServerPlayer p, Puesto x) {
        if (!x.lleva()) {
            if (p.getTags().contains(AIRE) && (!p.getTags().contains("voltaje_enjambre") || p.tickCount % 20 == 0)) {
                quitarAire(p);
                fuerza(p, x);
            }
            if (x.cambiado)
                contarlo(p, x);
            return;
        }
        ServerLevel l = p.serverLevel();
        Modelo m = x.modelo();
        if (!p.isAlive())
            return;
        if (x.quitando) {
            x.fase -= 3;
            if (x.fase <= 0) {
                x.guardar(p);
                fuerza(p, x);
            } else if (x.fase % 9 < 3)
                Armas.sonar(p, HeroeRegistro.SON_PIEZA.get(), 0.5f, 0.6f + 0.6f * x.fase / x.total());
            talla(p, x, m);
        } else if (x.fase < x.total()) {
            montar(l, p, x);
            talla(p, x, m);
        } else
            puesto(l, p, x, m);
        if (x.cambiado)
            contarlo(p, x);
        else if (p.tickCount % 5 == 0 && (x.energia() != x.contada || x.chapa() != x.contado || x.calor > 0)) {
            x.contada = x.energia();
            x.contado = x.chapa();
            if (p.connection != null)
                PacketDistributor.sendToPlayer(p, new Red.Relojes(x.contada, x.contado, x.calor));
        }
    }

    private static void contarlo(ServerPlayer p, Puesto x) {
        x.cambiado = false;
        x.contada = x.energia();
        x.contado = x.chapa();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Red.Estado(p.getId(), x.guardar(p.registryAccess())));
    }

    private static void montar(ServerLevel l, ServerPlayer p, Puesto x) {
        float antes = (float) x.fase / x.total();
        x.fase++;
        float ahora = (float) x.fase / x.total();
        for (Pieza z : Pieza.TODAS)
            if (antes < z.encaja() && ahora >= z.encaja()) {
                Armas.sonar(p, HeroeRegistro.SON_PIEZA.get(), 0.9f, 0.75f + 0.5f * z.ordinal() / Pieza.TODAS.length + p.getRandom().nextFloat() * 0.08f);
                double y = p.getY() + switch (z.miembro) {
                    case CABEZA -> 1.6;
                    case CUERPO -> 1.1;
                    case BRAZO_D, BRAZO_I -> 1.0;
                    default -> 0.4;
                };
                l.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), y, p.getZ(), 5, 0.3, 0.15, 0.3, 0.1);
            }
        if (x.fase >= x.total()) {
            fuerza(p, x);
            Armas.sonar(p, HeroeRegistro.SON_LISTO.get(), 1, 1);
            Modelo m = x.modelo();
            int pc = (int) (100L * x.energia() / m.capacidad);
            Red.decir(p, x.energia() <= 0 ? "El traje no tiene energía. Cárgalo en la plataforma" : "Hola, soy VOLTIO. Sistemas en marcha, energía al " + pc + " por ciento", x.energia() <= 0 ? 0xFF6A4A : 0x8AE8FF);
            Logros.dar(p, "traje_" + m.id);
            Logros.dar(p, "heroe");
            x.cambiado = true;
        }
    }

    // ------------------------------------------------------------------ con él puesto

    private static void puesto(ServerLevel l, ServerPlayer p, Puesto x, Modelo m) {
        boolean creativo = p.isCreative(), hay = x.energia() > 0, aire = !x.abierto;
        if (aire != p.getTags().contains(AIRE))
            if (aire)
                p.addTag(AIRE);
            else
                quitarAire(p);
        if (p.tickCount % 10 == 0)
            fuerza(p, x);
        // lo que gasta
        boolean vuela = p.getAbilities().flying;
        if (!vuela && x.rapido || p.isPassenger() && x.rapido) {
            x.rapido = false;
            x.cambiado = true;
        }
        if (vuela != x.volando) {
            x.volando = vuela;
            x.cambiado = true;
        }
        int fe = x.rapido ? x.tiene(Modulo.TURBO) ? FE_TURBO : FE_RAPIDO : vuela ? FE_VUELO : FE_QUIETO;
        if (hay && !creativo) {
            int antes = x.energia();
            x.energia(antes - fe);
            avisos(p, x, m, antes);
        }
        if (x.energia() <= 0 && hay) {
            fuerza(p, x);
            x.rapido = x.escudo = false;
            x.unirrayo = 0;
            x.cambiado = true;
            Armas.sonar(p, HeroeRegistro.SON_AVISO.get(), 1, 0.6f);
        }
        if (x.energia() > 0) {
            if (x.rapido)
                embestir(l, p, x, m);
            else
                x.boom = false;
            if (x.tiene(Modulo.REPARACION) && p.tickCount % 20 == 0 && x.chapa() < m.chapa && x.gastar(600))
                TrajeItem.chapa(x.traje(), x.chapa() + Math.max(1, m.chapa / 150));
            if (m == Modelo.SOMBRA && p.tickCount % 20 == 0) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 420, 0, true, false, false));
                if (p.isShiftKeyDown())
                    escondido(l, p);
            }
        }
        boolean escudo = x.tiene(Modulo.ESCUDO) && p.isShiftKeyDown() && p.onGround() && !vuela && x.energia() > 200;
        if (escudo != x.escudo) {
            x.escudo = escudo;
            x.cambiado = true;
            Armas.sonar(p, HeroeRegistro.SON_ESCUDO.get(), 0.8f, escudo ? 1 : 0.7f);
        }
        if (escudo && !creativo)
            x.gastar(20);
        if (x.aterriza > 0)
            x.aterriza--;
        Armas.tick(l, p, x);
        golpeDeAterrizaje(l, p, x);
    }

    private static void avisos(ServerPlayer p, Puesto x, Modelo m, int antes) {
        for (int pc : new int[] { 25, 10, 3 }) {
            long marca = (long) m.capacidad * pc / 100;
            if (antes >= marca && x.energia() < marca) {
                Red.decir(p, pc == 3 ? "¡Energía al 3 por ciento! Aterriza ya" : "Energía al " + pc + " por ciento", pc == 25 ? 0xFFD24A : 0xFF6A4A);
                if (p.connection != null)
                    p.playNotifySound(HeroeRegistro.SON_AVISO.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 1);
            }
        }
    }

    /** Volando a tope, lo que pilla por delante sale despedido. */
    private static void embestir(ServerLevel l, ServerPlayer p, Puesto x, Modelo m) {
        Vec3 v = p.getKnownMovement();
        if (v.length() > 2.2 && !x.boom) {
            x.boom = true;
            Armas.sonar(p, HeroeRegistro.SON_BOOM.get(), 4, 1);
            Red.efecto(l, Red.BOOM, p, p.position().add(0, 1, 0), 5, 0xFFFFFF);
            Logros.dar(p, "sonido");
        }
        if (v.length() < 0.7)
            return;
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(0.6).expandTowards(v), e -> Armas.vale(p, e)))
            if (e.invulnerableTime <= 10 && e.hurt(p.damageSources().playerAttack(p), (float) (4 + m.golpe * 0.6 + v.length() * 4))) {
                Vec3 n = v.normalize();
                e.setDeltaMovement(e.getDeltaMovement().add(n.x * 1.3, 0.55, n.z * 1.3));
                e.hurtMarked = true;
                Armas.sonar(e, HeroeRegistro.SON_GOLPE.get(), 1, 0.9f);
            }
    }

    /** Agachado con el traje Sombra, los que le buscaban le pierden. */
    private static void escondido(ServerLevel l, ServerPlayer p) {
        for (Mob b : l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), b -> b.getTarget() == p)) {
            b.setTarget(null);
            if (b.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET))
                b.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET);
        }
    }

    @SubscribeEvent
    public static void alBuscar(LivingChangeTargetEvent event) {
        Puesto x = Puesto.listo(event.getNewAboutToBeSetTarget());
        if (x != null && x.modelo() == Modelo.SOMBRA && x.energia() > 0 && event.getNewAboutToBeSetTarget().isShiftKeyDown() && event.getEntity().distanceToSqr(event.getNewAboutToBeSetTarget()) > 9)
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ la fuerza

    private static void poner(Player p, Holder<Attribute> a, double v, Operation op) {
        AttributeInstance i = p.getAttribute(a);
        if (i == null)
            return;
        AttributeModifier ya = i.getModifier(ID);
        if (v == 0) {
            if (ya != null)
                i.removeModifier(ID);
        } else if (ya == null || ya.amount() != v)
            i.addOrUpdateTransientModifier(new AttributeModifier(ID, v, op));
    }

    /** Lo que da el traje: nada si no está entero o no le queda energía. */
    static void fuerza(ServerPlayer p, Puesto x) {
        Modelo m = x.listo() ? x.modelo() : null;
        boolean va = m != null && x.energia() > 0;
        boolean grande = m == Modelo.COLOSO;
        poner(p, Attributes.ARMOR, m == null ? 0 : grande ? 24 : 16, Operation.ADD_VALUE);
        poner(p, Attributes.ARMOR_TOUGHNESS, m == null ? 0 : grande ? 12 : 6, Operation.ADD_VALUE);
        poner(p, Attributes.KNOCKBACK_RESISTANCE, m == null ? 0 : grande ? 1 : 0.5, Operation.ADD_VALUE);
        poner(p, Attributes.ATTACK_DAMAGE, va ? m.golpe : 0, Operation.ADD_VALUE);
        poner(p, Attributes.ATTACK_KNOCKBACK, va ? grande ? 3 : 0.8 : 0, Operation.ADD_VALUE);
        poner(p, Attributes.MOVEMENT_SPEED, va ? grande ? 0.1 : 0.3 : 0, Operation.ADD_MULTIPLIED_BASE);
        poner(p, Attributes.STEP_HEIGHT, va ? 0.5 : 0, Operation.ADD_VALUE);
        poner(p, Attributes.JUMP_STRENGTH, va ? 0.12 : 0, Operation.ADD_VALUE);
        poner(p, Attributes.ENTITY_INTERACTION_RANGE, grande ? 2 : 0, Operation.ADD_VALUE);
        poner(p, Attributes.BLOCK_INTERACTION_RANGE, grande ? 2 : 0, Operation.ADD_VALUE);
        poner(p, NeoForgeMod.CREATIVE_FLIGHT, va ? 1 : 0, Operation.ADD_VALUE);
        if (!x.lleva())
            poner(p, Attributes.SCALE, 0, Operation.ADD_VALUE);
        if (!va && p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
    }

    /** El Coloso crece mientras se monta. */
    private static void talla(ServerPlayer p, Puesto x, Modelo m) {
        if (m != null && m.talla > 1) {
            float k = Math.clamp((x.montaje(0) - 0.1f) / 0.7f, 0, 1);
            poner(p, Attributes.SCALE, Math.round((m.talla - 1) * k * 50) / 50.0, Operation.ADD_VALUE);
        }
    }

    // ------------------------------------------------------------------ los golpes

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alRecibir(LivingIncomingDamageEvent event) {
        LivingEntity v = event.getEntity();
        // un puñetazo de Coloso
        if (event.getSource().getDirectEntity() instanceof ServerPlayer yo && event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            Puesto x = Puesto.listo(yo);
            if (x != null && x.energia() > 0 && yo.getMainHandItem().isEmpty())
                Armas.sonar(v, HeroeRegistro.SON_GOLPE.get(), 0.9f, x.modelo() == Modelo.COLOSO ? 0.7f : 1.1f);
        }
        Puesto x = Puesto.si(v);
        if (x == null || !x.lleva() || !(v instanceof ServerPlayer p))
            return;
        DamageSource s = event.getSource();
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || s.is(DamageTypes.STARVE))
            return;
        if (!x.listo()) {
            // a medio montar, las piezas que llegan le tapan un poco
            event.setAmount(event.getAmount() * 0.5f);
            return;
        }
        if (s.is(DamageTypeTags.IS_FALL) || s.is(DamageTypes.FLY_INTO_WALL) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FREEZE) || s.is(DamageTypes.HOT_FLOOR) || s.is(DamageTypeTags.IS_LIGHTNING)) {
            // los rayos, además, le cargan
            if (s.is(DamageTypeTags.IS_LIGHTNING)) {
                x.energia(x.energia() + x.modelo().capacidad / 4);
                Red.decir(p, "¡Gracias por el rayo! Un cuarto de batería", 0xFFE27A);
                Logros.dar(p, "rayo");
            }
            event.setCanceled(true);
            return;
        }
        if (x.escudo && delante(p, s) && x.gastar(Math.round(event.getAmount() * 150))) {
            Armas.sonar(p, HeroeRegistro.SON_ESCUDO.get(), 1, 1.5f);
            Red.efecto(p.serverLevel(), Red.ESCUDO, p, s.getSourcePosition(), 1, TrajeItem.color(x.traje(), 2));
            event.setCanceled(true);
            return;
        }
        // la chapa se lleva el golpe entero; lo que no pare, pasa
        float da = s.is(DamageTypeTags.BYPASSES_ARMOR) ? event.getAmount() * 0.5f : event.getAmount(), para = s.is(DamageTypeTags.IS_FIRE) ? da * 0.25f : da;
        if (p.invulnerableTime > 10 && !s.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            event.setCanceled(true);
            return;
        }
        int ch = x.chapa(), quita = Math.max(1, Math.round(para));
        TrajeItem.chapa(x.traje(), ch - quita);
        p.invulnerableTime = 20;
        p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + p.getBbHeight() * 0.6, p.getZ(), 8, 0.3, 0.4, 0.3, 0.25);
        Armas.sonar(p, HeroeRegistro.SON_GOLPE.get(), 0.7f, 1.3f + p.getRandom().nextFloat() * 0.3f);
        p.hurtDuration = p.hurtTime = 10;
        Modelo m = x.modelo();
        if (ch > m.chapa / 4 && x.chapa() <= m.chapa / 4)
            Red.decir(p, "¡La chapa no aguanta mucho más!", 0xFF6A4A);
        if (ch - quita <= 0)
            romper(p, x);
        if (da - para < 0.5f)
            event.setCanceled(true);
        else
            event.setAmount(da - para);
    }

    private static boolean delante(ServerPlayer p, DamageSource s) {
        Vec3 de = s.getSourcePosition();
        return de != null && de.subtract(p.position()).multiply(1, 0, 1).normalize().dot(p.getLookAngle().multiply(1, 0, 1).normalize()) > 0.1;
    }

    /** Se acabó la chapa: salta en pedazos y te deja en el suelo, pero entero. */
    private static void romper(ServerPlayer p, Puesto x) {
        ServerLevel l = p.serverLevel();
        ItemStack s = x.suelta();
        fuerza(p, x);
        Armas.sonar(p, HeroeRegistro.SON_ROTO.get(), 1.4f, 1);
        l.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, s.copy()), p.getX(), p.getY() + 1, p.getZ(), 40, 0.3, 0.6, 0.3, 0.3);
        l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 25, 0.4, 0.6, 0.4, 0.06);
        l.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1, p.getZ(), 2, 0.2, 0.3, 0.2, 0);
        if (!p.getInventory().add(s))
            p.drop(s, false);
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, true, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 2, true, false, true));
        Red.decir(p, "Traje destrozado. Necesita acero y una plataforma", 0xFF6A4A);
        Logros.dar(p, "roto");
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void alMorir(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p))
            return;
        Puesto x = Puesto.si(p);
        if (x == null || !x.lleva())
            return;
        ItemStack s = x.suelta();
        fuerza(p, x);
        // así cae con lo demás, o se queda si se guardan las cosas al morir
        if (!p.getInventory().add(s))
            if (p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))
                p.drop(s, false);
            else
                p.drop(s, true, false);
    }

    @SubscribeEvent
    public static void alRespirar(LivingBreatheEvent event) {
        if (event.getEntity() instanceof Player p && p.getTags().contains(AIRE))
            event.setCanBreathe(true);
    }

    // ------------------------------------------------------------------ el aterrizaje

    @SubscribeEvent
    public static void alCaer(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer p)
            caer(p, event.getDistance());
    }

    @SubscribeEvent
    public static void alCaerVolando(PlayerFlyableFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer p)
            caer(p, event.getDistance());
    }

    private static void caer(ServerPlayer p, float d) {
        Puesto x = Puesto.listo(p);
        if (x != null && d > 7)
            aterrizar(p, x, Math.min(1, d / 40));
    }

    /** Si venía volando hacia abajo a toda velocidad y toca el suelo, también. */
    private static void golpeDeAterrizaje(ServerLevel l, ServerPlayer p, Puesto x) {
        Vec3 v = p.getKnownMovement();
        double baja = -v.y;
        if (p.onGround() && x.caia > 0.75 && x.aterriza == 0)
            aterrizar(p, x, (float) Math.min(1, x.caia / 2));
        x.caia = p.onGround() ? 0 : x.rapido ? baja : 0;
    }

    public static void aterrizar(ServerPlayer p, Puesto x, float fuerza) {
        ServerLevel l = p.serverLevel();
        x.aterriza = 26;
        x.rapido = false;
        x.cambiado = true;
        double r = 2.5 + 3.5 * fuerza;
        if (x.modelo() == Modelo.COLOSO)
            r *= 1.5;
        Armas.sonar(p, HeroeRegistro.SON_ATERRIZAJE.get(), 1.6f, 1.1f - 0.3f * fuerza);
        Red.efecto(l, Red.ONDA, p, p.position(), (float) r, TrajeItem.color(x.traje(), 2));
        BlockState suelo = l.getBlockState(p.getOnPos());
        if (!suelo.isAir())
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, suelo), p.getX(), p.getY() + 0.1, p.getZ(), (int) (50 + 80 * fuerza), r * 0.35, 0.1, r * 0.35, 0.25);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r, 1.5, r), e -> Armas.vale(p, e))) {
            e.hurt(p.damageSources().playerAttack(p), 5 + 10 * fuerza);
            Vec3 d = e.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            e.setDeltaMovement(d.x * 0.8, 0.5, d.z * 0.8);
            e.hurtMarked = true;
        }
        Logros.dar(p, "aterrizaje");
    }

    // ------------------------------------------------------------------ contárselo a quien llega

    private static void contar(Player a, net.minecraft.world.entity.Entity de) {
        Puesto x = Puesto.si(de);
        if (x != null && x.lleva() && a instanceof ServerPlayer p)
            PacketDistributor.sendToPlayer(p, new Red.Estado(de.getId(), x.guardar(p.registryAccess())));
    }

    @SubscribeEvent
    public static void alVer(PlayerEvent.StartTracking event) {
        contar(event.getEntity(), event.getTarget());
    }

    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        volver(event.getEntity());
    }

    @SubscribeEvent
    public static void alCambiarDeMundo(PlayerEvent.PlayerChangedDimensionEvent event) {
        volver(event.getEntity());
    }

    @SubscribeEvent
    public static void alRenacer(PlayerEvent.PlayerRespawnEvent event) {
        volver(event.getEntity());
    }

    private static void volver(Player p) {
        Puesto x = Puesto.si(p);
        if (x != null && p instanceof ServerPlayer sp) {
            fuerza(sp, x);
            if (x.lleva() && x.modelo() != null)
                talla(sp, x, x.modelo());
            x.cambiado = true;
        }
    }

    /** Lo que gana en cada mundo de pruebas, sin jugador de verdad. */
    static Map<String, Double> resumen(Player p) {
        return Map.of("armadura", p.getAttributeValue(Attributes.ARMOR), "vuelo", p.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT), "talla", p.getAttributeValue(Attributes.SCALE), "golpe", p.getAttributeValue(Attributes.ATTACK_DAMAGE));
    }
}
