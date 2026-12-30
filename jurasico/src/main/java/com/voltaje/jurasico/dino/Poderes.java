package com.voltaje.jurasico.dino;

import com.voltaje.jurasico.JurasicoRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Lo que sabe hacer cada dinosaurio, lo mande quien lo monta o lo decida él. */
public final class Poderes {

    private Poderes() {
    }

    /** Peleando por su cuenta: solo si le sirve de algo ahora. */
    static void solo(DinoEntity d, LivingEntity malo) {
        double l = d.distanceTo(malo);
        boolean cerca = d.isWithinMeleeAttackRange(malo);
        boolean vale = switch (d.especie()) {
            case TREX -> l < 14;
            case RAPTOR -> l > 3 && l < 9 && d.onGround();
            case DILOFOSAURIO -> l > 2.5 && l < 14 && d.hasLineOfSight(malo);
            case TRICERATOPS -> l > 5 && l < 16 && d.onGround();
            case ESTEGOSAURIO, ANQUILOSAURIO -> cerca;
            case BRAQUIOSAURIO -> l < 8;
            case PTERANODON -> d.volando() && l < 10;
            case MOSASAURIO -> l < 8 && d.isInWater();
        };
        if (!vale)
            return;
        Vec3 dir = malo.getBoundingBox().getCenter().subtract(d.position().add(0, d.getBbHeight() * 0.6, 0)).normalize();
        if (usar(d, dir))
            impulso(d, dir);
    }

    /** La parte que se nota al momento en el cuerpo del dinosaurio (en el juego de quien lo monta, o en el servidor si va solo). */
    static void impulso(DinoEntity d, Vec3 dir) {
        Vec3 h = new Vec3(dir.x, 0, dir.z).normalize();
        switch (d.especie()) {
            case RAPTOR -> d.setDeltaMovement(h.x * 1.15, 0.62, h.z * 1.15);
            case MOSASAURIO -> {
                if (!d.isInWater())
                    return;
                d.setDeltaMovement(dir.x * 1.5, Math.max(0.5, dir.y * 1.9 + 0.35), dir.z * 1.5);
            }
            case TRICERATOPS -> d.embiste = 26;
            case PTERANODON -> d.setDeltaMovement(dir.scale(1.9));
            default -> {
                return;
            }
        }
        d.hasImpulse = true;
    }

