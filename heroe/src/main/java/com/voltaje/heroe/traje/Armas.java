package com.voltaje.heroe.traje;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Los rayos de las manos, el lanzallamas de chatarra, el unirrayo del pecho y los micromisiles. */
public final class Armas {

    /** Algo que no es un bicho pero se puede derribar a tiros, como un meteorito. */
    public interface Derribable {
        void dar(LivingEntity quien, float dano);
    }

    public static final double ALCANCE = 72;
    public static final int FE_RAYO = 400, FE_UNIRRAYO = 1_500, FE_MISILES = 6_000, FE_LLAMA = 60;

    private Armas() {
    }

    public static void sonar(Entity e, SoundEvent s, float volumen, float tono) {
        e.level().playSound(null, e.getX(), e.getY() + 1, e.getZ(), s, SoundSource.PLAYERS, volumen, tono);
    }

    /** A quién le puede hacer daño. */
    public static boolean vale(LivingEntity quien, Entity x) {
        if (x instanceof Derribable)
            return x.isAlive();
        if (!(x instanceof LivingEntity v) || x == quien || !v.isAlive() || x instanceof ArmorStand || x.isSpectator() || x.isInvulnerable() || quien.isAlliedTo(x) || x == quien.getVehicle() || quien.hasPassenger(x))
            return false;
        if (x instanceof OwnableEntity m && m.getOwnerUUID() != null && (quien.getUUID().equals(m.getOwnerUUID()) || quien instanceof OwnableEntity y && m.getOwnerUUID().equals(y.getOwnerUUID())))
            return false;
        if (quien instanceof OwnableEntity y && x.getUUID().equals(y.getOwnerUUID()))
            return false;
        return !(x instanceof Player otro) || !(quien instanceof Player yo) || yo.canHarmPlayer(otro) && !otro.isCreative();
    }

    static DamageSource fuente(LivingEntity e) {
        return e instanceof Player p ? e.damageSources().playerAttack(p) : e.damageSources().mobAttack(e);
    }

    public static void herir(LivingEntity quien, Entity x, float dano, Vec3 hacia, double empuja) {
        if (x instanceof Derribable d) {
            d.dar(quien, dano);
            return;
        }
        x.invulnerableTime = 0;
        if (x.hurt(fuente(quien), dano) && x instanceof LivingEntity v) {
            v.knockback(empuja, -hacia.x, -hacia.z);
            v.hurtMarked = true;
        }
    }

    /** El sitio del que sale el rayo de cada mano. */
    public static Vec3 mano(LivingEntity e, boolean izquierda) {
        Vec3 mira = e.getLookAngle(), lado = new Vec3(-mira.z, 0, mira.x);
        lado = lado.lengthSqr() < 1e-4 ? Vec3.ZERO : lado.normalize();
        float t = e.getScale();
        return e.getEyePosition().add(mira.scale(0.7 * t)).add(lado.scale(izquierda ? -0.34 * t : 0.34 * t)).add(0, -0.28 * t, 0);
    }

