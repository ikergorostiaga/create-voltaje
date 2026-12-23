package com.voltaje.defensa.cuartel;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeItems;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Soldado robot: patrulla la zona de su cuartel, dispara a los monstruos y vuelve a repararse cuando le queda poca vida. Los
 * que llegan con una baliza de refuerzos no tienen cuartel: siguen a quien los llamó y se van a los dos minutos.
 */
public class SoldadoEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> TIROS = SynchedEntityData.defineId(SoldadoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> APUNTA = SynchedEntityData.defineId(SoldadoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double ALCANCE = 18;

    @Nullable
    private BlockPos casa;
    @Nullable
    private UUID dueno;
    /** Ticks que le quedan si es un refuerzo; -1 si es de un cuartel. */
    private int quedan = -1;
    private int sinCasa = 0;
    private boolean roto = false;
    /** Solo en el cliente. */
    private int tiroEn = -100;
    public float alza, alzaAntes;

    public SoldadoEntity(EntityType<? extends SoldadoEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 0;
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    void nacer(BlockPos casa, @Nullable UUID dueno) {
        this.casa = casa.immutable();
        this.dueno = dueno;
    }

    /** Un refuerzo: sin cuartel y por un rato. */
    void refuerzo(UUID dueno, int ticks) {
        this.dueno = dueno;
        quedan = ticks;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TIROS, 0).define(APUNTA, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato == TIROS && level().isClientSide && !firstTick)
            tiroEn = tickCount;
    }

    public float edadTiro(float pt) {
        return tickCount - tiroEn + pt;
    }

    @Nullable
    private CuartelBlockEntity cuartel() {
        return casa != null && level().isLoaded(casa) && level().getBlockEntity(casa) instanceof CuartelBlockEntity c ? c : null;
    }

    private int orden() {
        CuartelBlockEntity c = cuartel();
        return quedan >= 0 ? CuartelBlockEntity.SEGUIR : c == null ? CuartelBlockEntity.GUARDIA : c.getOrden();
    }

    // ------------------------------------------------------------------ lo que hace

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Repararse());
        goalSelector.addGoal(2, new Disparar());
        goalSelector.addGoal(3, new Patrullar());
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Player.class, SoldadoEntity.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, true, false,
                e -> e instanceof Enemy && !(e instanceof NeutralMob n && !n.isAngry()) && e.distanceToSqr(centro()) < 32 * 32));
    }

    /** El centro de la zona que defiende: así no se va detrás de un monstruo hasta el fin del mundo. */
    private Vec3 centro() {
        if (orden() == CuartelBlockEntity.SEGUIR || casa == null)
            return position();
        CuartelBlockEntity c = cuartel();
        return c == null || c.getPlan().isEmpty() ? casa.getCenter() : position();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            alzaAntes = alza;
            alza += ((entityData.get(APUNTA) ? 1 : 0) - alza) * 0.3f;
            return;
        }
        ServerLevel server = (ServerLevel) level();
        entityData.set(APUNTA, getTarget() != null && getTarget().isAlive());
        if (quedan >= 0 && --quedan < 0) {
            irse(server);
            return;
        }
        // si le quitan el cuartel (o ya tiene otro soldado en su sitio), se apaga
        if (quedan < 0 && tickCount % 20 == 0 && casa != null && server.isLoaded(casa)) {
            CuartelBlockEntity c = cuartel();
            sinCasa = c == null || !c.esMio(this) ? sinCasa + 1 : 0;
            if (sinCasa > 4)
                irse(server);
        }
        if (getHealth() < getMaxHealth() * 0.35f)
            roto = true;
        else if (getHealth() >= getMaxHealth() * 0.95f)
            roto = false;
        if (getHealth() < getMaxHealth() / 2 && tickCount % 12 == 0)
            server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.4, getZ(), 2, 0.15, 0.2, 0.15, 0.01);
    }

    private void irse(ServerLevel server) {
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1, getZ(), 24, 0.3, 0.7, 0.3, 0.15);
        server.playSound(null, blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.NEUTRAL, 0.5f, 1.8f);
        discard();
    }

    /** Con un lingote de acero se repara a mano. */
    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!s.is(VoltajeItems.LINGOTE_ACERO.get()) || getHealth() >= getMaxHealth())
            return super.mobInteract(p, mano);
        if (!level().isClientSide) {
            heal(15);
            s.consume(1, p);
            playSound(SoundEvents.IRON_GOLEM_REPAIR, 0.8f, 1.2f);
            p.displayClientMessage(Component.literal("Soldado: " + Math.round(getHealth()) + " / " + Math.round(getMaxHealth())), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Los tuyos no le hacen daño sin querer (las balas perdidas, las granadas...). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player p && !p.isCreative() && (dueno == null || p.getUUID().equals(dueno)))
            return false;
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1, getZ(), 30, 0.3, 0.5, 0.3, 0.3);
        }
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    // ------------------------------------------------------------------ guardar y sonidos

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (casa != null)
            tag.putLong("Casa", casa.asLong());
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        tag.putInt("Quedan", quedan);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        casa = tag.contains("Casa") ? BlockPos.of(tag.getLong("Casa")) : null;
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        quedan = tag.contains("Quedan") ? tag.getInt("Quedan") : -1;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.CHAIN_STEP, 0.25f, 0.8f);
    }

    @Override
    public float getVoicePitch() {
        return 1.6f;
    }

    // ------------------------------------------------------------------ objetivos

    /** Dispara desde lejos: se acerca si no lo ve o está lejos, y recula si lo tiene encima. */
    private class Disparar extends Goal {

        private int espera = 0, sinVerlo = 0;

        Disparar() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null && getTarget().isAlive();
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null)
                return;
            getLookControl().setLookAt(t, 40, 40);
            double d = distanceTo(t);
            boolean ve = getSensing().hasLineOfSight(t);
            sinVerlo = ve ? 0 : sinVerlo + 1;
            if (tickCount % 5 == 0) {
                if (!ve || d > ALCANCE * 0.8)
                    getNavigation().moveTo(t, 1.15);
                else if (d < 5) {
                    Vec3 lejos = position().add(position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(4));
                    getNavigation().moveTo(lejos.x, getY(), lejos.z, 1.1);
                } else
                    getNavigation().stop();
            }
            if (sinVerlo > 200)
                setTarget(null);
            if (--espera > 0 || !ve || d > ALCANCE)
                return;
            espera = 9;
            // gira el cuerpo antes de disparar: que no salga la bala por la espalda
            setYBodyRot(getYHeadRot());
            ServerLevel server = (ServerLevel) level();
            Danos.golpear(server, t, 4.5f, dueno);
            Vec3 c = t.getBoundingBox().getCenter();
            server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 3, 0.15, 0.2, 0.15, 0.1);
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_BALA.get(), SoundSource.NEUTRAL, 0.5f, 1.1f + random.nextFloat() * 0.1f);
            entityData.set(TIROS, entityData.get(TIROS) + 1);
        }
    }

    /** Con poca vida vuelve al cuartel, que lo repara. */
    private class Repararse extends Goal {

        Repararse() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            CuartelBlockEntity c = cuartel();
            return roto && c != null && c.puedeReparar();
        }

        @Override
        public void tick() {
            if (casa == null)
                return;
            if (distanceToSqr(casa.getCenter()) > 6)
                getNavigation().moveTo(casa.getX() + 0.5, casa.getY(), casa.getZ() + 0.5, 1.2);
            else
                getNavigation().stop();
        }
    }

    /** Sin enemigos: sigue el plano de patrulla, hace guardia en el cuartel o va con su dueño. */
    private class Patrullar extends Goal {

        private int punto = -1, espera = 0, atascado = 0;

        Patrullar() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() == null;
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            if (espera > 0) {
                espera--;
                return;
            }
            switch (orden()) {
                case CuartelBlockEntity.SEGUIR -> seguir();
                case CuartelBlockEntity.GUARDIA -> guardia();
                default -> patrulla();
            }
        }

        private void seguir() {
            espera = 10;
            Player p = dueno == null ? null : level().getPlayerByUUID(dueno);
            if (p == null || p.isSpectator())
                return;
            double d = distanceToSqr(p);
            if (d > 28 * 28 && p.onGround())
                randomTeleport(p.getX() + random.nextInt(5) - 2, p.getY(), p.getZ() + random.nextInt(5) - 2, false);
            else if (d > 5 * 5)
                getNavigation().moveTo(p, d > 144 ? 1.4 : 1.1);
            else
                getNavigation().stop();
        }

        /** Cada uno en su esquina del cuartel. */
        private void guardia() {
            espera = 20;
            if (casa == null)
                return;
            CuartelBlockEntity c = cuartel();
            int i = c == null ? 0 : Math.max(0, c.numero(SoldadoEntity.this));
            double x = casa.getX() + 0.5 + (i % 2 == 0 ? 2.5 : -2.5), z = casa.getZ() + 0.5 + (i < 2 ? 2.5 : -2.5);
            if (distanceToSqr(x, casa.getY(), z) > 2.5)
                getNavigation().moveTo(x, casa.getY(), z, 1);
            else {
                getNavigation().stop();
                getLookControl().setLookAt(x * 2 - casa.getX() - 0.5, getEyeY(), z * 2 - casa.getZ() - 0.5);
            }
        }

        private void patrulla() {
            CuartelBlockEntity c = cuartel();
            if (casa == null || c == null) {
                espera = 40;
                return;
            }
            List<BlockPos> plan = c.getPlan();
            if (plan.isEmpty()) {
                // sin plano: da paseos alrededor del cuartel
                if (getNavigation().isDone()) {
                    double a = random.nextDouble() * Math.PI * 2, r = 4 + random.nextDouble() * 9;
                    getNavigation().moveTo(casa.getX() + 0.5 + Math.cos(a) * r, casa.getY(), casa.getZ() + 0.5 + Math.sin(a) * r, 0.9);
                    espera = 40 + random.nextInt(60);
                }
                return;
            }
            // se reparten los puntos: cada soldado empieza por uno distinto
            if (punto < 0)
                punto = Math.max(0, c.numero(SoldadoEntity.this)) * plan.size() / CuartelBlockEntity.MAXIMO;
            BlockPos p = plan.get(Math.floorMod(punto, plan.size()));
            if (distanceToSqr(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5) < 5 || atascado > 12) {
                atascado = 0;
                punto = (Math.floorMod(punto, plan.size()) + 1) % plan.size();
                espera = 30 + random.nextInt(30);
                return;
            }
            espera = 10;
            if (getNavigation().isDone()) {
                atascado++;
                getNavigation().moveTo(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 1);
            }
        }
    }
}