    /** Lo que le pasa a los demás. Solo en el servidor. */
    public static boolean usar(DinoEntity d, Vec3 dir) {
        if (!(d.level() instanceof ServerLevel sl) || !d.listo() || !d.isAlive() || d.dormido() || d.isBaby())
            return false;
        DamageSource dano = d.damageSources().mobAttack(d);
        switch (d.especie()) {
            case TREX -> {
                d.playSound(JurasicoRegistro.SON_TREX_RUGIDO.get(), 5, d.getVoicePitch());
                for (LivingEntity e : d.cerca(d.getBoundingBox().inflate(22, 8, 22))) {
                    if (d.isTame() && e instanceof Player)
                        continue;
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1), d);
                    if (e.getMaxHealth() < 150 && e instanceof PathfinderMob m && m.isAlive()) {
                        m.setTarget(null);
                        Vec3 v = DefaultRandomPos.getPosAway(m, 16, 7, d.position());
                        if (v != null)
                            m.getNavigation().moveTo(v.x, v.y, v.z, 1.6);
                    }
                    Vec3 lejos = e.position().subtract(d.position()).multiply(1, 0, 1);
                    if (lejos.length() < 9) {
                        e.push(lejos.normalize().x * 0.7, 0.25, lejos.normalize().z * 0.7);
                        e.hurtMarked = true;
                    }
                }
            }
            case RAPTOR -> {
                d.embiste = 16;
                d.playSound(JurasicoRegistro.SON_RAPTOR_ATAQUE.get(), 1.6f, d.getVoicePitch());
            }
            case DILOFOSAURIO -> {
                EscupitajoEntity e = new EscupitajoEntity(sl, d);
                Vec3 b = d.boca();
                e.setPos(b.x, b.y, b.z);
                e.shoot(dir.x, dir.y + 0.06, dir.z, 1.7f, 2);
                sl.addFreshEntity(e);
                d.playSound(JurasicoRegistro.SON_ESCUPE.get(), 1.4f, 1);
            }
            case TRICERATOPS -> {
                d.embiste = 30;
                d.playSound(d.voz(), 2, 0.8f);
            }
            case ESTEGOSAURIO -> {
                d.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5f);
                onda(d, dano, 5.5, 1.3f, 2.4, 0.35);
            }
            case ANQUILOSAURIO -> {
                d.playSound(net.minecraft.sounds.SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4f, 0.8f);
                onda(d, dano, 4.2, 1.5f, 1.6, 0.3);
                if (d.getControllingPassenger() instanceof Player p)
                    romper(sl, d, p, dir);
            }
            case BRAQUIOSAURIO -> {
                d.playSound(JurasicoRegistro.SON_PASO.get(), 4, 0.6f);
                onda(d, dano, 9, 1.4f, 1.2, 0.95);
                polvo(sl, d, 7, 90);
            }
            case PTERANODON -> {
                d.embiste = 14;
                d.playSound(JurasicoRegistro.SON_PTERA.get(), 2, 1.1f);
            }
            case MOSASAURIO -> {
                if (!d.isInWater())
                    return false;
                d.embiste = 26;
                d.playSound(JurasicoRegistro.SON_MOSA.get(), 3, 1);
                sl.sendParticles(ParticleTypes.SPLASH, d.getX(), d.getY() + 1, d.getZ(), 120, 1.6, 0.6, 1.6, 0.3);
            }
        }
        d.gastarPoder();
        d.gestoATodos(DinoEntity.ESPECIAL);
        return true;
    }

    /** A todos los que tiene alrededor, menos cuanto más lejos. */
    private static void onda(DinoEntity d, DamageSource dano, double lejos, float fuerza, double empuja, double arriba) {
        for (LivingEntity e : d.cerca(d.getBoundingBox().inflate(lejos, 2.5, lejos))) {
            Vec3 v = e.position().subtract(d.position()).multiply(1, 0, 1);
            double k = 1 - Mth.clamp((v.length() - d.getBbWidth() / 2) / lejos, 0, 1);
            if (k <= 0 || !e.hurt(dano, d.fuerza((float) (fuerza * (0.4 + 0.6 * k)))))
                continue;
            v = v.normalize();
            e.push(v.x * empuja * k, arriba * (0.5 + 0.5 * k), v.z * empuja * k);
            e.hurtMarked = true;
        }
    }

    private static void polvo(ServerLevel sl, DinoEntity d, double r, int n) {
        BlockState suelo = d.getBlockStateOn();
        if (suelo.isAir())
            return;
        for (int i = 0; i < n; i++) {
            double a = d.getRandom().nextDouble() * Mth.TWO_PI, l = Math.sqrt(d.getRandom().nextDouble()) * r;
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, suelo), d.getX() + Math.cos(a) * l, d.getY() + 0.2, d.getZ() + Math.sin(a) * l, 3, 0.2, 0.2, 0.2, 0.15);
        }
    }

    /** El mazazo pica un hueco de 3x3x2 delante, hasta la dureza de la piedra y sus menas. */
    private static void romper(ServerLevel sl, DinoEntity d, Player p, Vec3 dir) {
        Vec3 frente = Vec3.directionFromRotation(0, d.getYRot());
        int y0 = dir.y < -0.75 ? -1 : 0;
        BlockPos base = BlockPos.containing(d.position().add(frente.scale(d.getBbWidth() / 2 + 0.8)));
        boolean x = Math.abs(frente.x) > Math.abs(frente.z);
        for (int f = 0; f < 2; f++)
            for (int l = -1; l <= 1; l++)
                for (int y = y0; y < y0 + 3; y++) {
                    BlockPos q = x ? base.offset(f * (int) Math.signum(frente.x), y, l) : base.offset(l, y, f * (int) Math.signum(frente.z));
                    BlockState b = sl.getBlockState(q);
                    float duro = b.getDestroySpeed(sl, q);
                    if (b.isAir() || duro < 0 || duro > 4.6f || b.hasBlockEntity() || !b.getFluidState().isEmpty() || !sl.mayInteract(p, q) || !p.mayBuild())
                        continue;
                    if (net.neoforged.neoforge.common.CommonHooks.fireBlockBreak(sl, net.minecraft.world.level.GameType.SURVIVAL, (net.minecraft.server.level.ServerPlayer) p, q, b).isCanceled())
                        continue;
                    sl.destroyBlock(q, true, p);
                }
    }

    // ------------------------------------------------------------------ en el juego de cada uno

    static void verse(DinoEntity d, byte id) {
        if (id != DinoEntity.ESPECIAL)
            return;
        switch (d.especie()) {
            case TREX -> temblor(d, 1.1f, 34, 34);
            case BRAQUIOSAURIO -> temblor(d, 2.2f, 24, 30);
            case ANQUILOSAURIO -> temblor(d, 0.9f, 10, 16);
            default -> {
            }
        }
    }

    static void temblor(DinoEntity d, float fuerza, int ticks, double lejos) {
        com.voltaje.jurasico.client.DinoCliente.temblor(d, fuerza, ticks, lejos);
    }
}
