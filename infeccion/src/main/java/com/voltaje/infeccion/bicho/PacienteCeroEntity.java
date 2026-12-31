package com.voltaje.infeccion.bicho;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.foco.Foco;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.mal.Enfermedad;
import com.voltaje.infeccion.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * El Paciente Cero, el jefe de la infección: sale del corazón cuando se le inyecta la cura. Tiene el corazón dentro del pecho, detrás de las
 * costillas, y con ellas cerradas casi nada le hace daño: hay que echarle cura (con el pulverizador, granadas o jeringuillas) para que se abran.
 */
public class PacienteCeroEntity extends GiganteEntity {

    public static final int ZARPAZO = 2, TENTACULOS = 3, LLUVIA = 4, ARRASTRA = 5, PARE = 6, ABIERTO = 7, MUERE = 8;
    public static final int NACER = 60, ZARPA = 30, BROTAR = 44, LLOVER = 70, TIRAR = 50, PARIR = 50, ABRIR = 150, MORIR = 90;
    private static final EntityDataAccessor<Integer> LENGUA = SynchedEntityData.defineId(PacienteCeroEntity.class, EntityDataSerializers.INT);
    /** La cura que lleva encima: a 100 se le abren las costillas. */
    private static final EntityDataAccessor<Float> CURA = SynchedEntityData.defineId(PacienteCeroEntity.class, EntityDataSerializers.FLOAT);

    private int ultimo = 0;
    @Nullable
    private BlockPos corazon;

