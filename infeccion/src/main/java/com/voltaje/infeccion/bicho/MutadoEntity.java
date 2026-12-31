package com.voltaje.infeccion.bicho;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lo común a los infectados corrientes: contagian al pegar, no se atacan entre ellos, y con la cura vuelven a ser lo que eran (se acuerdan
 * del animal o del aldeano que fueron, con su nombre y todo).
 */
public abstract class MutadoEntity extends Monster implements Mutado {

    /** Lo curado que está: a 100 vuelve a ser lo que era. Se ve porque se va quedando sin veneno. */
    private static final EntityDataAccessor<Float> CURA = SynchedEntityData.defineId(MutadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> VARIANTE = SynchedEntityData.defineId(MutadoEntity.class, EntityDataSerializers.INT);

    /** Lo que era antes, si se sabe. */
    @Nullable
    protected CompoundTag era;
    private int curado = 0;

    protected MutadoEntity(EntityType<? extends MutadoEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CURA, 0f);
        b.define(VARIANTE, 0);
    }

    public int variante() {
        return entityData.get(VARIANTE);
    }

    public void ponerVariante(int v) {
        entityData.set(VARIANTE, v);
    }

    public float cura() {
        return entityData.get(CURA);
    }

    /** Cuántos dibujos distintos tiene. */
    protected int variantes() {
        return 1;
    }

    protected abstract float contagia();

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Mutado.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, e -> !Contagio.parece(e)));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 15, true, false, e -> e instanceof Villager || e instanceof IronGolem || presa(e)));
    }

    /** Los animales que tiene al lado. */
    private boolean presa(LivingEntity e) {
        return !(e instanceof Player) && e.getType().is(Enfermedad.CONTAGIABLE) && Contagio.nivel(e) <= 0 && distanceToSqr(e) < 100;
    }

    @Override
    public boolean canAttack(LivingEntity e) {
        return !(e instanceof Mutado) && super.canAttack(e);
    }

    @Override
    public boolean isAlliedTo(Entity e) {
        return e instanceof Mutado || super.isAlliedTo(e);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        boolean da = super.doHurtTarget(e);
        if (da && e instanceof LivingEntity v)
            Contagio.sumar(v, contagia());
        return da;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (random.nextInt(22) == 0)
                level().addParticle(Enfermedad.VERDE, getRandomX(0.5), getY(random.nextDouble()), getRandomZ(0.5), 0, 0, 0);
            if (cura() > 0 && random.nextInt(3) == 0)
                level().addParticle(ParticleTypes.GLOW, getRandomX(0.7), getY(random.nextDouble()), getRandomZ(0.7), 0, 0.05, 0);
        } else if (cura() > 0 && ++curado > 100 && tickCount % 10 == 0)
            entityData.set(CURA, Math.max(0, cura() - 4));
    }

    @Override
    public boolean recibirCura(ServerLevel l, float cuanta) {
        if (!isAlive())
            return false;
        curado = 0;
        entityData.set(CURA, Math.min(100, cura() + cuanta));
        if (cura() >= 100)
            volver(l);
        return true;
    }

    /** Vuelve a ser lo que era. */
    protected void volver(ServerLevel l) {
        Entity e = null;
        if (era != null)
            e = EntityType.create(era.copy(), l).orElse(null);
        if (e == null)
            e = sano().create(l);
        if (e == null)
            return;
        e.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        e.setUUID(UUID.randomUUID());
        getTags().forEach(e::addTag);
        if (e instanceof Mob m) {
            if (era == null)
                m.finalizeSpawn(l, l.getCurrentDifficultyAt(blockPosition()), MobSpawnType.CONVERSION, null);
            m.setHealth(m.getMaxHealth());
            m.setPersistenceRequired();
            Contagio.curar(m, 24000);
        }
        l.addFreshEntity(e);
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY(0.6), getZ(), 24, 0.5, 0.7, 0.5, 0);
        l.sendParticles(ParticleTypes.CLOUD, getX(), getY(0.5), getZ(), 14, 0.4, 0.5, 0.4, 0.03);
        l.playSound(null, blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.NEUTRAL, 1, 1.2f);
        for (ServerPlayer p : l.getPlayers(p -> p.distanceToSqr(this) < 400))
            LogrosInfeccion.dar(p, "curado");
        discard();
    }

    /** En qué se convierte al curarlo si nadie sabe lo que era. */
    protected abstract EntityType<? extends Entity> sano();

    // ------------------------------------------------------------------ convertirse

    /** Alguien se convierte en uno de ellos. */
    @Nullable
    public static MutadoEntity convertir(ServerLevel l, LivingEntity v) {
        boolean gente = v instanceof Player || v instanceof net.minecraft.world.entity.npc.AbstractVillager || v instanceof net.minecraft.world.entity.monster.AbstractIllager;
        MutadoEntity m = gente ? InfeccionRegistro.INFECTADO.get().create(l) : InfeccionRegistro.BESTIA.get().create(l);
        if (m == null)
            return null;
        m.moveTo(v.getX(), v.getY(), v.getZ(), v.getYRot(), 0);
        m.yBodyRot = m.yHeadRot = v.getYRot();
        m.finalizeSpawn(l, l.getCurrentDifficultyAt(v.blockPosition()), MobSpawnType.CONVERSION, null);
        if (v instanceof Player p && m instanceof InfectadoEntity i)
            i.ponerJugador(p.getGameProfile());
        else if (v instanceof Mob) {
            CompoundTag t = new CompoundTag();
            Contagio.curar(v, 0);
            v.setHealth(Math.max(1, v.getHealth()));
            if (v.saveAsPassenger(t) || v.save(t)) {
                t.remove("DeathTime");
                t.remove("HurtTime");
                m.era = t;
            }
            if (m instanceof BestiaEntity b)
                b.deQue(v);
            m.setCustomName(v.getCustomName());
        }
        v.getTags().forEach(m::addTag);
        m.setPersistenceRequired();
        l.addFreshEntity(m);
        l.sendParticles(Enfermedad.VERDE, v.getX(), v.getY(0.5), v.getZ(), 40, 0.4, 0.6, 0.4, 0.05);
        l.sendParticles(ParticleTypes.SQUID_INK, v.getX(), v.getY(0.5), v.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
        l.playSound(null, v.blockPosition(), InfeccionRegistro.SON_GEMIDO.get(), SoundSource.HOSTILE, 1.6f, 0.8f);
        if (!(v instanceof Player))
            v.discard();
        return m;
    }

    // ------------------------------------------------------------------ lo demás

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType t, @Nullable SpawnGroupData g) {
        ponerVariante(random.nextInt(variantes()));
        return super.finalizeSpawn(l, d, t, g);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Variante", variante());
        t.putFloat("Cura", cura());
        if (era != null)
            t.put("Era", era);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        ponerVariante(t.getInt("Variante"));
        entityData.set(CURA, t.getFloat("Cura"));
        era = t.contains("Era") ? t.getCompound("Era") : null;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource d, boolean jugador) {
        super.dropCustomDeathLoot(l, d, jugador);
        if (random.nextInt(3) == 0)
            spawnAtLocation(InfeccionItems.TEJIDO.asStack());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return InfeccionRegistro.SON_GEMIDO.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource d) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos p, BlockState st) {
        playSound(SoundEvents.ZOMBIE_STEP, 0.15f, 0.8f);
    }

    @Override
    public boolean isSensitiveToWater() {
        return false;
    }
}
