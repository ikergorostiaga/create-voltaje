package com.voltaje.cromo.cuerpo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo.Puesto;

import com.voltaje.cromo.red.EfectoPayload;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Las armas de los brazos: cuchillas, puños y látigo, que funcionan con la mano vacía, y los misiles del antebrazo. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Armas {

    public static final int FE_CUCHILLAS = 100, FE_GORILA = 80, FE_LATIGO = 150, FE_MISIL = 800, FE_CAZA = 400, FE_SUELO = 600, FE_ENGANCHE = 300, FE_BLOQUE = 20;
    /** Los ticks que se quedan fuera las cuchillas después del último golpe. */
    public static final int FUERA = 100, SALTO = 18;

    /** Los que van por el aire porque los han lanzado. */
    private static final Map<LivingEntity, Lanzado> LANZADOS = new WeakHashMap<>();

    private static final class Lanzado {
        final LivingEntity quien;
        final float dano;
        int ticks = 0;

        Lanzado(LivingEntity quien, float dano) {
            this.quien = quien;
            this.dano = dano;
        }
    }

    private Armas() {
    }

    /** El arma de sus brazos, si la tiene encendida, con batería y con la mano vacía. */
    @Nullable
    public static Puesto arma(@Nullable Entity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null ? null : c.en(Hueco.BRAZOS);
        return p != null && p.encendido && c.frito <= 0 && c.energia() >= FE_LATIGO && e instanceof LivingEntity v && v.getMainHandItem().isEmpty() ? p : null;
    }

    public static boolean lleva(@Nullable Entity e, Implante i) {
        Puesto p = arma(e);
        return p != null && p.implante == i;
    }

    /** A quién se le puede pegar: ni a los suyos, ni a sus mascotas, ni a lo que lleva encima. */
    public static boolean vale(LivingEntity quien, Entity x) {
        if (!(x instanceof LivingEntity v) || x == quien || !v.isAlive() || x instanceof ArmorStand || x.isSpectator() || x.isInvulnerable() || quien.isAlliedTo(x)
                || x == quien.getVehicle() || quien.hasPassenger(x))
            return false;
        if (x instanceof OwnableEntity m && quien.getUUID().equals(m.getOwnerUUID()))
            return false;
        return !(x instanceof Player otro) || quien instanceof Player yo && yo.canHarmPlayer(otro) && !otro.isCreative();
    }

    static DamageSource golpe(LivingEntity e) {
        return e instanceof Player p ? e.damageSources().playerAttack(p) : e.damageSources().mobAttack(e);
    }

    static void sonar(LivingEntity e, SoundEvent s, float volumen, float tono) {
        e.level().playSound(null, e.getX(), e.getY() + 1, e.getZ(), s, SoundSource.PLAYERS, volumen, tono);
    }

    // ------------------------------------------------------------------ cada tick

    public static void atributos(LivingEntity e, Cuerpo c) {
        Puesto p = arma(e);
        double dano = 0, ritmo = 0, empuja = 0, llega = 0;
        if (p != null)
            switch (p.implante) {
                case CUCHILLAS_MANTIS -> {
                    dano = p.valor(0) - 1;
                    ritmo = -1.8;
                    llega = 0.5;
                }
                case BRAZOS_GORILA -> {
                    dano = p.valor(0) - 1;
                    ritmo = -2.7;
                    empuja = 1.4 + 0.6 * p.calidad.ordinal();
                }
                case LATIGO_ENERGIA -> {
                    dano = p.valor(0) - 1;
                    ritmo = -2.4;
                }
                default -> {
                }
            }
        CuerpoEventos.atributo(e, Attributes.ATTACK_DAMAGE, "arma", dano, Operation.ADD_VALUE);
        CuerpoEventos.atributo(e, Attributes.ATTACK_SPEED, "arma", ritmo, Operation.ADD_VALUE);
        CuerpoEventos.atributo(e, Attributes.ATTACK_KNOCKBACK, "arma", empuja, Operation.ADD_VALUE);
        CuerpoEventos.atributo(e, Attributes.ENTITY_INTERACTION_RANGE, "arma", llega, Operation.ADD_VALUE);
    }

    static void tick(ServerLevel server, LivingEntity e, Cuerpo c) {
        atributos(e, c);
        if (c.caza > 0)
            cazar(server, e, c);
        if (c.agarrado >= 0)
            sujetar(server, e, c);
        if (c.salva > 0 && e.tickCount % 3 == 0) {
            Entity blanco = c.blancos.length == 0 ? null : server.getEntity(c.blancos[c.salva % c.blancos.length]);
            c.salva--;
            Puesto m = c.puesto(Implante.LANZAMISILES);
            if (m != null)
                MicroMisilEntity.lanzar(server, e, blanco, m.valor(2), c.salva);
        }
        if (!LANZADOS.isEmpty() && server.getGameTime() % 20 == 0)
            LANZADOS.keySet().removeIf(x -> !x.isAlive());
    }

    /** Lo llama cada bicho en su tick: si va lanzado y se estampa, se hace daño él y se lo hace al que pille. */
    static void volar(ServerLevel server, LivingEntity x) {
        Lanzado l = LANZADOS.get(x);
        if (l == null)
            return;
        l.ticks++;
        LivingEntity otro = null;
        for (LivingEntity y : server.getEntitiesOfClass(LivingEntity.class, x.getBoundingBox().inflate(0.35), y -> y != x && y != l.quien && vale(l.quien, y)))
            otro = y;
        boolean para = l.ticks > 2 && (x.horizontalCollision || x.verticalCollision || x.onGround());
        if (otro == null && !para && l.ticks < 60)
            return;
        LANZADOS.remove(x);
        if (l.ticks >= 60)
            return;
        x.invulnerableTime = 0;
        x.hurt(golpe(l.quien), l.dano);
        if (otro != null) {
            otro.hurt(golpe(l.quien), l.dano);
            Vec3 v = x.getDeltaMovement();
            otro.knockback(1.2, -v.x, -v.z);
        }
        polvo(server, x, 30);
        sonar(x, CromoRegistro.SON_GORILA.get(), 1, 0.8f);
    }

    private static void polvo(ServerLevel server, LivingEntity x, int cuanto) {
        BlockState suelo = server.getBlockState(BlockPos.containing(x.getX(), x.getY() - 0.5, x.getZ()));
        if (!suelo.isAir())
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, suelo), x.getX(), x.getY() + 0.2, x.getZ(), cuanto, 0.5, 0.2, 0.5, 0.2);
        server.sendParticles(ParticleTypes.CRIT, x.getX(), x.getY() + x.getBbHeight() * 0.5, x.getZ(), 12, 0.3, 0.3, 0.3, 0.4);
    }

    // ------------------------------------------------------------------ los golpes

    /** Al pegar con la mano vacía. El látigo pega a su manera; los otros añaden lo suyo al golpe normal. */
    @SubscribeEvent
    public static void alPegar(AttackEntityEvent event) {
        Player p = event.getEntity();
        Puesto a = arma(p);
        Cuerpo c = Cuerpo.si(p);
        if (c == null)
            return;
        if (p.level() instanceof ServerLevel && c.lento > 0)
            event.getTarget().invulnerableTime = 0;
        if (a == null)
            return;
        if (a.implante == Implante.LATIGO_ENERGIA) {
            event.setCanceled(true);
            if (p.level() instanceof ServerLevel server)
                latigazo(server, p, c, a);
            return;
        }
        if (!(p.level() instanceof ServerLevel server))
            return;
        float fuerza = p.getAttackStrengthScale(0.5f);
        sacar(p, c);
        if (a.implante == Implante.CUCHILLAS_MANTIS) {
            c.consumir(FE_CUCHILLAS);
            cortar(server, p, event.getTarget(), a.valor(0) * 0.5f * fuerza);
            sonar(p, CromoRegistro.SON_CUCHILLAS.get(), 0.8f, 0.9f + p.getRandom().nextFloat() * 0.25f);
            EfectoPayload.enviar(p, EfectoPayload.CORTE, p.getRandom().nextInt(4));
        } else {
            c.consumir(FE_GORILA);
            Entity x = event.getTarget();
            if (fuerza > 0.8f && x instanceof LivingEntity v && vale(p, v)) {
                polvo(server, v, 12);
                v.push(0, 0.22 * (1 - Mth.clamp(v.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1)), 0);
            }
            sonar(p, CromoRegistro.SON_GORILA.get(), 0.5f + 0.5f * fuerza, 1 + p.getRandom().nextFloat() * 0.2f);
            EfectoPayload.enviar(p, EfectoPayload.PUNETAZO, x.getId());
        }
    }

    /** Lo que añade el arma de un monstruo a cada uno de sus golpes. */
    public static void golpeDeMonstruo(ServerLevel server, LivingEntity e, Entity x) {
        Puesto a = arma(e);
        Cuerpo c = Cuerpo.si(e);
        if (a == null || c == null)
            return;
        sacar(e, c);
        if (a.implante == Implante.CUCHILLAS_MANTIS) {
            cortar(server, e, x, a.valor(0) * 0.4f);
            sonar(e, CromoRegistro.SON_CUCHILLAS.get(), 0.8f, 0.8f + e.getRandom().nextFloat() * 0.2f);
            EfectoPayload.enviar(e, EfectoPayload.CORTE, e.getRandom().nextInt(4));
        } else if (a.implante == Implante.BRAZOS_GORILA) {
            if (x instanceof LivingEntity v) {
                polvo(server, v, 12);
                v.push(0, 0.25 * (1 - Mth.clamp(v.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1)), 0);
                v.hurtMarked = true;
            }
            sonar(e, CromoRegistro.SON_GORILA.get(), 0.9f, 0.9f);
            EfectoPayload.enviar(e, EfectoPayload.PUNETAZO, x.getId());
        }
    }

    private static void cortar(ServerLevel server, LivingEntity e, Entity centro, float dano) {
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, centro.getBoundingBox().inflate(1.5, 0.5, 1.5), x -> x != centro && vale(e, x)))
            x.hurt(golpe(e), dano);
    }

    /** Saca las armas de los brazos. */
    static void sacar(LivingEntity e, Cuerpo c) {
        boolean dentro = c.armas <= 0;
        c.armas = FUERA;
        if (dentro) {
            c.avisar();
            sonar(e, CromoRegistro.SON_CUCHILLAS_SALIR.get(), 0.6f, 1);
        } else if (e.tickCount % 5 == 0)
            c.avisar();
    }

    /** Un clic sin nadie delante. */
    public static void alAire(LivingEntity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto a = arma(e);
        if (a == null || c == null || !(e.level() instanceof ServerLevel server))
            return;
        if (a.implante == Implante.LATIGO_ENERGIA)
            latigazo(server, e, c, a);
        else {
            sacar(e, c);
            EfectoPayload.enviar(e, a.implante == Implante.CUCHILLAS_MANTIS ? EfectoPayload.CORTE : EfectoPayload.PUNETAZO, a.implante == Implante.CUCHILLAS_MANTIS ? e.getRandom().nextInt(4) : -1);
        }
    }

    /** De lado a lado: corta a todos los que haya delante. */
    public static void latigazo(ServerLevel server, LivingEntity e, Cuerpo c, Puesto a) {
        if (c.cansado > 0 || !c.gastar(FE_LATIGO))
            return;
        c.cansado = 10;
        sacar(e, c);
        double llega = a.valor(1);
        float dano = a.valor(0) * (c.furia > 0 && c.puesto(Implante.BERSERKER) != null ? 1 + c.puesto(Implante.BERSERKER).valor(2) : 1);
        Vec3 ojo = e.getEyePosition(), mira = e.getLookAngle();
        Vec3 plano = new Vec3(mira.x, 0, mira.z).normalize();
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(llega, 2.5, llega), x -> vale(e, x))) {
            Vec3 v = x.getBoundingBox().getCenter().subtract(ojo);
            double d = v.length() - x.getBbWidth() / 2;
            if (d > llega || new Vec3(v.x, 0, v.z).normalize().dot(plano) < 0.35 && d > 1 || !e.hasLineOfSight(x))
                continue;
            if (c.lento > 0)
                x.invulnerableTime = 0;
            if (x.hurt(golpe(e), dano)) {
                x.knockback(0.35, -v.x, -v.z);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, x.getX(), x.getY() + x.getBbHeight() * 0.55, x.getZ(), 10, 0.2, 0.2, 0.2, 0.3);
            }
        }
        sonar(e, CromoRegistro.SON_LATIGO.get(), 0.9f, 0.9f + e.getRandom().nextFloat() * 0.2f);
        EfectoPayload.enviar(e, EfectoPayload.LATIGO, e.getRandom().nextInt(2));
    }

    // ------------------------------------------------------------------ el clic derecho

    /** El golpe especial de cada arma. Cada jugador mueve su cuerpo: el salto de caza lo hace su propio juego. */
    public static void especial(LivingEntity e, int entidad) {
        Cuerpo c = Cuerpo.si(e);
        Puesto a = arma(e);
        if (a == null || c == null || !(e.level() instanceof ServerLevel server))
            return;
        if (c.agarrado >= 0) {
            lanzar(server, e, c, a);
            return;
        }
        if (c.cansado > 0)
            return;
        switch (a.implante) {
            case CUCHILLAS_MANTIS -> {
                if (!c.gastar(FE_CAZA))
                    return;
                c.caza = SALTO;
                c.cansado = 32;
                sacar(e, c);
                c.avisar();
                sonar(e, CromoRegistro.SON_SUPERSALTO.get(), 0.6f, 1.5f);
            }
            case BRAZOS_GORILA -> {
                Entity x = server.getEntity(entidad);
                if (x instanceof LivingEntity v && vale(e, v) && !(v instanceof Player) && e.distanceTo(v) < 6) {
                    if (v.getBbWidth() > 2.2f || v.getBbHeight() > 3.2f || v.getMaxHealth() > 120) {
                        if (e instanceof Player p)
                            p.displayClientMessage(net.minecraft.network.chat.Component.literal("Pesa demasiado para levantarlo").withStyle(net.minecraft.ChatFormatting.AQUA), true);
                        return;
                    }
                    sacar(e, c);
                    v.stopRiding();
                    c.agarrado = v.getId();
                    c.cansado = 6;
                    c.avisar();
                    sonar(e, CromoRegistro.SON_PLACA.get(), 0.8f, 0.7f);
                } else if (e.isShiftKeyDown() && c.gastar(FE_SUELO))
                    suelo(server, e, c, a);
            }
            case LATIGO_ENERGIA -> enganchar(server, e, c, a);
            default -> {
            }
        }
    }

    /** El salto de caza: el primero que pille se lleva el tajo de las dos cuchillas. */
    private static void cazar(ServerLevel server, LivingEntity e, Cuerpo c) {
        e.resetFallDistance();
        Puesto a = arma(e);
        if (a == null) {
            c.caza = 0;
            return;
        }
        List<LivingEntity> l = server.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(1.1, 0.7, 1.1), x -> vale(e, x));
        if (l.isEmpty())
            return;
        LivingEntity x = l.stream().min(Comparator.comparingDouble(e::distanceToSqr)).get();
        x.invulnerableTime = 0;
        x.hurt(golpe(e), a.valor(0) * 1.6f);
        cortar(server, e, x, a.valor(0) * 0.7f);
        server.sendParticles(ParticleTypes.CRIT, x.getX(), x.getY() + x.getBbHeight() * 0.6, x.getZ(), 24, 0.3, 0.4, 0.3, 0.5);
        c.caza = 0;
        c.avisar();
        sonar(e, CromoRegistro.SON_CUCHILLAS.get(), 1, 0.8f);
        EfectoPayload.enviar(e, EfectoPayload.CORTE, 4);
    }

    @SubscribeEvent
    public static void alCaer(LivingFallEvent event) {
        Cuerpo c = Cuerpo.si(event.getEntity());
        if (c != null && lleva(event.getEntity(), Implante.CUCHILLAS_MANTIS) && (c.caza > 0 || c.cansado > 0)) {
            event.setDistance(Math.max(0, event.getDistance() - 8));
            c.caza = 0;
        }
    }

    /** Lo lleva delante, en vilo. */
    private static void sujetar(ServerLevel server, LivingEntity e, Cuerpo c) {
        Entity x = server.getEntity(c.agarrado);
        if (!(x instanceof LivingEntity v) || !v.isAlive() || !lleva(e, Implante.BRAZOS_GORILA) || v.distanceTo(e) > 8) {
            c.agarrado = -1;
            c.avisar();
            return;
        }
        Vec3 ojo = e.getEyePosition(), fin = ojo.add(e.getLookAngle().scale(1.7 + v.getBbWidth() * 0.5));
        HitResult r = server.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        Vec3 sitio = r.getLocation().subtract(0, v.getBbHeight() * 0.55, 0), falta = sitio.subtract(v.position());
        v.setDeltaMovement(falta.scale(0.45));
        v.move(net.minecraft.world.entity.MoverType.SELF, falta.scale(0.55));
        v.resetFallDistance();
        v.hurtMarked = true;
        c.armas = FUERA;
        if (e.tickCount % 10 == 0 && !c.gastar(20))
            c.agarrado = -1;
    }

    private static void lanzar(ServerLevel server, LivingEntity e, Cuerpo c, Puesto a) {
        Entity x = server.getEntity(c.agarrado);
        e.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        c.agarrado = -1;
        c.cansado = 14;
        c.avisar();
        if (!(x instanceof LivingEntity v) || a.implante != Implante.BRAZOS_GORILA)
            return;
        c.consumir(FE_GORILA * 2);
        v.setDeltaMovement(e.getLookAngle().scale(1.7).add(0, 0.22, 0));
        v.hurtMarked = true;
        v.hasImpulse = true;
        LANZADOS.put(v, new Lanzado(e, a.valor(0)));
        sonar(e, CromoRegistro.SON_GORILA.get(), 1, 0.9f);
        EfectoPayload.enviar(e, EfectoPayload.PUNETAZO, v.getId());
    }

    /** Los dos puños contra el suelo: una onda que levanta a los de alrededor. */
    static void suelo(ServerLevel server, LivingEntity e, Cuerpo c, Puesto a) {
        c.cansado = 40;
        e.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        sacar(e, c);
        float r = a.valor(2);
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(r, 1.5, r), x -> vale(e, x) && (x instanceof Enemy || x instanceof Player))) {
            double d = x.distanceTo(e), k = 1 - Math.min(1, d / r) * 0.5;
            if (d > r + 0.5)
                continue;
            x.hurt(golpe(e), (float) (a.valor(0) * 0.8 * k));
            Vec3 v = x.position().subtract(e.position()).multiply(1, 0, 1).normalize();
            double cede = 1 - Mth.clamp(x.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1);
            x.setDeltaMovement(v.x * 0.6 * cede, 0.75 * k * cede, v.z * 0.6 * cede);
            x.hurtMarked = true;
        }
        BlockState s = e.getBlockStateOn();
        for (int i = 0; i < 26 && !s.isAir(); i++) {
            double g = i * Mth.TWO_PI / 26, q = r * 0.55;
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), e.getX() + Math.cos(g) * q, e.getY() + 0.15, e.getZ() + Math.sin(g) * q, 5, 0.35, 0.05, 0.35, 0.2);
        }
        sonar(e, CromoRegistro.SON_GORILA_SUELO.get(), 1, 1);
        EfectoPayload.enviar(e, EfectoPayload.SUELO, Math.round(r * 10));
    }

    /** El látigo se le enrolla y se lo trae. */
    private static void enganchar(ServerLevel server, LivingEntity e, Cuerpo c, Puesto a) {
        LivingEntity x = mirado(e, a.valor(2), 0.4);
        if (x == null || !vale(e, x) || !c.gastar(FE_ENGANCHE))
            return;
        c.cansado = 24;
        sacar(e, c);
        Vec3 v = e.position().subtract(x.position());
        double d = v.length(), cede = 1 - 0.8 * Mth.clamp(x.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1);
        x.hurt(golpe(e), a.valor(0) * 0.4f);
        x.setDeltaMovement(v.normalize().scale(Math.min(2.2, 0.35 + d * 0.13) * cede).add(0, 0.28 + d * 0.012, 0));
        x.hurtMarked = true;
        sonar(e, CromoRegistro.SON_LATIGO.get(), 0.9f, 1.3f);
        EfectoPayload.enviar(e, EfectoPayload.ENGANCHE, x.getId());
    }

    /** El ser vivo al que mira, sin paredes de por medio. Vale en los dos lados. */
    @Nullable
    public static LivingEntity mirado(LivingEntity e, double alcance, double margen) {
        Vec3 ojo = e.getEyePosition(), mira = e.getLookAngle();
        HitResult pared = e.level().clip(new ClipContext(ojo, ojo.add(mira.scale(alcance)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        double d = pared.getLocation().distanceTo(ojo);
        AABB caja = e.getBoundingBox().expandTowards(mira.scale(d)).inflate(1);
        LivingEntity mejor = null;
        double cerca = d;
        for (Entity x : e.level().getEntities(e, caja, x -> x instanceof LivingEntity v && v.isAlive() && !x.isSpectator() && x.isPickable() && x != e.getVehicle())) {
            var toca = x.getBoundingBox().inflate(margen).clip(ojo, ojo.add(mira.scale(d)));
            double q = x.getBoundingBox().inflate(margen).contains(ojo) ? 0 : toca.map(ojo::distanceTo).orElse(1e9);
            if (q < cerca) {
                cerca = q;
                mejor = (LivingEntity) x;
            }
        }
        return mejor;
    }

    // ------------------------------------------------------------------ romper bloques a puñetazos

    private static boolean rompe(Puesto a, BlockState s) {
        return !s.is(switch (a.calidad) {
            case COMUN -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case RARO -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case LEGENDARIO -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
        });
    }

    @SubscribeEvent
    public static void alPicar(PlayerEvent.BreakSpeed event) {
        Puesto a = arma(event.getEntity());
        if (a != null && a.implante == Implante.BRAZOS_GORILA)
            event.setNewSpeed(event.getNewSpeed() * a.valor(1));
    }

    @SubscribeEvent
    public static void alSacar(PlayerEvent.HarvestCheck event) {
        Puesto a = arma(event.getEntity());
        if (a != null && a.implante == Implante.BRAZOS_GORILA && rompe(a, event.getTargetBlock()))
            event.setCanHarvest(true);
    }

    @SubscribeEvent
    public static void alRomper(BlockEvent.BreakEvent event) {
        Player p = event.getPlayer();
        Cuerpo c = Cuerpo.si(p);
        if (c == null || p.isCreative() || !lleva(p, Implante.BRAZOS_GORILA) || !(p.level() instanceof ServerLevel server))
            return;
        c.consumir(FE_BLOQUE);
        sacar(p, c);
        Vec3 v = Vec3.atCenterOf(event.getPos());
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, event.getState()), v.x, v.y, v.z, 14, 0.3, 0.3, 0.3, 0.25);
    }

    // ------------------------------------------------------------------ los misiles

    /** Los que tiene delante, del más centrado al menos. Vale en los dos lados. */
    public static List<LivingEntity> blancos(LivingEntity e, int cuantos) {
        // los de las bandas solo tienen uno: al que persiguen
        if (e instanceof com.voltaje.cromo.gente.Cromado m)
            return m.getTarget() == null ? List.of() : List.of(m.getTarget());
        Vec3 ojo = e.getEyePosition(), mira = e.getLookAngle();
        List<LivingEntity> l = new ArrayList<>(e.level().getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(48), x -> {
            if (!(x instanceof Enemy) && !(x instanceof net.minecraft.world.entity.Mob m && m.getTarget() == e) && !(x instanceof Player) || !vale(e, x) || Cerebro.hackeado(x))
                return false;
            Vec3 v = x.getBoundingBox().getCenter().subtract(ojo);
            return v.lengthSqr() < 48 * 48 && v.normalize().dot(mira) > 0.86 && e.hasLineOfSight(x);
        }));
        l.sort(Comparator.comparingDouble(x -> -x.getBoundingBox().getCenter().subtract(ojo).normalize().dot(mira)));
        return l.size() > cuantos ? l.subList(0, cuantos) : l;
    }

    public static boolean misiles(LivingEntity e) {
        Cuerpo c = Cuerpo.si(e);
        Puesto p = c == null || c.frito > 0 ? null : c.puesto(Implante.LANZAMISILES);
        if (p == null || p.recarga > 0 || c.salva > 0 || !(e.level() instanceof ServerLevel))
            return false;
        int n = Math.min(Math.round(p.valor(0)), c.energia() / FE_MISIL);
        if (n <= 0 || !c.gastar(n * FE_MISIL))
            return false;
        c.salva = n;
        c.blancos = blancos(e, n).stream().mapToInt(Entity::getId).toArray();
        p.recarga = Math.round(p.valor(1) * 20);
        c.avisar();
        EfectoPayload.enviar(e, EfectoPayload.SALVA, n);
        return true;
    }
}