    public PacienteCeroEntity(EntityType<? extends PacienteCeroEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
        xpReward = 500;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 420).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 14).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 2.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(LENGUA, 0);
        b.define(CURA, 0f);
    }

    /** De qué corazón ha salido: al caer él, se cura todo su foco. */
    public void deCorazon(BlockPos p) {
        corazon = p.immutable();
    }

    public float cura() {
        return entityData.get(CURA);
    }

    /** A quién está arrastrando con el tentáculo, o null. */
    @Nullable
    public LivingEntity arrastrado() {
        return estado() == ARRASTRA && level().getEntity(entityData.get(LENGUA)) instanceof LivingEntity v ? v : null;
    }

    /** Las costillas: 0 cerradas, 1 abiertas del todo. */
    public float abierto(float pt) {
        float t = tiempo + pt;
        return estado() == ABIERTO ? Math.clamp(Math.min(t / 10, (ABRIR - t) / 12), 0, 1) : estado() == MUERE ? 1 : 0;
    }

    @Override
    public void travel(Vec3 mueve) {
        super.travel(estado() == ANDA ? mueve : Vec3.ZERO);
    }

    @Override
    protected void dibujar() {
        if (random.nextInt(2) == 0)
            level().addParticle(Enfermedad.VERDE, getRandomX(0.8), getY(random.nextDouble()), getRandomZ(0.8), 0, 0, 0);
        if (estado() == NACE || estado() == MUERE)
            for (int i = 0; i < 4; i++)
                level().addParticle(Enfermedad.VENENO, getRandomX(1), getY(random.nextDouble()), getRandomZ(1), 0, 0.1, 0);
        if (estado() == ABIERTO) {
            Vec3 p = delante(1).add(0, 3.1, 0);
            level().addParticle(ParticleTypes.CRIT, p.x + random.nextGaussian() * 0.5, p.y + random.nextGaussian() * 0.5, p.z + random.nextGaussian() * 0.5, 0, 0.1, 0);
        }
        if (cura() > 5 && random.nextInt(2) == 0)
            level().addParticle(ParticleTypes.GLOW, getRandomX(0.8), getY(random.nextDouble()), getRandomZ(0.8), 0, 0.05, 0);
    }

    @Override
    protected void hacer(ServerLevel l, @Nullable LivingEntity t) {
        boolean furia = getHealth() < getMaxHealth() / 2;
        switch (estado()) {
            case NACE -> {
                if (tiempo == 10) {
                    playSound(InfeccionRegistro.SON_RUGIDO.get(), 6, 0.6f);
                    Red.temblar(l, position(), 1.2f, 40, 50);
                }
                if (tiempo > NACER)
                    pasarA(ANDA);
            }
            case ZARPAZO -> {
                if (t != null && tiempo < 12)
                    mirar(t.position(), 0.3f);
                if (tiempo == 12)
                    playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.35f);
                if (tiempo == 16)
                    pegar(l, delante(3).add(0, 1.6, 0), 2.6, 2.2, 15, 1.4, 0.45);
                if (tiempo > ZARPA)
                    acabar(furia);
            }
            case TENTACULOS -> {
                if (tiempo == 8)
                    playSound(InfeccionRegistro.SON_TENTACULO.get(), 4, 0.5f);
                // debajo de cada uno, y unos cuantos más alrededor
                if (tiempo == 12)
                    for (ServerPlayer p : l.getPlayers(p -> p.distanceToSqr(this) < 1600 && !p.isSpectator())) {
                        TentaculoEntity.sacar(l, this, p.position(), 1.2f, 0);
                        for (int i = 0; i < (furia ? 7 : 4); i++) {
                            double a = i * Math.PI * 2 / (furia ? 7 : 4) + random.nextDouble();
                            TentaculoEntity.sacar(l, this, suelo(l, p.position().add(Math.cos(a) * 3.4, 0, Math.sin(a) * 3.4)), 0.9f + random.nextFloat() * 0.5f, 6 + i * 4);
                        }
                    }
                if (tiempo > BROTAR)
                    acabar(furia);
            }
            case LLUVIA -> {
                if (t != null)
                    mirar(t.position(), 0.1f);
                if (tiempo > 14 && tiempo < LLOVER - 14 && tiempo % (furia ? 3 : 5) == 0 && t != null) {
                    Vec3 a = t.position().add(random.nextGaussian() * 3.5, 0, random.nextGaussian() * 3.5);
                    EsporaEntity.lanzar(l, this, position().add(0, 5.2, 0), a);
                    playSound(SoundEvents.LLAMA_SPIT, 2, 0.4f);
                }
                if (tiempo > LLOVER)
                    acabar(furia);
            }
            case ARRASTRA -> {
                LivingEntity v = arrastrado();
                if (v == null || !v.isAlive() || tiempo > TIRAR) {
                    pasarA(v != null && distanceTo(v) < 5 ? ZARPAZO : ANDA);
                    espera = 20;
                    break;
                }
                mirar(v.position(), 0.4f);
                if (tiempo > 8) {
                    Vec3 d = position().add(0, 1, 0).subtract(v.position());
                    if (d.length() > 3.6) {
                        d = d.normalize().scale(0.62);
                        v.setDeltaMovement(d.x, Math.max(0.12, d.y), d.z);
                        v.hurtMarked = true;
                        v.resetFallDistance();
                    } else {
                        pasarA(ZARPAZO);
                        break;
                    }
                }
                if (tiempo == 8)
                    v.hurt(damageSources().mobAttack(this), 4);
            }
            case PARE -> {
                if (tiempo == 10)
                    playSound(InfeccionRegistro.SON_LATIDO.get(), 4, 0.5f);
                if (tiempo == 26 || tiempo == 34 || furia && tiempo == 42) {
                    EntityType<? extends net.minecraft.world.entity.Mob> que = random.nextInt(3) == 0 ? InfeccionRegistro.TREPADOR.get() : random.nextInt(4) == 0 ? InfeccionRegistro.HINCHADO.get() : InfeccionRegistro.INFECTADO.get();
                    var m = Aparecer.sacar(l, que, BlockPos.containing(delante(2.5)), MobSpawnType.MOB_SUMMONED);
                    if (m != null && t != null)
                        m.setTarget(t);
                }
                if (tiempo > PARIR)
                    acabar(furia);
            }
            case ABIERTO -> {
                if (tiempo == 2)
                    playSound(SoundEvents.WARDEN_HURT, 4, 0.6f);
                if (tiempo % 20 == 0)
                    playSound(InfeccionRegistro.SON_LATIDO.get(), 3, 1.2f);
                if (tiempo > ABRIR) {
                    entityData.set(CURA, 0f);
                    acabar(furia);
                }
            }
            case MUERE -> morir(l);
            default -> andar(t, furia);
        }
        // la cura que no llega a abrirlo se le va pasando
        if (estado() != ABIERTO && cura() > 0 && tickCount % 20 == 0)
            entityData.set(CURA, Math.max(0, cura() - 1));
    }

    private void acabar(boolean furia) {
        pasarA(ANDA);
        espera = (furia ? 18 : 40) + random.nextInt(20);
    }

    /** El suelo que haya cerca de ese punto. */
    private static Vec3 suelo(ServerLevel l, Vec3 p) {
        BlockPos.MutableBlockPos q = BlockPos.containing(p).above(2).mutable();
        for (int i = 0; i < 7; i++, q.move(0, -1, 0))
            if (!l.getBlockState(q).getCollisionShape(l, q).isEmpty())
                return new Vec3(p.x, q.getY() + 1, p.z);
        return p;
    }

    private void andar(@Nullable LivingEntity t, boolean furia) {
        if (t == null)
            return;
        getLookControl().setLookAt(t, 30, 30);
        double d = distanceTo(t);
        if (d > 4.5) {
            if (tickCount % 10 == 0)
                getNavigation().moveTo(t, furia ? 1.5 : 1.15);
        } else {
            getNavigation().stop();
            mirar(t.position(), 0.2f);
        }
        if (tickCount % 12 == 0 && getDeltaMovement().horizontalDistanceSqr() > 0.001)
            playSound(SoundEvents.SLIME_BLOCK_STEP, 2, 0.4f);
        espera--;
        if (d < 5 && espera < 26) {
            pasarA(ZARPAZO);
            return;
        }
        if (espera > 0)
            return;
        // nunca lo mismo dos veces seguidas
        int que;
        do {
            int s = random.nextInt(10);
            que = d > 14 && hasLineOfSight(t) && s < 4 ? ARRASTRA : s < 5 ? TENTACULOS : s < 8 ? LLUVIA : PARE;
        } while (que == ultimo);
        ultimo = que;
        if (que == ARRASTRA)
            entityData.set(LENGUA, t.getId());
        pasarA(que);
    }

    /** Con las costillas cerradas, los golpes y las balas casi no le hacen nada. */
    @Override
    public boolean hurt(DamageSource d, float n) {
        if (estado() == MUERE && !d.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return false;
        if (d.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return super.hurt(d, n);
        if (estado() != ABIERTO) {
            n *= 0.15f;
            if (level() instanceof ServerLevel l && n > 0.5f)
                l.playSound(null, blockPosition(), SoundEvents.TURTLE_SHAMBLE, getSoundSource(), 1.4f, 0.5f);
        }
        // el último golpe no lo mata: empieza a deshacerse
        if (n >= getHealth() && !level().isClientSide) {
            setHealth(1);
            pasarA(MUERE);
            return true;
        }
        return super.hurt(d, n);
    }

    @Override
    public boolean recibirCura(ServerLevel l, float cuanta) {
        if (!isAlive() || estado() == MUERE || estado() == NACE)
            return false;
        if (estado() == ABIERTO) {
            hurt(damageSources().magic(), cuanta * 0.25f);
            return true;
        }
        entityData.set(CURA, Math.min(100, cura() + cuanta * 0.5f));
        if (cura() >= 100)
            pasarA(ABIERTO);
        return true;
    }

    private void morir(ServerLevel l) {
        if (tiempo == 2)
            playSound(InfeccionRegistro.SON_RUGIDO.get(), 6, 0.45f);
        if (tiempo % 8 == 0) {
            l.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(0.5), getZ(), 2, 1.2, 1.8, 1.2, 0);
            l.sendParticles(ParticleTypes.END_ROD, getX(), getY(0.6), getZ(), 20, 0.6, 1, 0.6, 0.18);
            Red.temblar(l, position(), 0.7f, 10, 40);
            playSound(SoundEvents.SLIME_BLOCK_BREAK, 3, 0.5f);
        }
        if (tiempo < MORIR)
            return;
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(0.5), getZ(), 1, 0, 0, 0, 0);
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY(0.5), getZ(), 150, 3, 2, 3, 0.2);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 5, 0.6f);
        playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 2, 1);
        spawnAtLocation(InfeccionItems.CORAZON_CERO.asStack());
        spawnAtLocation(InfeccionItems.MASA.asStack(4 + random.nextInt(3)));
        spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 5 + random.nextInt(4)));
        net.minecraft.world.entity.ExperienceOrb.award(l, position(), xpReward);
        for (ServerPlayer p : l.getPlayers(p -> p.distanceToSqr(this) < 3600))
            LogrosInfeccion.dar(p, "cero");
        curarFoco(l);
        barra.removeAllPlayers();
        discard();
    }

    private void curarFoco(ServerLevel l) {
        Focos fs = Focos.de(l);
        Foco f = corazon == null ? fs.cerca(blockPosition(), 70) : fs.en(corazon);
        if (f != null) {
            f.morir(l);
            fs.setDirty();
        }
    }

    /** Si algo lo quita de golpe (la orden kill), su foco también se cura. */
    @Override
    public void die(DamageSource d) {
        super.die(d);
        if (level() instanceof ServerLevel l)
            curarFoco(l);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (corazon != null)
            t.putLong("Corazon", corazon.asLong());
        t.putFloat("Cura", cura());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        corazon = t.contains("Corazon") ? BlockPos.of(t.getLong("Corazon")) : null;
        entityData.set(CURA, t.getFloat("Cura"));
        if (t.contains("Corazon") && tickCount == 0)
            pasarA(ANDA);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return InfeccionRegistro.SON_LATIDO.get();
    }

    @Override
    public Cepa cepa() {
        return Cepa.MUTANTE;
    }
}