    /** Lo primero que toca una línea: un bicho o la pared. */
    public static HitResult primero(LivingEntity e, Vec3 de, Vec3 a, Predicate<Entity> vale) {
        BlockHitResult pared = e.level().clip(new ClipContext(de, a, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        Vec3 fin = pared.getType() == HitResult.Type.MISS ? a : pared.getLocation();
        var t = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(e.level(), e, de, fin, new AABB(de, fin).inflate(1), vale, 0.35f);
        return t != null ? t : pared;
    }

    // ------------------------------------------------------------------ los rayos de las manos

    /** Con la fuerza que lleve cargada, de 0 a 1. */
    public static void disparar(ServerPlayer p, Puesto x, float fuerza, boolean izquierda) {
        if (x.descansa > 0 || x.unirrayo > 0 || x.modelo() == Modelo.CHATARRA || !p.getMainHandItem().isEmpty())
            return;
        if (!x.gastar(FE_RAYO + Math.round(fuerza * 3_600)) && !p.isCreative()) {
            p.playNotifySound(HeroeRegistro.SON_AVISO.get(), SoundSource.PLAYERS, 0.5f, 0.7f);
            return;
        }
        x.descansa = 4;
        rayo(p, x.modelo().rayo * (0.6f + 1.6f * fuerza), fuerza, TrajeItem.color(x.traje(), 2), izquierda, p.getLookAngle());
        if (fuerza >= 0.99f)
            Logros.dar(p, "a_tope");
    }

    /** Un rayo de quien sea hacia donde sea. */
    public static void rayo(LivingEntity e, float dano, float fuerza, int color, boolean izquierda, Vec3 mira) {
        ServerLevel l = (ServerLevel) e.level();
        Vec3 ojo = e.getEyePosition();
        HitResult h = primero(e, ojo, ojo.add(mira.scale(ALCANCE)), x -> vale(e, x));
        Vec3 fin = h.getLocation();
        Red.efecto(l, izquierda ? Red.RAYO_I : Red.RAYO_D, e, fin, 0.35f + 0.65f * fuerza, color);
        sonar(e, (fuerza > 0.6f ? HeroeRegistro.SON_RAYO_FUERTE : HeroeRegistro.SON_RAYO).get(), 0.9f, 1.15f - 0.25f * fuerza + e.getRandom().nextFloat() * 0.1f);
        if (h.getType() == HitResult.Type.MISS)
            return;
        if (h instanceof net.minecraft.world.phys.EntityHitResult t)
            herir(e, t.getEntity(), dano, mira, 0.3 + fuerza);
        else if (h instanceof BlockHitResult b && puedeRomper(e)) {
            BlockState st = l.getBlockState(b.getBlockPos());
            if (fragil(st))
                l.destroyBlock(b.getBlockPos(), true, e);
        }
        l.sendParticles(ParticleTypes.ELECTRIC_SPARK, fin.x, fin.y, fin.z, 6 + (int) (14 * fuerza), 0.1, 0.1, 0.1, 0.3);
        // a tope de carga, además estalla
        if (fuerza > 0.6f) {
            double r = 2.4 * fuerza;
            Red.efecto(l, Red.ESTALLIDO, e, fin, (float) r, color);
            for (LivingEntity o : l.getEntitiesOfClass(LivingEntity.class, new AABB(fin, fin).inflate(r), o -> vale(e, o)))
                if (!(h instanceof net.minecraft.world.phys.EntityHitResult t) || t.getEntity() != o)
                    herir(e, o, dano * 0.5f, o.position().subtract(fin).normalize(), 0.8);
            l.playSound(null, fin.x, fin.y, fin.z, HeroeRegistro.SON_ESTALLA.get(), SoundSource.PLAYERS, 1, 1.2f);
        }
    }

    private static boolean puedeRomper(LivingEntity e) {
        return e instanceof Player p ? p.mayBuild() : false;
    }

    private static boolean fragil(BlockState st) {
        return st.is(BlockTags.LEAVES) || st.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS) || st.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES) || st.is(BlockTags.ICE);
    }

    // ------------------------------------------------------------------ el lanzallamas de chatarra

    /** Un tick de fuego. Lo pide el jugador mientras tiene el botón pulsado. */
    public static void llama(ServerPlayer p, Puesto x) {
        if (x.modelo() != Modelo.CHATARRA || x.frito || !p.getMainHandItem().isEmpty() || x.echado == p.tickCount)
            return;
        x.echado = p.tickCount;
        if (!x.gastar(FE_LLAMA) && !p.isCreative())
            return;
        x.calor += 0.014f;
        if (x.calor >= 1) {
            x.frito = true;
            x.cambiado = true;
            Red.decir(p, "¡El lanzallamas se ha recalentado! Espera a que se enfríe", 0xFF8A3A);
            sonar(p, HeroeRegistro.SON_AVISO.get(), 0.8f, 0.5f);
        }
        ServerLevel l = p.serverLevel();
        Vec3 ojo = p.getEyePosition(), mira = p.getLookAngle();
        if (p.tickCount % 2 == 0)
            Red.efecto(l, Red.LLAMA, p, ojo.add(mira.scale(8)), 1, 0xFF8A2A);
        if (p.tickCount % 6 == 0)
            sonar(p, HeroeRegistro.SON_LLAMA.get(), 0.8f, 0.9f + p.getRandom().nextFloat() * 0.2f);
        if (p.tickCount % 4 != 0)
            return;
        for (Entity e : l.getEntities(p, p.getBoundingBox().inflate(8.5), e -> vale(p, e))) {
            Vec3 d = e.getBoundingBox().getCenter().subtract(ojo);
            if (d.length() < 8.5 + e.getBbWidth() / 2 && d.normalize().dot(mira) > 0.86 && p.hasLineOfSight(e)) {
                herir(p, e, x.modelo().rayo * 0.6f, mira, 0.1);
                e.igniteForSeconds(5);
            }
        }
    }

    // ------------------------------------------------------------------ cada tick

    static void tick(ServerLevel l, ServerPlayer p, Puesto x) {
        if (x.descansa > 0)
            x.descansa--;
        if (x.misiles > 0)
            x.misiles--;
        if (x.chorro > 0)
            x.chorro--;
        if (x.calor > 0 && x.echado < p.tickCount - 2) {
            x.calor = Math.max(0, x.calor - 0.02f);
            if (x.frito && x.calor <= 0) {
                x.frito = false;
                x.cambiado = true;
            }
        }
        if (x.salva > 0 && p.tickCount % 2 == 0) {
            x.salva--;
            Entity t = x.blancos.length == 0 ? null : l.getEntity(x.blancos[x.salva % x.blancos.length]);
            MisilEntity.lanzar(l, p, t, 9, x.salva);
        }
        if (x.unirrayo > 0)
            unirrayo(l, p, x);
    }

