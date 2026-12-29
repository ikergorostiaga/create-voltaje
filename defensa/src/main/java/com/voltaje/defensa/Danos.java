package com.voltaje.defensa;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.guerra.Guerras;
import com.voltaje.defensa.guerra.NucleoGuerraBlockEntity;
import com.voltaje.defensa.mar.BarcoPirataEntity;
import com.voltaje.defensa.basenemiga.TorretaEnemigaBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/** El daño que hacen las defensas: respeta la armadura, no empuja y apunta la muerte al dueño (para que dé experiencia). */
public final class Danos {

    /** Está en data/voltaje_defensa/damage_type/torreta.json */
    public static final ResourceKey<DamageType> TORRETA = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "torreta"));

    /** El de la francotiradora: atraviesa la armadura y el escudo de los Escuderos. */
    public static final ResourceKey<DamageType> PERFORANTE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "perforante"));

    /** El de las armas de mano: lleva el nombre del que dispara. */
    public static final ResourceKey<DamageType> DISPARO = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "disparo"));

    private Danos() {
    }

    public static DamageSource torreta(Level level) {
        return level.damageSources().source(TORRETA);
    }

    /** Hace daño a un enemigo sin que los golpes seguidos se pierdan por el tiempo de invulnerabilidad. */
    public static void golpear(ServerLevel level, LivingEntity e, float dano, @Nullable UUID dueno) {
        golpear(level, e, dano, dueno, torreta(level));
    }

    /** Como {@link #golpear}, pero sin que la armadura quite nada. */
    public static void perforar(ServerLevel level, LivingEntity e, float dano, @Nullable UUID dueno) {
        golpear(level, e, dano, dueno, level.damageSources().source(PERFORANTE));
    }

    /** Un disparo de alguien (con su nombre, para que los enemigos vayan a por él). */
    public static void disparo(ServerLevel level, LivingEntity e, float dano, LivingEntity quien) {
        e.invulnerableTime = 0;
        e.hurt(level.damageSources().source(DISPARO, quien), dano);
        e.invulnerableTime = 0;
    }

    private static void golpear(ServerLevel level, LivingEntity e, float dano, @Nullable UUID dueno, DamageSource tipo) {
        if (dueno != null && level.getPlayerByUUID(dueno) instanceof Player p && p != e)
            e.setLastHurtByPlayer(p);
        e.invulnerableTime = 0;
        e.hurt(tipo, dano);
        e.invulnerableTime = 0;
    }

    /** Como {@link #golpear}, pero respetando el tiempo de invulnerabilidad (para el fuego, que da a cada instante). */
    public static void golpearSinReiniciar(ServerLevel level, LivingEntity e, float dano, @Nullable UUID dueno) {
        if (dueno != null && level.getPlayerByUUID(dueno) instanceof Player p && p != e)
            e.setLastHurtByPlayer(p);
        e.hurt(torreta(level), dano);
    }

    /** Si es un enemigo, o un trozo del casco de uno. */
    public static boolean enemigo(Entity e) {
        return e instanceof Enemy || e instanceof PartEntity<?> p && p.getParent() instanceof Enemy;
    }

    /** A cuánto queda lo más cercano de su cuerpo: los barcos son mucho más largos que su caja. */
    public static double lejos(Entity e, Vec3 c) {
        double d = e.getBoundingBox().distanceToSqr(c);
        if (e.getParts() != null)
            for (PartEntity<?> p : e.getParts())
                d = Math.min(d, p.getBoundingBox().distanceToSqr(c));
        return Math.sqrt(d);
    }

    /** Una explosión que solo hiere a los enemigos (y a los del otro equipo, en una guerra de bases): ni rompe bloques ni hace daño a nadie más. */
    public static void explosion(ServerLevel level, Vec3 c, float radio, float dano, @Nullable UUID dueno) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, radio * 2, radio * 2, radio * 2),
                x -> (x instanceof Enemy || x instanceof Player p && Guerras.rivales(level, dueno, p.getUUID())) && x.isAlive() && !(x instanceof BarcoPirataEntity))) {
            double d = e.getBoundingBox().getCenter().distanceTo(c);
            if (d > radio + e.getBbWidth() / 2)
                continue;
            float parte = (float) Math.max(0.35, 1 - 0.65 * d / radio);
            golpear(level, e, dano * parte, dueno);
        }
        for (BarcoPirataEntity b : level.getEntitiesOfClass(BarcoPirataEntity.class, AABB.ofSize(c, 26, 22, 26), BarcoPirataEntity::isAlive)) {
            double d = lejos(b, c);
            if (d < radio)
                golpear(level, b, dano * (float) Math.max(0.35, 1 - 0.65 * d / radio), dueno);
        }
        for (TorretaEnemigaBlockEntity t : TorretaEnemigaBlockEntity.cerca(level, c, radio + 0.7))
            t.golpe(level, dano);
        for (NucleoGuerraBlockEntity n : NucleoGuerraBlockEntity.cerca(level, c, radio + 0.9))
            n.golpe(level, dano, dueno);
    }

    /** Una bala de alguien que ha dado en un bloque, viniendo hacia ahí: daña las torretas enemigas y el núcleo de guerra del rival. */
    public static void enBloque(ServerLevel level, Vec3 c, Vec3 direccion, float dano, @Nullable UUID quien) {
        BlockEntity be = level.getBlockEntity(BlockPos.containing(c.add(direccion.normalize().scale(0.05))));
        if (be instanceof TorretaEnemigaBlockEntity t)
            t.golpe(level, dano);
        else if (be instanceof NucleoGuerraBlockEntity n)
            n.golpe(level, dano, quien);
    }

    /** Fogonazo, humo y ruido de una explosión (sin daño), visible también desde lejos. */
    public static void efectoExplosion(ServerLevel level, Vec3 c, float tono) {
        particulas(level, ParticleTypes.EXPLOSION_EMITTER, c, 1, 0, 0);
        particulas(level, ParticleTypes.LARGE_SMOKE, c, 12, 0.6, 0.05);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2f, tono);
    }

    /** Partículas que se ven a más de 32 bloques (las normales, no). */
    public static void particulas(ServerLevel level, ParticleOptions tipo, Vec3 c, int cuantas, double reparto, double velocidad) {
        for (ServerPlayer p : level.players())
            level.sendParticles(p, tipo, true, c.x, c.y, c.z, cuantas, reparto, reparto, reparto, velocidad);
    }
}
