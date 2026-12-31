package com.voltaje.infeccion.bicho;

import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El trepador: corre a cuatro patas, sube por las paredes y salta a la cara. Se queda agarrado a la cabeza hasta que te agachas o lo matan. */
public class TrepadorEntity extends MutadoEntity {

    private static final EntityDataAccessor<Boolean> TREPA = SynchedEntityData.defineId(TrepadorEntity.class, EntityDataSerializers.BOOLEAN);
    private int agarrado = 0, espera = 0;

    public TrepadorEntity(EntityType<? extends TrepadorEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0.31).add(Attributes.FOLLOW_RANGE, 30).add(Attributes.SAFE_FALL_DISTANCE, 12);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(TREPA, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.55f));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
    }

    @Override
    protected PathNavigation createNavigation(Level l) {
        return new WallClimberNavigation(this, l);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide)
            entityData.set(TREPA, horizontalCollision);
    }

    @Override
    public boolean onClimbable() {
        return trepa();
    }

    public boolean trepa() {
        return entityData.get(TREPA);
    }

    @Override
    public void makeStuckInBlock(BlockState st, Vec3 v) {
        if (!st.is(Blocks.COBWEB))
            super.makeStuckInBlock(st, v);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        // si no lleva casco, se le sube a la cabeza
        if (e instanceof Player p && espera == 0 && p.getPassengers().isEmpty() && !p.isPassenger() && random.nextInt(2) == 0 && startRiding(p, true)) {
            agarrado = 100;
            espera = 200;
            playSound(InfeccionRegistro.SON_CHILLIDO.get(), 1.3f, 1.5f);
            avisar(p);
            if (p instanceof ServerPlayer s)
                s.displayClientMessage(net.minecraft.network.chat.Component.literal("¡Agáchate para quitártelo de encima!").withStyle(net.minecraft.ChatFormatting.RED), true);
        }
        return super.doHurtTarget(e);
    }

    /** El juego no le cuenta a un jugador quién lleva encima: hay que decírselo. */
    private static void avisar(Entity p) {
        if (p instanceof ServerPlayer s && s.connection != null)
            s.connection.send(new ClientboundSetPassengersPacket(s));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (espera > 0)
            espera--;
        if (getVehicle() instanceof Player p) {
            if (tickCount % 12 == 0) {
                p.hurt(damageSources().mobAttack(this), 1.5f);
                Contagio.sumar(p, 1.2f);
            }
            if (--agarrado <= 0 || p.isShiftKeyDown() || p.isInWater())
                soltar(p);
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        if (getVehicle() instanceof Player p) {
            setYRot(p.getYRot());
            yBodyRot = yHeadRot = p.getYHeadRot();
        }
    }

    private void soltar(Player p) {
        stopRiding();
        avisar(p);
        Vec3 d = Vec3.directionFromRotation(0, p.getYRot()).scale(0.7);
        setDeltaMovement(d.x, 0.35, d.z);
        hurtMarked = true;
        playSound(SoundEvents.SLIME_ATTACK, 1, 1.3f);
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource d) {
        Entity v = getVehicle();
        super.die(d);
        if (v != null) {
            stopRiding();
            avisar(v);
        }
    }

    @Override
    protected float contagia() {
        return 5;
    }

    @Override
    protected EntityType<? extends Entity> sano() {
        return EntityType.VILLAGER;
    }

    @Override
    public Cepa cepa() {
        return Cepa.TREPADOR;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected void playStepSound(BlockPos p, BlockState st) {
        playSound(SoundEvents.SPIDER_STEP, 0.15f, 1.2f);
    }
}