    // ------------------------------------------------------------------ el unirrayo

    private static void unirrayo(ServerLevel l, ServerPlayer p, Puesto x) {
        x.unirrayo++;
        if (x.unirrayo < Puesto.CARGA)
            return;
        if (x.unirrayo == Puesto.CARGA) {
            sonar(p, HeroeRegistro.SON_UNIRRAYO.get(), 1.8f, 1);
            Logros.dar(p, "unirrayo");
        }
        if (x.unirrayo >= Puesto.CARGA + Puesto.CHORRO || !x.gastar(FE_UNIRRAYO) && !p.isCreative()) {
            x.unirrayo = 0;
            x.chorro = 100;
            x.cambiado = true;
            return;
        }
        chorro(l, p, x.modelo() == Modelo.COLOSO ? 9 : 6.5f, x.unirrayo, true);
    }

    /** Un tick del chorro de energía de quien sea: atraviesa a todos los que pilla y deshace lo blando. */
    public static void chorro(ServerLevel l, LivingEntity e, float dano, int tick, boolean rompe) {
        Vec3 de = pecho(e), mira = e.getLookAngle(), a = de.add(mira.scale(ALCANCE));
        BlockHitResult pared = l.clip(new ClipContext(de, a, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        Vec3 fin = pared.getType() == HitResult.Type.MISS ? a : pared.getLocation();
        if (tick % 4 == 0) {
            Vec3 d = fin.subtract(de);
            double largo = d.length();
            for (Entity o : l.getEntities(e, new AABB(de, fin).inflate(1.2), o -> vale(e, o))) {
                Vec3 c = o.getBoundingBox().getCenter().subtract(de);
                double va = Math.clamp(c.dot(mira), 0, largo);
                if (c.subtract(mira.scale(va)).length() < 1 + Math.max(o.getBbWidth(), o.getBbHeight()) / 2)
                    herir(e, o, dano, mira, 0.35);
            }
        }
        if (pared.getType() == HitResult.Type.MISS)
            return;
        l.sendParticles(ParticleTypes.LAVA, fin.x, fin.y, fin.z, 2, 0.3, 0.3, 0.3, 0);
        l.sendParticles(ParticleTypes.LARGE_SMOKE, fin.x, fin.y, fin.z, 2, 0.4, 0.4, 0.4, 0.03);
        if (rompe && tick % 2 == 0 && puedeRomper(e) && l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            BlockPos b = pared.getBlockPos();
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-1, -1, -1), b.offset(1, 1, 1))) {
                BlockState st = l.getBlockState(q);
                float dura = st.getDestroySpeed(l, q);
                if (!st.isAir() && dura >= 0 && dura < 2.1f && l.getBlockEntity(q) == null && q.distSqr(b) <= 2)
                    l.destroyBlock(q, l.random.nextInt(3) == 0, e);
            }
        }
    }

    public static Vec3 pecho(LivingEntity e) {
        float t = e.getScale();
        Vec3 f = Vec3.directionFromRotation(0, e.getYRot());
        return e.position().add(0, 1.2 * t, 0).add(f.scale(0.3 * t));
    }

    // ------------------------------------------------------------------ los micromisiles

    /** Los enemigos que tiene delante, los más centrados primero. */
    public static List<LivingEntity> blancos(LivingEntity e, int cuantos) {
        Vec3 ojo = e.getEyePosition(), mira = e.getLookAngle();
        List<LivingEntity> l = new ArrayList<>(e.level().getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(48), x -> x instanceof Enemy && vale(e, x)
                && x.getBoundingBox().getCenter().subtract(ojo).normalize().dot(mira) > 0.6 && e.hasLineOfSight(x)));
        l.sort(Comparator.comparingDouble(x -> -x.getBoundingBox().getCenter().subtract(ojo).normalize().dot(mira) + x.distanceTo(e) * 0.004));
        return l.size() > cuantos ? l.subList(0, cuantos) : l;
    }

    static void salva(ServerPlayer p, Puesto x) {
        if (!x.gastar(FE_MISILES) && !p.isCreative())
            return;
        x.blancos = blancos(p, 6).stream().mapToInt(Entity::getId).toArray();
        x.salva = 6;
        x.misiles = 120;
        x.cambiado = true;
        if (x.blancos.length >= 4)
            Logros.dar(p, "misiles");
    }
}
