package com.voltaje.cocina.efecto;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.voltaje.cocina.CocinaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Lo que hacen los efectos de los platos: escupir fuego, congelar, trepar, los rayos y los gases. */
public final class ComidaLoca {

    private static final DustParticleOptions VERDE = new DustParticleOptions(new Vector3f(0.5f, 0.72f, 0.2f), 1.8f);
    /** Mientras un rayo salta de uno a otro, ese daño no lanza más rayos. */
    private static boolean saltando = false;

    private ComidaLoca() {
    }

    /** A quién se le puede hacer daño: ni a uno mismo, ni a sus mascotas, ni a quien no se puede pegar. */
    private static boolean vale(LivingEntity quien, Entity e) {
        return e != quien && e instanceof LivingEntity v && v.isAlive() && !v.isSpectator() && quien.canAttack(v) && !e.isAlliedTo(quien) && !quien.isPassengerOfSameVehicle(e)
                && !(e instanceof TamableAnimal t && t.isOwnedBy(quien)) && !(e instanceof com.voltaje.cocina.sala.ClienteEntity) && !(e instanceof com.voltaje.cocina.robot.CamareroEntity)
                && !(e instanceof Player p && quien instanceof Player q && !q.canHarmPlayer(p));
    }

    @SubscribeEvent
    public static void cadaTick(EntityTickEvent.Post ev) {
        if (!(ev.getEntity() instanceof LivingEntity e) || e.getActiveEffects().isEmpty())
            return;
        if (e.hasEffect(Efectos.TREPA))
            trepar(e);
        if (!(e.level() instanceof ServerLevel l))
            return;
        if (e.hasEffect(Efectos.ALIENTO) && (e.isShiftKeyDown() || !(e instanceof Player)))
            escupir(l, e);
        if (e.hasEffect(Efectos.HELADOR))
            helar(l, e);
        if (e.hasEffect(Efectos.ECO) && e.tickCount % 20 == 0)
            for (LivingEntity m : l.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(28), x -> x instanceof Enemy))
                m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
    }

    // ------------------------------------------------------------------ el curry

    private static void escupir(ServerLevel l, LivingEntity e) {
        Vec3 mira = e.getLookAngle(), boca = e.getEyePosition().add(mira.scale(0.5 * e.getScale())).add(0, -0.18 * e.getScale(), 0);
        for (int i = 0; i < 9; i++) {
            Vec3 v = mira.add(l.random.nextGaussian() * 0.09, l.random.nextGaussian() * 0.09, l.random.nextGaussian() * 0.09).scale(0.35 + l.random.nextFloat() * 0.35);
            l.sendParticles(i % 4 == 3 ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME, boca.x, boca.y, boca.z, 0, v.x, v.y, v.z, 1);
        }
        if (e.tickCount % 4 == 0)
            l.playSound(null, e, CocinaRegistro.SON_ALIENTO.get(), SoundSource.PLAYERS, 0.7f, 0.9f + l.random.nextFloat() * 0.2f);
        if (e.tickCount % 5 != 0)
            return;
        for (Entity o : l.getEntities(e, e.getBoundingBox().expandTowards(mira.scale(8)).inflate(2), x -> vale(e, x))) {
            Vec3 va = o.getBoundingBox().getCenter().subtract(boca);
            double lejos = va.length();
            if (lejos > 8 || va.normalize().dot(mira) < (lejos < 2 ? 0.5 : 0.86) || !e.hasLineOfSight(o))
                continue;
            o.setRemainingFireTicks(Math.max(o.getRemainingFireTicks(), 80));
            o.hurt(e instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().mobAttack(e), 4);
        }
    }

    // ------------------------------------------------------------------ el helado

    private static void helar(ServerLevel l, LivingEntity e) {
        // como las botas de paso helado: solo el agua quieta, y se derrite sola
        BlockState hielo = Blocks.FROSTED_ICE.defaultBlockState();
        BlockPos pies = e.blockPosition();
        if (e.onGround() || e.isInWater())
            for (BlockPos p : BlockPos.betweenClosed(pies.offset(-3, -1, -3), pies.offset(3, -1, 3))) {
                if (!p.closerToCenterThan(e.position(), 3.4) || !l.getBlockState(p).equals(FrostedIceBlock.meltsInto()) || !l.getBlockState(p.above()).isAir() || !l.isUnobstructed(hielo, p, CollisionContext.empty()))
                    continue;
                BlockPos q = p.immutable();
                if (l.getBlockState(q).getBlock() instanceof LiquidBlock) {
                    l.setBlockAndUpdate(q, hielo);
                    l.scheduleTick(q, Blocks.FROSTED_ICE, 60 + l.random.nextInt(60));
                }
            }
        if (e.tickCount % 3 == 0)
            l.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + 0.3, e.getZ(), 3, 1.4, 0.3, 1.4, 0.01);
        if (e.tickCount % 10 == 0)
            for (Entity o : l.getEntities(e, e.getBoundingBox().inflate(5), x -> x instanceof Enemy && vale(e, x))) {
                LivingEntity m = (LivingEntity) o;
                m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3, false, false));
                m.setTicksFrozen(Math.min(m.getTicksRequiredToFreeze() + 60, m.getTicksFrozen() + 60));
                l.sendParticles(ParticleTypes.SNOWFLAKE, m.getX(), m.getY(0.6), m.getZ(), 4, 0.3, 0.4, 0.3, 0.01);
            }
    }

    // ------------------------------------------------------------------ el pulpo

    private static void trepar(LivingEntity e) {
        if (!e.horizontalCollision || e.isSpectator() || e instanceof Player p && p.getAbilities().flying)
            return;
        Vec3 v = e.getDeltaMovement();
        // agachado se queda pegado; si no, sube
        e.setDeltaMovement(v.x, e.isShiftKeyDown() ? 0 : 0.22, v.z);
        e.resetFallDistance();
        if (e.level() instanceof ServerLevel l && e.tickCount % 8 == 0)
            l.playSound(null, e, SoundEvents.SLIME_BLOCK_STEP, SoundSource.PLAYERS, 0.4f, 1.4f);
    }

    // ------------------------------------------------------------------ la tarta

    @SubscribeEvent
    public static void alPegar(LivingDamageEvent.Post ev) {
        if (saltando || ev.getNewDamage() <= 0 || !(ev.getSource().getDirectEntity() instanceof LivingEntity e) || !e.hasEffect(Efectos.ELECTRICO) || !(e.level() instanceof ServerLevel l))
            return;
        saltando = true;
        try {
            List<LivingEntity> tocados = new ArrayList<>(List.of(ev.getEntity()));
            chispa(l, mano(e), centro(ev.getEntity()));
            LivingEntity de = ev.getEntity();
            for (int i = 0; i < 4; i++) {
                LivingEntity desde = de, a = l.getEntitiesOfClass(LivingEntity.class, de.getBoundingBox().inflate(6), x -> vale(e, x) && !tocados.contains(x)).stream()
                        .min((p, q) -> Double.compare(p.distanceToSqr(desde), q.distanceToSqr(desde))).orElse(null);
                if (a == null)
                    break;
                chispa(l, centro(de), centro(a));
                a.invulnerableTime = 0;
                a.hurt(l.damageSources().indirectMagic(e, e), 6);
                tocados.add(a);
                de = a;
            }
            l.playSound(null, ev.getEntity(), CocinaRegistro.SON_CHISPAZO.get(), SoundSource.PLAYERS, 0.9f, 0.9f + l.random.nextFloat() * 0.3f);
        } finally {
            saltando = false;
        }
    }

    /** Más o menos donde tiene la mano con la que pega. */
    private static Vec3 mano(LivingEntity e) {
        Vec3 mira = e.getLookAngle(), lado = Vec3.directionFromRotation(0, e.getYRot() + (e.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 90 : -90));
        return e.getEyePosition().add(mira.scale(0.7 * e.getScale())).add(lado.scale(0.4 * e.getScale())).add(0, -0.4 * e.getScale(), 0);
    }

    private static Vec3 centro(Entity e) {
        return e.getBoundingBox().getCenter();
    }

    /** Un rayo quebrado de un punto a otro: lo dibuja cada jugador que lo ve. */
    private static void chispa(ServerLevel l, Vec3 a, Vec3 b) {
        com.voltaje.cocina.red.Red.rayo(l, a, b);
        l.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.x, b.y, b.z, 10, 0.25, 0.4, 0.25, 0.15);
    }

    // ------------------------------------------------------------------ el cocido

    /** Lo pide el juego del jugador al volver a saltar en el aire. */
    public static void gas(ServerPlayer p) {
        if (!p.hasEffect(Efectos.GASES) || p.onGround() || p.isSpectator() || p.isPassenger() || p.getCooldowns().isOnCooldown(net.minecraft.world.item.Items.GUNPOWDER))
            return;
        p.getCooldowns().addCooldown(net.minecraft.world.item.Items.GUNPOWDER, 6);
        ServerLevel l = p.serverLevel();
        p.resetFallDistance();
        l.sendParticles(VERDE, p.getX(), p.getY() + 0.5, p.getZ(), 26, 0.35, 0.25, 0.35, 0.02);
        l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX(), p.getY() + 0.4, p.getZ(), 5, 0.25, 0.15, 0.25, 0.01);
        l.playSound(null, p, CocinaRegistro.SON_GAS.get(), SoundSource.PLAYERS, 1, 0.8f + l.random.nextFloat() * 0.5f);
        for (Entity o : l.getEntities(p, p.getBoundingBox().inflate(3.5), x -> vale(p, x))) {
            ((LivingEntity) o).addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160));
            ((LivingEntity) o).addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160));
            Vec3 f = o.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.7);
            o.push(f.x, 0.25, f.z);
        }
        com.voltaje.cocina.LogrosCocina.dar(p, "gases");
    }

    // ------------------------------------------------------------------ grande y pequeño

    /** Un gigante que cae de alto hace temblar el suelo. */
    @SubscribeEvent
    public static void alCaer(LivingFallEvent ev) {
        LivingEntity e = ev.getEntity();
        if (e.hasEffect(Efectos.GASES))
            ev.setDistance(ev.getDistance() * 0.4f);
        if (!e.hasEffect(Efectos.GIGANTE) || ev.getDistance() < 2.5f || !(e.level() instanceof ServerLevel l))
            return;
        BlockState suelo = l.getBlockState(e.getOnPos());
        for (int i = 0; i < 28; i++) {
            double g = i * Math.PI / 14;
            if (!suelo.isAir())
                l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, suelo), e.getX() + Math.cos(g) * 2.2, e.getY() + 0.15, e.getZ() + Math.sin(g) * 2.2, 3, 0.2, 0.05, 0.2, 0.1);
        }
        l.playSound(null, e, CocinaRegistro.SON_PISOTON.get(), SoundSource.PLAYERS, 1, 1);
        for (Entity o : l.getEntities(e, e.getBoundingBox().inflate(4, 1, 4), x -> vale(e, x) && x.onGround())) {
            o.hurt(e instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().mobAttack(e), 5);
            Vec3 f = o.position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(0.5);
            o.push(f.x, 0.5, f.z);
        }
    }

    /** A alguien del tamaño de una gallina cuesta verlo. */
    @SubscribeEvent
    public static void alMirar(LivingEvent.LivingVisibilityEvent ev) {
        if (ev.getEntity().hasEffect(Efectos.DIMINUTO))
            ev.modifyVisibility(0.35);
    }
}
