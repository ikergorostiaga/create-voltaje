package com.voltaje.infeccion.bicho;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * El Mutante: cuatro metros de zombi con un brazo más grande que él. Da puñetazos que levantan el suelo, salta encima, arranca un trozo de
 * tierra y lo tira, y embiste atravesando paredes de madera. Al chocar contra algo duro se queda aturdido.
 */
public class MutanteEntity extends GiganteEntity {

    public static final int GOLPE = 2, SALTO = 3, LANZA = 4, CARGA = 5, RUGE = 6, ATURDIDO = 7;
    public static final int NACER = 30, GOLPEA = 26, SALTA = 60, LANZAR = 34, COGE = 14, CARGAR = 60, PREPARA = 16, RUGIR = 40, ATURDIR = 70;
    private Vec3 rumbo = Vec3.ZERO;
    private boolean enfadado = false, cae = false;
    private float cura = 0;

    public MutanteEntity(EntityType<? extends MutanteEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
        xpReward = 80;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 220).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 12).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.6).add(Attributes.SAFE_FALL_DISTANCE, 40);
    }

    @Override
    public void travel(Vec3 mueve) {
        int e = estado();
        super.travel(e == ANDA || e == CARGA || e == SALTO ? mueve : Vec3.ZERO);
    }

    @Override
    protected void dibujar() {
        if (random.nextInt(4) == 0)
            level().addParticle(Enfermedad.VERDE, getRandomX(0.6), getY(random.nextDouble()), getRandomZ(0.6), 0, 0, 0);
        if (estado() == ATURDIDO && random.nextInt(3) == 0)
            level().addParticle(ParticleTypes.CRIT, getX() + random.nextGaussian() * 0.8, getY() + 4.4, getZ() + random.nextGaussian() * 0.8, 0, 0.1, 0);
        if (estado() == CARGA && tiempo > PREPARA) {
            BlockState st = level().getBlockState(blockPosition().below());
            if (!st.isAir())
                for (int i = 0; i < 5; i++)
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), getRandomX(0.8), getY() + 0.1, getRandomZ(0.8), 0, 0.3, 0);
        }
    }

    @Override
    protected void hacer(ServerLevel l, @Nullable LivingEntity t) {
        if (!enfadado && getHealth() < getMaxHealth() * 0.45f && estado() == ANDA) {
            enfadado = true;
            pasarA(RUGE);
        }
        switch (estado()) {
            case NACE -> {
                if (tiempo == 4)
                    playSound(InfeccionRegistro.SON_RUGIDO.get(), 4, 1);
                if (tiempo > NACER)
                    pasarA(ANDA);
            }
            case GOLPE -> {
                if (t != null && tiempo < 10)
                    mirar(t.position(), 0.35f);
                if (tiempo == 8)
                    playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4f);
                if (tiempo == 13) {
                    pegar(l, delante(2.6).add(0, 1.4, 0), 1.9, 1.8, 13, 0.9, 0.4);
                    ondaSuelo(l, delante(2.8), 4, 6);
                }
                if (tiempo > GOLPEA)
                    acabar();
            }
            case SALTO -> saltar(l, t);
            case LANZA -> {
                if (t != null && tiempo < 26)
                    mirar(t.position(), 0.35f);
                if (tiempo == COGE)
                    playSound(SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5f);
                if (tiempo == 26 && t != null) {
                    Vec3 de = delante(1.2).add(0, 4.4, 0);
                    // un poco por delante de quien corre
                    Vec3 a = t.position().add(t.getDeltaMovement().multiply(9, 0, 9)).add(0, 0.6, 0);
                    TrozoEntity.tirar(l, this, de, a, suelo(l));
                    playSound(SoundEvents.ENDER_DRAGON_FLAP, 2, 0.5f);
                }
                if (tiempo > LANZAR)
                    acabar();
            }
            case CARGA -> cargar(l, t);
            case RUGE -> {
                if (tiempo == 6)
                    playSound(InfeccionRegistro.SON_RUGIDO.get(), 5, 0.85f);
                // llama a los que haya cerca, y si está enfadado salen dos más del suelo
                if (tiempo == 14) {
                    com.voltaje.infeccion.red.Red.temblar(l, position(), 0.8f, 20, 30);
                    for (MutadoEntity m : l.getEntitiesOfClass(MutadoEntity.class, getBoundingBox().inflate(28)))
                        if (t != null && m.canAttack(t))
                            m.setTarget(t);
                    for (int i = 0; i < (enfadado ? 2 : 0); i++)
                        Aparecer.sacar(l, InfeccionRegistro.INFECTADO.get(), BlockPos.containing(delante(0).add(random.nextGaussian() * 3, 0, random.nextGaussian() * 3)), MobSpawnType.MOB_SUMMONED);
                }
                if (tiempo > RUGIR)
                    acabar();
            }
            case ATURDIDO -> {
                if (tiempo > ATURDIR)
                    acabar();
            }
            default -> andar(l, t);
        }
    }

    private static BlockState tierra(ServerLevel l, BlockPos p) {
        BlockState st = l.getBlockState(p);
        return st.isAir() || st.hasBlockEntity() ? net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState() : st;
    }

    private BlockState suelo(ServerLevel l) {
        return tierra(l, blockPosition().below());
    }

    private void acabar() {
        pasarA(ANDA);
        espera = (enfadado ? 14 : 34) + random.nextInt(20);
    }

    private void andar(ServerLevel l, @Nullable LivingEntity t) {
        if (t == null) {
            if (tickCount % 100 == 0 && random.nextInt(2) == 0)
                getNavigation().moveTo(getX() + random.nextGaussian() * 7, getY(), getZ() + random.nextGaussian() * 7, 0.7);
            return;
        }
        getLookControl().setLookAt(t, 30, 30);
        double d = distanceTo(t);
        if (tickCount % 8 == 0)
            getNavigation().moveTo(t, enfadado ? 1.5 : 1.25);
        if (tickCount % 9 == 0 && getDeltaMovement().horizontalDistanceSqr() > 0.004)
            playSound(SoundEvents.RAVAGER_STEP, 1.6f, 0.7f);
        espera--;
        if (d < 4 && espera < 22) {
            pasarA(GOLPE);
            return;
        }
        if (espera > 0)
            return;
        boolean ve = hasLineOfSight(t);
        int s = random.nextInt(10);
        if (d > 24 || !ve)
            pasarA(s < 6 ? CARGA : RUGE);
        else if (d > 8)
            pasarA(s < 4 ? LANZA : s < 7 ? SALTO : CARGA);
        else
            pasarA(s < 6 ? SALTO : CARGA);
        rumbo = t.position();
        if (estado() == CARGA)
            playSound(InfeccionRegistro.SON_RUGIDO.get(), 3, 1.2f);
    }

    private void saltar(ServerLevel l, @Nullable LivingEntity t) {
        if (tiempo < 12 && t != null) {
            rumbo = t.position();
            mirar(rumbo, 0.4f);
        }
        if (tiempo == 12) {
            Vec3 d = rumbo.subtract(position());
            double h = Math.min(20, d.horizontalDistance()), k = h / Math.max(0.1, d.horizontalDistance());
            setDeltaMovement(d.x * k / 17, 0.95 + Math.max(0, Math.min(6, d.y)) * 0.05, d.z * k / 17);
            hurtMarked = true;
            cae = true;
            playSound(SoundEvents.RAVAGER_ROAR, 2, 0.7f);
        }
        if (cae && tiempo > 16 && (onGround() || isInWater())) {
            cae = false;
            setDeltaMovement(Vec3.ZERO);
            ondaSuelo(l, position(), 6.5, 14);
            tiempo = SALTA - 14;
        }
        if (tiempo > SALTA) {
            cae = false;
            acabar();
        }
    }

    @Override
    protected void checkFallDamage(double y, boolean suelo, BlockState st, BlockPos p) {
        // no se hace daño al caer
        resetFallDistance();
    }

    private void cargar(ServerLevel l, @Nullable LivingEntity t) {
        if (tiempo < PREPARA) {
            if (t != null)
                rumbo = t.position();
            mirar(rumbo, 0.4f);
            return;
        }
        if (tiempo == PREPARA)
            rumbo = rumbo.subtract(position()).multiply(1, 0, 1).normalize();
        romper(l, getBoundingBox().inflate(0.35, 0, 0.35).expandTowards(rumbo.scale(1.2)), 2.1f);
        setDeltaMovement(rumbo.x * 0.62, getDeltaMovement().y, rumbo.z * 0.62);
        mirar(position().add(rumbo), 1);
        pegar(l, delante(1.3).add(0, 1.2, 0), 1.6, 1.6, 11, 1.4, 0.55);
        if (tiempo % 6 == 0)
            playSound(SoundEvents.RAVAGER_STEP, 2, 0.6f);
        if (horizontalCollision && tiempo > PREPARA + 4) {
            // contra algo duro: se queda aturdido
            ondaSuelo(l, delante(1.4), 3, 4);
            pasarA(ATURDIDO);
            espera = 10;
        } else if (tiempo > CARGAR)
            acabar();
    }

    @Override
    public boolean hurt(DamageSource d, float n) {
        return super.hurt(d, estado() == ATURDIDO ? Math.min(n * 1.8f, Float.MAX_VALUE) : n);
    }

    /** A él la cura no lo devuelve: lo debilita. Solo cuando ya casi no le queda vida vuelve a ser quien era. */
    @Override
    public boolean recibirCura(ServerLevel l, float cuanta) {
        if (!isAlive())
            return false;
        cura += cuanta;
        if (cura < 100)
            return true;
        cura = 0;
        hurt(damageSources().magic(), 30);
        if (isAlive() && getHealth() < getMaxHealth() * 0.2f)
            volver(l);
        else if (isAlive() && estado() != ATURDIDO)
            pasarA(ATURDIDO);
        return true;
    }

    private void volver(ServerLevel l) {
        Entity e = EntityType.VILLAGER.create(l);
        if (e == null)
            return;
        e.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        l.addFreshEntity(e);
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY(0.5), getZ(), 60, 1, 1.6, 1, 0);
        l.playSound(null, blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, getSoundSource(), 2, 1);
        spawnAtLocation(InfeccionItems.MASA.asStack(2));
        for (ServerPlayer p : l.getPlayers(p -> p.distanceToSqr(this) < 900))
            LogrosInfeccion.dar(p, "dentro");
        discard();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource d, boolean jugador) {
        super.dropCustomDeathLoot(l, d, jugador);
        spawnAtLocation(InfeccionItems.MASA.asStack(1 + random.nextInt(2)));
        spawnAtLocation(InfeccionItems.TEJIDO.asStack(3 + random.nextInt(4)));
        for (ServerPlayer p : l.getPlayers(p -> p.distanceToSqr(this) < 900))
            LogrosInfeccion.dar(p, "mutante");
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    public Cepa cepa() {
        return Cepa.MUTANTE;
    }
}
