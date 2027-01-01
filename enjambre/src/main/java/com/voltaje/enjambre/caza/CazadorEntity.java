package com.voltaje.enjambre.caza;

import java.util.EnumSet;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Un cazador de la Unidad de Contención: caen del cielo con propulsores y saben que lo que nos hace daño es la electricidad. */
public class CazadorEntity extends Monster {

    /** El de la porra eléctrica, el del rifle y el capitán, que lanza la red. */
    public static final int PORRA = 0, RIFLE = 1, CAPITAN = 2;
    public static final String[] TIPOS = { "porra", "rifle", "capitan" };
    /** Los ticks que tarda el rifle en cargarse. */
    public static final int CARGA = 26;
    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(CazadorEntity.class, EntityDataSerializers.INT), APUNTA = SynchedEntityData.defineId(CazadorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CAE = SynchedEntityData.defineId(CazadorEntity.class, EntityDataSerializers.BOOLEAN), SUBE = SynchedEntityData.defineId(CazadorEntity.class, EntityDataSerializers.BOOLEAN);

    private int aburrido = 0, red = 60;
    /** En el dibujo: cuánto lleva apuntando, y lo que le queda del fogonazo. */
    public int carga = 0, fogonazo = 0;
    /** En las escenas de ayuda no se puede buscar a quién apunta: se le dice. */
    public boolean posa = false;

    public CazadorEntity(EntityType<? extends CazadorEntity> t, Level l) {
        super(t, l);
        xpReward = 12;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.MOVEMENT_SPEED, 0.31).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.ARMOR, 6).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(TIPO, PORRA);
        b.define(APUNTA, -1);
        b.define(CAE, false);
        b.define(SUBE, false);
    }

    public int tipo() {
        return Math.floorMod(entityData.get(TIPO), TIPOS.length);
    }

    public void tipo(int t) {
        entityData.set(TIPO, t);
        boolean jefe = t == CAPITAN;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(jefe ? 60 : t == RIFLE ? 22 : 30);
        getAttribute(Attributes.ARMOR).setBaseValue(jefe ? 10 : t == RIFLE ? 4 : 8);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(jefe ? 7 : 5);
        xpReward = jefe ? 30 : 12;
        setHealth(getMaxHealth());
    }

    /** Viene cayendo con los propulsores encendidos. */
    public boolean cae() {
        return entityData.get(CAE);
    }

    public void cae(boolean si) {
        entityData.set(CAE, si);
    }

    /** Se marcha volando. */
    public boolean sube() {
        return entityData.get(SUBE);
    }

    @Nullable
    public Entity apunta() {
        int i = entityData.get(APUNTA);
        return i < 0 ? null : level().getEntity(i);
    }

    public static boolean presa(LivingEntity x) {
        return x instanceof CriaEntity c && c.getClass() == CriaEntity.class || x instanceof Player p && Cuerpo.alien(p) != null && !p.isCreative() && !p.isSpectator();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Disparar());
        goalSelector.addGoal(2, new Perseguir());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, CazadorEntity.class).setAlertOthers());
        // nos detectan aunque no nos vean
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, CazadorEntity::presa));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, CriaEntity.class, 10, true, false, CazadorEntity::presa));
    }

    private class Perseguir extends MeleeAttackGoal {
        Perseguir() {
            super(CazadorEntity.this, 1.15, true);
        }

        @Override
        public boolean canUse() {
            return tipo() != RIFLE && !cae() && !sube() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !sube() && super.canContinueToUse();
        }
    }

    /** El del rifle se queda a distancia, apunta un rato con la luz puesta y suelta el rayo. */
    private class Disparar extends Goal {
        private int espera = 20, sinVer = 0;

        Disparar() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return tipo() == RIFLE && getTarget() != null && getTarget().isAlive() && !cae() && !sube();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            apuntar(null);
            getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null)
                return;
            boolean ve = getSensing().hasLineOfSight(t);
            double d = distanceTo(t);
            getLookControl().setLookAt(t, 40, 40);
            sinVer = ve ? 0 : sinVer + 1;
            if (carga > 0) {
                getNavigation().stop();
                if (sinVer > 8 || d > 34) {
                    apuntar(null);
                    espera = 15;
                } else if (++carga > CARGA) {
                    disparar(t);
                    apuntar(null);
                    espera = 34 + getRandom().nextInt(16);
                }
                return;
            }
            if (d < 7) {
                // demasiado cerca: retrocede sin dejar de mirar
                Vec3 v = position().subtract(t.position()).normalize().scale(5);
                getNavigation().moveTo(getX() + v.x, getY(), getZ() + v.z, 1.2);
            } else if (d > 18 || !ve)
                getNavigation().moveTo(t, 1.1);
            else
                getNavigation().stop();
            if (--espera <= 0 && ve && d < 26) {
                carga = 1;
                apuntar(t);
                Ataques.sonar(CazadorEntity.this, EnjambreRegistro.SON_CARGA.get(), 1, 1);
            }
        }
    }

    private void apuntar(@Nullable LivingEntity t) {
        entityData.set(APUNTA, t == null ? -1 : t.getId());
        if (t == null)
            carga = 0;
    }

    /** La boca del rifle: por delante y un poco a la derecha. */
    public Vec3 boca(float pt) {
        float g = net.minecraft.util.Mth.rotLerp(pt, yBodyRotO, yBodyRot) * net.minecraft.util.Mth.DEG_TO_RAD;
        Vec3 d = new Vec3(-Math.sin(g), 0, Math.cos(g)), der = new Vec3(-d.z, 0, d.x);
        return getPosition(pt).add(0, 1.36, 0).add(d.scale(1.05)).add(der.scale(0.22));
    }

    private void disparar(LivingEntity t) {
        Vec3 a = boca(1), b = t.getBoundingBox().getCenter();
        // una pared de por medio se lo come
        var h = level().clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        boolean da = h.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
        Red.efecto((ServerLevel) level(), Red.RAYO, this, da ? b : h.getLocation(), 1, 0x8ACBFF);
        Ataques.sonar(this, EnjambreRegistro.SON_RAYO.get(), 1.2f, 0.95f + getRandom().nextFloat() * 0.1f);
        if (da) {
            t.invulnerableTime = 0;
            t.hurt(Caza.electrico(level(), this), 6);
        }
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        e.invulnerableTime = 0;
        boolean da = e.hurt(Caza.electrico(level(), this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (da) {
            if (e instanceof LivingEntity v)
                v.knockback(0.5, getX() - e.getX(), getZ() - e.getZ());
            Ataques.sonar(this, EnjambreRegistro.SON_RAYO.get(), 0.7f, 1.5f);
            ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 16, 0.25, 0.3, 0.25, 0.25);
        }
        return da;
    }

    // ------------------------------------------------------------------ venir, lanzar la red y marcharse

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            carga = apunta() != null || posa ? carga + 1 : 0;
            fogonazo = Math.max(0, fogonazo - 1);
            if (cae() || sube())
                for (int i = -1; i <= 1; i += 2) {
                    float g = yBodyRot * net.minecraft.util.Mth.DEG_TO_RAD;
                    level().addParticle(ParticleTypes.CLOUD, getX() + Math.sin(g) * 0.4 + Math.cos(g) * 0.2 * i, getY() + 0.7, getZ() - Math.cos(g) * 0.4 + Math.sin(g) * 0.2 * i, 0, -0.35, 0);
                }
            return;
        }
        if (cae()) {
            fallDistance = 0;
            double y = getDeltaMovement().y;
            setDeltaMovement(getDeltaMovement().x * 0.9, Math.max(y, suelo() ? -0.28 : -0.75), getDeltaMovement().z * 0.9);
            if (onGround() || isInWater()) {
                cae(false);
                BlockState bajo = level().getBlockState(getOnPos());
                if (!bajo.isAir())
                    ((ServerLevel) level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bajo), getX(), getY() + 0.1, getZ(), 30, 0.5, 0.1, 0.5, 0.15);
                level().playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_STEP, getSoundSource(), 1.2f, 0.7f);
            }
        } else if (sube()) {
            setDeltaMovement(0, Math.min(1.2, getDeltaMovement().y + 0.14), 0);
            noPhysics = true;
            if (++aburrido > 70)
                discard();
        }
    }

    /** ¿Hay suelo cerca por debajo? Para frenar. */
    private boolean suelo() {
        for (int i = 1; i <= 5; i++)
            if (!level().getBlockState(blockPosition().below(i)).isAir())
                return true;
        return false;
    }

    /** Se ha acabado la caza: enciende los propulsores y se va. */
    public void marchar() {
        if (sube())
            return;
        entityData.set(SUBE, true);
        setNoGravity(true);
        setTarget(null);
        aburrido = 0;
        Ataques.sonar(this, EnjambreRegistro.SON_CAIDA.get(), 0.4f, 1.6f);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        // a un humano le dejan en paz, si no ha empezado él
        if (t instanceof Player && !presa(t) && getLastHurtByMob() != t) {
            setTarget(null);
            t = null;
        }
        if (cae() || sube())
            return;
        if (t == null) {
            if (++aburrido > 900)
                marchar();
            return;
        }
        aburrido = 0;
        if (tipo() == CAPITAN && --red <= 0 && t instanceof Player && hasLineOfSight(t) && distanceTo(t) > 3.5 && distanceTo(t) < 20) {
            red = 150;
            RedEntity r = new RedEntity(EnjambreRegistro.RED.get(), level());
            r.setOwner(this);
            r.setPos(getX(), getEyeY() - 0.2, getZ());
            Vec3 d = t.getBoundingBox().getCenter().subtract(r.position());
            r.shoot(d.x, d.y + d.horizontalDistance() * 0.07, d.z, 1.15f, 2);
            level().addFreshEntity(r);
            swing(net.minecraft.world.InteractionHand.OFF_HAND);
            Ataques.sonar(this, EnjambreRegistro.SON_RED.get(), 1, 1);
        }
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.is(DamageTypes.FALL) || s.is(Caza.ELECTRICO) || (cae() || sube()) && s.is(DamageTypes.IN_WALL))
            return false;
        return super.hurt(s, n);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (level() instanceof ServerLevel l)
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1, getZ(), 24, 0.3, 0.5, 0.3, 0.3);
        if (s.getEntity() instanceof ServerPlayer p) {
            Logros.dar(p, "cazador");
            Caza.caido(p, this);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource s, boolean jugador) {
        super.dropCustomDeathLoot(l, s, jugador);
        if (tipo() == CAPITAN || random.nextFloat() < 0.25f)
            spawnAtLocation(EnjambreItems.MODULO.get());
        if (random.nextFloat() < 0.6f)
            spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE, 1 + random.nextInt(4)));
    }

    @Override
    public Component getName() {
        return hasCustomName() ? super.getName() : Component.translatable("entity.voltaje_enjambre.cazador." + TIPOS[tipo()]);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void checkDespawn() {
        if (isPersistenceRequired())
            return;
        // si se le deja muy atrás, se vuelve a su base
        Entity p = level().getNearestPlayer(this, -1);
        if (p == null || p.distanceToSqr(this) > 110 * 110)
            discard();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return getTarget() == null ? null : EnjambreRegistro.SON_RADIO.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.ZOMBIE_ATTACK_IRON_DOOR;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5f;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Tipo", tipo());
        t.putBoolean("Cae", cae());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Tipo")) {
            float v = getHealth();
            tipo(t.getInt("Tipo"));
            if (t.contains("Health"))
                setHealth(v);
        }
        cae(t.getBoolean("Cae"));
    }
}
