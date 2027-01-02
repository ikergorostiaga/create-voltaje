package com.voltaje.enjambre.ser;

import java.util.Iterator;
import java.util.List;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.caza.Caza;
import com.voltaje.enjambre.colmena.Colmena;
import com.voltaje.enjambre.llegada.Llegada;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;

/** Lo que le pasa al cuerpo del alien: la masa en vez del hambre y de la vida, las fuerzas que da, los golpes y picar con la mano. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID)
public final class CuerpoEventos {

    private static final ResourceLocation ID = VoltajeEnjambre.rl("cuerpo");
    /** La marca que miran Espacio e Infección para saber que no necesita respirar. */
    public static final String AIRE = "voltaje_aire_propio", ALIEN = "voltaje_enjambre";
    private static final float[] VELOCIDAD = { 2, 4, 6, 8, 10 };
    /** Ya está rompiendo lo de alrededor: que no se llame a sí mismo. */
    static boolean picando = false;

    private CuerpoEventos() {
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) {
            Cuerpo c = Cuerpo.si(p);
            if (c != null)
                com.voltaje.enjambre.client.EnjambreCliente.tick(p, c);
        } else if (p instanceof ServerPlayer sp)
            tick(sp, Cuerpo.de(sp));
    }

    public static void tick(ServerPlayer p, Cuerpo c) {
        elegir(p, c);
        Colmena.tick(p, c.ser == Cuerpo.ALIEN ? c : null);
        for (Iterator<Cuerpo.Frase> i = c.frases.iterator(); i.hasNext();) {
            Cuerpo.Frase f = i.next();
            if (f.cuando() <= 0) {
                i.remove();
                Cuerpo.decir(p, f.que());
            }
        }
        if (!c.frases.isEmpty())
            c.frases.replaceAll(f -> new Cuerpo.Frase(f.cuando() - 1, f.que()));
        if (c.ser != Cuerpo.ALIEN) {
            if (c.puesto)
                fuerza(p, c);
            c.medir(p);
            if (c.cambiado)
                c.contar(p);
            return;
        }
        if (!p.getTags().contains(ALIEN))
            p.addTag(ALIEN);
        if (!p.getTags().contains(AIRE))
            p.addTag(AIRE);
        if (!p.isAlive())
            return;
        if (c.forma < Cuerpo.FORMAR) {
            c.forma++;
            c.cambiado |= c.forma == Cuerpo.FORMAR;
        }
        c.muda = Math.min(999, c.muda + 1);
        Nucleo.tick(p, c);
        Liquido.tick(p, c);
        Formas.tick(p, c);
        Titan.tick(p, c);
        Crias.tick(p, c);
        Caza.tick(p, c);
        c.medir(p);
        comer(p, c);
        piel(p, c);
        if (p.tickCount % 3 == 0)
            fuerza(p, c);
        Absorber.tick(p, c);
        Ataques.tick(p, c);
        int r = c.nivel(Habilidad.REGENERA);
        if (r > 0 && p.tickCount % (r == 1 ? 100 : r == 2 ? 50 : 20) == 0 && c.masa < c.max() * 0.5f)
            c.ganar(1);
        if (c.vista && c.sabe(Habilidad.VISION) && p.tickCount % 20 == 0)
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 420, 0, true, false, false));
        if (c.cambiado)
            c.contar(p);
        else if (p.tickCount % 3 == 0 && Math.abs(c.masa - c.contada) > 0.04f) {
            c.contada = c.masa;
            Red.masa(p, c.masa);
        }
    }

    /** Al empezar una partida nueva se le pregunta qué quiere ser. Quien ya llevaba tiempo jugando sigue siendo humano. */
    private static void elegir(ServerPlayer p, Cuerpo c) {
        if (c.llega != null) {
            // la cápsula se ha perdido por el camino (ha salido del juego a mitad de caída): llega ya
            if (p.getVehicle() instanceof CapsulaEntity)
                c.perdido = 0;
            else if (++c.perdido > 40)
                Llegada.estrellar(p.serverLevel(), c.llega, p);
            return;
        }
        if (c.ser != Cuerpo.SIN_ELEGIR || c.preguntado || p.connection == null || p.tickCount < 30)
            return;
        if (p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) < 400 && p.serverLevel().getGameRules().getBoolean(EnjambreRegistro.ELEGIR)) {
            c.preguntado = true;
            Red.elegir(p);
        } else
            c.ser = Cuerpo.HUMANO;
    }

    /** El hambre no existe: lo que cansa gasta masa, y sin masa no se corre ni se cura. */
    private static void comer(ServerPlayer p, Cuerpo c) {
        FoodData f = p.getFoodData();
        float cansa = f.getExhaustionLevel();
        if (cansa > 0) {
            float gasta = cansa / 4 * (1 - 0.2f * c.nivel(Habilidad.METABOLISMO));
            c.masa = Math.max(0, c.masa - gasta);
            f.setExhaustion(0);
        }
        int come = c.masa >= 1 ? 20 : 6;
        if (f.getFoodLevel() != come)
            f.setFoodLevel(come);
        f.setSaturation(0);
        if (c.nucleo > 0)
            return;
        if (c.masa < 12 && p.tickCount % 400 == 0)
            Cuerpo.decir(p, "Nos deshacemos. Necesitamos materia");
        if (c.masa < 8)
            Logros.dar(p, "poca_cosa");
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

    static void fuerza(ServerPlayer p, Cuerpo c) {
        boolean si = c.ser == Cuerpo.ALIEN;
        c.puesto = si;
        boolean mano = si && p.getMainHandItem().isEmpty();
        int filo = c.nivel(Habilidad.FILO), agil = c.nivel(Habilidad.AGIL), salta = c.nivel(Habilidad.RESORTE), lejos = c.nivel(Habilidad.ALCANCE);
        // lo que cambia con la piel y con la forma que tenga
        Forma f = si ? c.forma(p.level()) : null;
        Materia m = si ? c.piel() : null;
        boolean charco = si && c.liquido, nucleo = si && c.nucleo > 0, titan = si && c.titan;
        double pesa = m == null ? 0 : m == Materia.OBSIDIANA ? -0.1 : m == Materia.ACERO || m == Materia.PIEDRA || m == Materia.NETHERITA ? -0.05 : m == Materia.REDSTONE ? 0.22 : 0;
        poner(p, Attributes.MAX_HEALTH, si ? -12 : 0, Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth())
            p.setHealth(p.getMaxHealth());
        poner(p, Attributes.ATTACK_DAMAGE, nucleo || charco ? -0.9 : mano ? 1 + (filo == 0 ? 0 : 1 + filo * 3) + (f == null ? 0 : f.pega * 0.7) + (titan ? 14 : 0) : 0, Operation.ADD_VALUE);
        poner(p, Attributes.MOVEMENT_SPEED, si ? nucleo ? -0.3 : 0.05 + agil * 0.12 + pesa + (f == null ? 0 : f.prisa) + (charco ? c.nivel(Habilidad.LIQUIDO) * 0.15 : 0) + (titan ? 0.5 : 0) : 0, Operation.ADD_MULTIPLIED_BASE);
        poner(p, Attributes.ATTACK_SPEED, si ? agil * 0.5 + (m == Materia.REDSTONE ? 1 : 0) : 0, Operation.ADD_VALUE);
        poner(p, Attributes.STEP_HEIGHT, titan ? 1.6 : charco ? 0.6 : si && (agil >= 2 || f != null && f.medida.width() > 1.1f) ? 0.5 : 0, Operation.ADD_VALUE);
        poner(p, Attributes.JUMP_STRENGTH, si ? nucleo ? -0.15 : salta * 0.1 + (f == null ? 0 : f.salto) + (titan ? 0.35 : 0) : 0, Operation.ADD_VALUE);
        poner(p, Attributes.SAFE_FALL_DISTANCE, si ? 2 + salta * 4 + (titan ? 20 : 0) : 0, Operation.ADD_VALUE);
        poner(p, Attributes.BLOCK_INTERACTION_RANGE, si ? lejos * 1.5 + (titan ? 4 : 0) : 0, Operation.ADD_VALUE);
        poner(p, Attributes.ENTITY_INTERACTION_RANGE, si ? lejos * 0.8 + (titan ? 4 : 0) : 0, Operation.ADD_VALUE);
        poner(p, Attributes.KNOCKBACK_RESISTANCE, si ? c.nivel(Habilidad.DENSIDAD) * 0.1 + (m == Materia.OBSIDIANA || m == Materia.NETHERITA ? 0.6 : m == Materia.PIEDRA || m == Materia.ACERO ? 0.25 : 0) + (f != null && f.medida.width() > 1.2f ? 0.5 : 0) + (titan ? 1 : 0) : 0, Operation.ADD_VALUE);
        poner(p, NeoForgeMod.CREATIVE_FLIGHT, f != null && f.sabe(Forma.VUELA) ? 1 : 0, Operation.ADD_VALUE);
        boolean nada = f != null && f.sabe(Forma.NADA);
        poner(p, NeoForgeMod.SWIM_SPEED, nada ? 1.3 : charco ? 0.5 : 0, Operation.ADD_VALUE);
        poner(p, Attributes.WATER_MOVEMENT_EFFICIENCY, nada || charco ? 1 : 0, Operation.ADD_VALUE);
        // crece y encoge poco a poco
        AttributeInstance t = p.getAttribute(Attributes.SCALE);
        AttributeModifier ya = t == null ? null : t.getModifier(ID);
        double hay = ya == null ? 0 : ya.amount(), quiere = si ? c.talla() - 1 : 0;
        double va = Math.abs(quiere - hay) < 0.012 ? hay : hay + Math.clamp(quiere - hay, hay > 0.15 ? -0.22 : -0.03, titan ? 0.16 : 0.02);
        poner(p, Attributes.SCALE, si ? Math.round(va * 1000) / 1000.0 : 0, Operation.ADD_VALUE);
        if (!si) {
            p.removeTag(ALIEN);
            p.removeTag(AIRE);
        }
    }

    // ------------------------------------------------------------------ los golpes

    @SubscribeEvent
    public static void alRecibir(LivingIncomingDamageEvent event) {
        Cuerpo c = Cuerpo.si(event.getEntity());
        if (c == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        if (c.llega != null) {
            event.setCanceled(true);
            return;
        }
        if (c.ser != Cuerpo.ALIEN || !(event.getEntity() instanceof ServerPlayer p))
            return;
        DamageSource s = event.getSource();
        if (p.getVehicle() instanceof com.voltaje.enjambre.nido.AndanteEntity && (s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.CRAMMING))) {
            event.setCanceled(true);
            return;
        }
        if (!c.formado() || c.nucleo > 0 || Formas.explota == p || s.is(DamageTypes.STARVE) || s.is(DamageTypes.DROWN)) {
            event.setCanceled(true);
            return;
        }
        Forma f = c.forma(p.level());
        if (f != null && f.sabe(Forma.IGNIFUGA) && s.is(DamageTypeTags.IS_FIRE) || c.lleva(Materia.COBRE) && s.is(DamageTypeTags.IS_LIGHTNING)) {
            event.setCanceled(true);
            return;
        }
        // lo que ya no le hace nada no le hace mudar de piel
        Piel.adaptar(p, c, s);
        // con la piel de ender, a veces ya no está donde iba el golpe
        if (c.lleva(Materia.ENDER) && s.getEntity() != null && s.getEntity() != p && p.getRandom().nextFloat() < 0.35f && esquivar(p)) {
            event.setCanceled(true);
            return;
        }
        float deja = Piel.deja(c, s) * (c.liquido && s.getDirectEntity() != null && !s.is(DamageTypeTags.IS_EXPLOSION) ? 0.5f : 1);
        if (deja <= 0) {
            event.setCanceled(true);
            return;
        }
        event.setAmount(event.getAmount() * deja * (c.titan ? 0.6f : 1));
        // las armas de los cazadores
        if (s.is(Caza.ELECTRICO)) {
            event.setAmount(event.getAmount() * Caza.deja(c));
            return;
        }
        if (s.is(DamageTypeTags.IS_LIGHTNING)) {
            // la electricidad le revuelve las piezas, hasta que aprende a bebérsela
            if (c.sabe(Habilidad.CONDUCTOR)) {
                c.ganar(event.getAmount() * 2);
                Logros.dar(p, "rayo");
                event.setCanceled(true);
            } else
                event.setAmount(event.getAmount() * 2);
        }
    }

    /** La masa se lleva el golpe; solo lo que no pueda parar llega al núcleo. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alDoler(LivingDamageEvent.Pre event) {
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c == null || !(event.getEntity() instanceof ServerPlayer p) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        float d = event.getNewDamage(), para = Math.min(d, c.masa / Cuerpo.POR_GOLPE);
        if (para <= 0)
            return;
        c.masa -= para * Cuerpo.POR_GOLPE;
        event.setNewDamage(d - para);
        p.serverLevel().sendParticles(EnjambreRegistro.CHISPA.get(), p.getX(), p.getY() + p.getBbHeight() * 0.55, p.getZ(), Math.min(40, 6 + Math.round(para * 2)), 0.25, 0.35, 0.25, 0.22);
        Ataques.sonar(p, EnjambreRegistro.SON_DOLOR.get(), 0.7f, 0.9f + p.getRandom().nextFloat() * 0.3f);
        c.avisar();
    }

    @SubscribeEvent
    public static void alCaer(LivingFallEvent event) {
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c == null)
            return;
        Forma f = c.forma(event.getEntity().level());
        event.setDamageMultiplier(c.nivel(Habilidad.RESORTE) >= 2 || c.liquido || c.nucleo > 0 || f != null && f.sabe(Forma.SIN_CAIDA | Forma.PLANEA | Forma.VUELA) ? 0 : event.getDamageMultiplier() * 0.5f);
        if (event.getDistance() > 5 && event.getEntity() instanceof ServerPlayer p)
            Red.efecto(p.serverLevel(), Red.SALPICA, p, p.position(), Math.min(1, event.getDistance() / 20), c.color);
    }

    @SubscribeEvent
    public static void alRespirar(LivingBreatheEvent event) {
        if (Cuerpo.alien(event.getEntity()) != null)
            event.setCanBreathe(true);
    }

    /** Ni hambre ni veneno: no hay estómago. */
    @SubscribeEvent
    public static void alEnfermar(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance() != null && Cuerpo.alien(event.getEntity()) != null && (event.getEffectInstance().is(MobEffects.HUNGER) || event.getEffectInstance().is(MobEffects.POISON)))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Lo que mata con el cuerpo, en parte se lo queda. */
    @SubscribeEvent
    public static void alMatar(LivingDeathEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer p) || event.getEntity() == p || !p.getMainHandItem().isEmpty())
            return;
        Cuerpo c = Cuerpo.alien(p);
        if (c == null)
            return;
        float v = event.getEntity().getMaxHealth();
        // comerse a un aldeano no pasa desapercibido
        if (event.getEntity() instanceof net.minecraft.world.entity.npc.AbstractVillager && !p.isCreative() && c.tregua <= 0)
            Caza.llamar(p, c, 8);
        Evolucion.recibir(p, c, new Alimento.Da(Math.min(30, v * 0.4f), Materia.ORGANICO, event.getEntity() instanceof Animal ? 3 : 2), 1);
        Red.efecto(p.serverLevel(), Red.TRAGA, p, event.getEntity().position().add(0, event.getEntity().getBbHeight() / 2, 0), event.getEntity().getBbWidth(), c.color);
    }

    // ------------------------------------------------------------------ lo que mide

    @SubscribeEvent
    public static void alMedir(EntityEvent.Size event) {
        Cuerpo c = event.getEntity() instanceof Player p ? Cuerpo.alien(p) : null;
        EntityDimensions d = c == null ? null : c.ocupa(event.getEntity());
        if (d != null)
            event.setNewSize(d);
    }

    // ------------------------------------------------------------------ la piel

    private static void piel(ServerPlayer p, Cuerpo c) {
        Materia m = c.piel();
        if (m == null)
            return;
        switch (m) {
            case ORGANICO -> {
                // hace la fotosíntesis
                if (p.tickCount % 30 == 0 && c.masa < c.max() * 0.8f && p.level().isDay() && !p.level().isRaining() && p.level().canSeeSky(BlockPos.containing(p.getEyePosition())))
                    c.ganar(1);
            }
            case FUEGO, NETHERITA -> {
                p.clearFire();
                if (m == Materia.FUEGO && p.isInWaterRainOrBubble() && p.tickCount % 20 == 0) {
                    c.masa = Math.max(0, c.masa - 1);
                    p.serverLevel().sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 1, p.getZ(), 6, 0.3, 0.5, 0.3, 0.02);
                }
            }
            case ENDER -> {
                if (p.isInWaterRainOrBubble() && p.tickCount % 20 == 0)
                    c.masa = Math.max(0, c.masa - 1);
            }
            default -> {
            }
        }
    }

    private static boolean esquivar(ServerPlayer p) {
        for (int i = 0; i < 12; i++) {
            double x = p.getX() + (p.getRandom().nextDouble() - 0.5) * 10, y = p.getY() + p.getRandom().nextInt(5) - 2, z = p.getZ() + (p.getRandom().nextDouble() - 0.5) * 10;
            if (p.randomTeleport(x, y, z, true)) {
                p.level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1.1f);
                return true;
            }
        }
        return false;
    }

    /** Lo que le pasa al que le pega, y al que pega él, según la piel que lleve. */
    @SubscribeEvent
    public static void alHerir(LivingDamageEvent.Post event) {
        if (saltando || event.getNewDamage() <= 0 && Cuerpo.alien(event.getEntity()) == null)
            return;
        Entity de = event.getSource().getDirectEntity();
        LivingEntity v = event.getEntity();
        Cuerpo c = Cuerpo.alien(v);
        saltando = true;
        try {
            if (c != null && v instanceof ServerPlayer p && de instanceof LivingEntity malo && malo != v)
                switch (c.piel() == null ? Materia.ALEACION : c.piel()) {
                    case FUEGO -> malo.igniteForSeconds(5);
                    case ACERO -> malo.hurt(p.damageSources().thorns(p), 3);
                    case SLIME -> malo.knockback(1.2, v.getX() - malo.getX(), v.getZ() - malo.getZ());
                    default -> {
                    }
                }
            if (de instanceof ServerPlayer p && v != p && (c = garra(p)) != null)
                switch (c.piel() == null ? Materia.ALEACION : c.piel()) {
                    case FUEGO -> v.igniteForSeconds(4);
                    case COBRE -> chispazo(p, v);
                    default -> {
                    }
                }
        } finally {
            saltando = false;
        }
    }

    private static boolean saltando = false;

    /** El golpe salta a otros dos que estén cerca. */
    private static void chispazo(ServerPlayer p, LivingEntity v) {
        ServerLevel l = p.serverLevel();
        int n = 0;
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, v.getBoundingBox().inflate(5), x -> x != v && Ataques.vale(p, x))) {
            Vec3 a = v.getBoundingBox().getCenter(), d = x.getBoundingBox().getCenter().subtract(a);
            for (int i = 0; i <= 12; i++)
                l.sendParticles(ParticleTypes.ELECTRIC_SPARK, a.x + d.x * i / 12, a.y + d.y * i / 12, a.z + d.z * i / 12, 2, 0.06, 0.06, 0.06, 0.02);
            x.hurt(p.damageSources().indirectMagic(p, p), 4);
            if (++n >= 2)
                break;
        }
    }

    /** Las flechas rebotan en el cristal. */
    @SubscribeEvent
    public static void alDarle(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult h) || !(h.getEntity() instanceof ServerPlayer p))
            return;
        Cuerpo c = Cuerpo.alien(p);
        if (c == null)
            return;
        if (c.nucleo > 0)
            event.setCanceled(true);
        else if (c.lleva(Materia.CRISTAL) && event.getProjectile().getOwner() != p && p.getRandom().nextFloat() < 0.6f) {
            event.setCanceled(true);
            event.getProjectile().deflect(ProjectileDeflection.REVERSE, p, p, true);
            p.level().playSound(null, p.getX(), p.getY() + 1, p.getZ(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_HIT, net.minecraft.sounds.SoundSource.PLAYERS, 1.2f, 1.3f);
        }
    }

    // ------------------------------------------------------------------ lo que ven los demás

    /** Un charco casi no se ve; el carbón, a oscuras, tampoco; y a un núcleo no le hacen caso. */
    @SubscribeEvent
    public static void alMirar(LivingEvent.LivingVisibilityEvent event) {
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c == null)
            return;
        if (c.nucleo > 0)
            event.modifyVisibility(0);
        else if (c.liquido)
            event.modifyVisibility(0.15);
        else if (c.lleva(Materia.CARBON) && event.getEntity().level().getMaxLocalRawBrightness(event.getEntity().blockPosition()) < 8)
            event.modifyVisibility(0.25);
    }

    /** Con la forma de un monstruo, los monstruos no le atacan si no empieza él. Y el oro, a los piglins, les basta. */
    @SubscribeEvent
    public static void alBuscar(LivingChangeTargetEvent event) {
        Cuerpo c = Cuerpo.alien(event.getNewAboutToBeSetTarget());
        if (c == null || !(event.getNewAboutToBeSetTarget() instanceof Player p))
            return;
        LivingEntity e = event.getEntity();
        boolean mosca = e.getLastHurtByMob() == p;
        Forma f = c.forma(p.level());
        if (c.nucleo > 0 || !mosca && (f != null && f.sabe(Forma.MONSTRUO) && e instanceof net.minecraft.world.entity.monster.Enemy && e.getMaxHealth() < 200 || c.lleva(Materia.ORO) && e instanceof net.minecraft.world.entity.monster.piglin.AbstractPiglin))
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ comer de verdad

    @SubscribeEvent
    public static void alUsar(PlayerInteractEvent.RightClickItem event) {
        Player p = event.getEntity();
        Cuerpo c = Cuerpo.alien(p);
        ItemStack s = event.getItemStack();
        if (c == null || !s.has(DataComponents.FOOD) || p.isUsingItem() || c.masa >= c.max() - 0.5f)
            return;
        p.startUsingItem(event.getHand());
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void alAcabar(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !event.getItem().has(DataComponents.FOOD))
            return;
        Cuerpo c = Cuerpo.alien(p);
        Alimento.Da d = c == null ? null : Alimento.de(event.getItem());
        if (d != null)
            Evolucion.recibir(p, c, d, 1);
    }

    // ------------------------------------------------------------------ picar con la mano

    private static Cuerpo garra(Player p) {
        return p.getMainHandItem().isEmpty() ? Cuerpo.alien(p) : null;
    }

    @SubscribeEvent
    public static void alPicar(PlayerEvent.BreakSpeed event) {
        Cuerpo c = garra(event.getEntity());
        if (c != null)
            event.setNewSpeed(event.getNewSpeed() * VELOCIDAD[c.nivel(Habilidad.GARRA)]);
    }

    @SubscribeEvent
    public static void alSacar(PlayerEvent.HarvestCheck event) {
        Cuerpo c = garra(event.getEntity());
        if (c != null && Absorber.puede(event.getTargetBlock(), c.nivel(Habilidad.GARRA)))
            event.setCanHarvest(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alRomper(BlockEvent.BreakEvent event) {
        if (picando || event.isCanceled() || !(event.getPlayer() instanceof ServerPlayer p) || p.isShiftKeyDown() || p.isCreative())
            return;
        Cuerpo c = garra(p);
        Devorar d = c == null ? Devorar.UNO : Devorar.de(c);
        if (d == Devorar.UNO || !Absorber.puede(event.getState(), c.nivel(Habilidad.GARRA)))
            return;
        ServerLevel l = p.serverLevel();
        BlockPos q = event.getPos();
        Direction cara = p.pick(p.blockInteractionRange() + 1, 1, false) instanceof BlockHitResult h ? h.getDirection() : Direction.UP;
        List<BlockPos> zona = d.zona(l, q, cara);
        picando = true;
        try {
            int n = 0;
            for (BlockPos x : zona) {
                BlockState st = l.getBlockState(x);
                if (x.equals(q) || !Devorar.comestible(l, x, st) || !Absorber.puede(st, c.nivel(Habilidad.GARRA)) || c.masa < 1)
                    continue;
                if (p.gameMode.destroyBlock(x)) {
                    c.masa -= 0.12f;
                    n++;
                }
            }
            if (d == Devorar.TUNEL && n >= 30)
                Logros.dar(p, "tunel");
            if (d == Devorar.ARBOL && n >= 4)
                Logros.dar(p, "arbol");
        } finally {
            picando = false;
        }
    }

    /** Lo que saca con la mano se le viene al cuerpo. */
    @SubscribeEvent
    public static void alSoltar(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || garra(p) == null)
            return;
        for (ItemEntity e : event.getDrops()) {
            e.setPos(p.getX(), p.getY() + 0.3, p.getZ());
            e.setDeltaMovement(0, 0, 0);
            e.setNoPickUpDelay();
        }
    }

    /** Lo que recoge no le ocupa la mano, que si no se queda sin atacar: va a otro hueco si lo hay. */
    @SubscribeEvent
    public static void alRecoger(ItemEntityPickupEvent.Pre event) {
        ItemEntity e = event.getItemEntity();
        if (!(event.getPlayer() instanceof ServerPlayer p) || garra(p) == null || e.hasPickUpDelay() || e.isRemoved() || event.canPickup().isFalse() || p.hasInfiniteMaterials())
            return;
        ItemStack s = e.getItem();
        int h = hueco(p.getInventory(), s);
        if (h < 0)
            return;
        p.getInventory().setItem(h, s.copy());
        p.take(e, s.getCount());
        p.awardStat(Stats.ITEM_PICKED_UP.get(s.getItem()), s.getCount());
        e.discard();
        event.setCanPickup(TriState.FALSE);
    }

    /** Un hueco libre que no sea el de la mano, o -1 si no lo hay o si cabe con lo que ya tiene. */
    private static int hueco(Inventory i, ItemStack s) {
        if (i.getSlotWithRemainingSpace(s) >= 0)
            return -1;
        for (int k = 0; k < 36; k++) {
            int h = (k + 9) % 36;
            if (h != i.selected && i.items.get(h).isEmpty())
                return h;
        }
        return -1;
    }

    /** Le guarda algo sin ocuparle la mano si la tiene libre. En la pila queda lo que no cabe. */
    public static void guardar(ServerPlayer p, ItemStack s) {
        int h = garra(p) == null ? -1 : hueco(p.getInventory(), s);
        if (h >= 0)
            p.getInventory().setItem(h, s.copyAndClear());
        else
            p.getInventory().add(s);
    }

    /** Se lo guarda, y lo que no cabe cae a sus pies. */
    public static void dar(ServerPlayer p, ItemStack s) {
        guardar(p, s);
        if (!s.isEmpty())
            p.drop(s, false);
    }

    // ------------------------------------------------------------------ ir y volver

    @SubscribeEvent
    public static void alVer(PlayerEvent.StartTracking event) {
        Cuerpo c = Cuerpo.si(event.getTarget());
        if (c != null && event.getTarget() instanceof ServerPlayer de && event.getEntity() instanceof ServerPlayer a)
            Red.contar(de, c, a);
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
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c != null && !event.isEndConquered()) {
            c.masa = Math.max(Cuerpo.AL_VOLVER, c.masa);
            c.forma = Cuerpo.FORMAR / 2;
            // en casa se vuelve con más cuerpo
            if (event.getEntity() instanceof ServerPlayer p) {
                NidoBlockEntity n = NidoBlockEntity.cerca(p.level(), p.blockPosition(), p, 9);
                if (n != null && n.nivel >= 2) {
                    float m = Math.min(n.masa, 80);
                    n.ganar(-m);
                    c.ganar(m);
                }
            }
        }
        volver(event.getEntity());
    }

    /** Con un nido de segundo nivel se vuelve a nacer allí. */
    @SubscribeEvent
    public static void alElegirSitio(PlayerRespawnPositionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p))
            return;
        Cuerpo c = Cuerpo.alien(p);
        if (c == null || c.hogar == null || c.nido < 2)
            return;
        ServerLevel l = p.server.getLevel(c.hogar.dimension());
        if (l == null || !(l.getBlockEntity(c.hogar.pos()) instanceof NidoBlockEntity n) || !n.es(p) || n.nivel < 2)
            return;
        Vec3 v = n.sitio(p);
        if (v != null)
            event.setDimensionTransition(new DimensionTransition(l, v, Vec3.ZERO, p.getYRot(), 0, false, DimensionTransition.DO_NOTHING));
    }

    private static void volver(Player p) {
        if (!(p instanceof ServerPlayer sp))
            return;
        Cuerpo c = Cuerpo.de(sp);
        c.absorbe = false;
        c.blanco = null;
        c.golpe = 0;
        c.presa = -1;
        c.agarre = null;
        c.copiado = -1;
        c.puesto = true;
        // si salió a medio rehacerse, acaba de hacerlo al volver
        if (c.nucleo > 1)
            c.nucleo = 1;
        c.medir(sp);
        fuerza(sp, c);
        if (c.ser == Cuerpo.ALIEN)
            sp.setHealth(Math.min(sp.getHealth(), sp.getMaxHealth()));
        c.avisar();
    }

    /** Antes de morir: con masa guardada en el segundo núcleo, se rehace allí mismo. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alCasiMorir(LivingDeathEvent event) {
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c != null && event.getEntity() instanceof ServerPlayer p && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && Nucleo.salvar(p, c))
            event.setCanceled(true);
    }

    /** Al morir se pierde la masa. */
    @SubscribeEvent
    public static void alMorir(LivingDeathEvent event) {
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c == null || !(event.getEntity() instanceof ServerPlayer p))
            return;
        c.liquido = c.titan = false;
        c.criatura = "";
        c.nucleo = c.calambre = 0;
        c.masa = 0;
        c.atencion = Math.min(c.atencion, 40);
        p.serverLevel().sendParticles(EnjambreRegistro.CHISPA.get(), p.getX(), p.getY() + 0.9, p.getZ(), 120, 0.3, 0.6, 0.3, 0.35);
        p.serverLevel().sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 0.9, p.getZ(), 12, 0.2, 0.4, 0.2, 0.02);
    }

}
