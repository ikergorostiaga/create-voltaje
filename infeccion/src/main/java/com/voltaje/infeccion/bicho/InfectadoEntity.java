package com.voltaje.infeccion.bicho;

import java.util.Optional;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.infeccion.InfeccionRegistro;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Una persona infectada: anda dando tumbos hasta que ve a alguien; entonces pega un grito y echa a correr. Puede tener la cara de un jugador. */
public class InfectadoEntity extends MutadoEntity {

    private static final EntityDataAccessor<Optional<UUID>> JUGADOR = SynchedEntityData.defineId(InfectadoEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> GRITO = SynchedEntityData.defineId(InfectadoEntity.class, EntityDataSerializers.INT);
    public static final int GRITA = 22;
    private int descansa = 0;

    public InfectadoEntity(EntityType<? extends InfectadoEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.ARMOR, 2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(JUGADOR, Optional.empty());
        b.define(GRITO, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.4, false));
    }

    /** Los ticks que le quedan de grito. */
    public int grito() {
        return entityData.get(GRITO);
    }

    @Override
    public void setTarget(LivingEntity t) {
        if (t != null && getTarget() == null && descansa == 0 && !level().isClientSide) {
            entityData.set(GRITO, GRITA);
            descansa = 300;
            playSound(InfeccionRegistro.SON_CHILLIDO.get(), 1.6f, 0.9f + random.nextFloat() * 0.25f);
        }
        super.setTarget(t);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (descansa > 0)
            descansa--;
        if (grito() > 0) {
            entityData.set(GRITO, grito() - 1);
            getNavigation().stop();
            if (getTarget() != null)
                getLookControl().setLookAt(getTarget(), 60, 60);
        }
    }

    // ------------------------------------------------------------------ con la cara de un jugador

    public void ponerJugador(GameProfile p) {
        entityData.set(JUGADOR, Optional.of(p.getId()));
        setCustomName(Component.literal(p.getName() + " mutante"));
        setCustomNameVisible(true);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(40);
        setHealth(40);
    }

    public Optional<UUID> jugador() {
        return entityData.get(JUGADOR);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        jugador().ifPresent(u -> t.putUUID("Jugador", u));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(JUGADOR, t.hasUUID("Jugador") ? Optional.of(t.getUUID("Jugador")) : Optional.empty());
    }

    @Override
    protected void volver(ServerLevel l) {
        // el que fue un jugador ya está vivo en otra parte: deja una recompensa en vez de un aldeano
        if (jugador().isPresent()) {
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, getX(), getY(0.6), getZ(), 24, 0.5, 0.7, 0.5, 0);
            spawnAtLocation(net.minecraft.world.item.Items.GOLDEN_APPLE);
            discard();
        } else
            super.volver(l);
    }

    @Override
    protected int variantes() {
        return 5;
    }

    @Override
    protected float contagia() {
        return 7;
    }

    @Override
    protected EntityType<? extends Entity> sano() {
        return EntityType.VILLAGER;
    }

    @Override
    public Cepa cepa() {
        return Cepa.INFECTADO;
    }
}
