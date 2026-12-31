package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * La manta de las nubes: planea por encima del mar de nubes de Venus. Se amansa con plancton de las nubes, y con una silla se monta y
 * vuela hacia donde se mire, en cualquier mundo con aire. No se cansa, pero en la Tierra vuela más despacio.
 */
public class MantaEntity extends TamableAnimal {

    private static final EntityDataAccessor<Boolean> SILLA = SynchedEntityData.defineId(MantaEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private Vec3 rumbo;
    private int cambia = 0;
    /** Lo que se ve: el aleteo, y lo que se inclina al girar. */
    public float aleteo, aleteoAntes, ladeo, ladeoAntes;
    private float yawAntes;

    public MantaEntity(EntityType<? extends MantaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 3;
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.6).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SILLA, false);
    }

    public boolean silla() {
        return entityData.get(SILLA);
    }

    public void silla(boolean si) {
        entityData.set(SILLA, si);
    }

    // ------------------------------------------------------------------ volar

    @Override
    public void travel(Vec3 mueve) {
        if (!isControlledByLocalInstance())
            return;
        LivingEntity p = getControllingPassenger();
        Vec3 quiere;
        if (p != null) {
            float y = getYRot() + Mth.clamp(Mth.wrapDegrees(p.getYRot() - getYRot()) * 0.14f, -5, 5);
            setRot(y, Mth.lerp(0.15f, getXRot(), Mth.clamp(p.getXRot(), -55, 55)));
            yRotO = getYRot();
            yBodyRot = yHeadRot = getYRot();
            double v = Venus.es(level()) ? 0.95 : 0.6;
            quiere = p.zza > 0 ? Vec3.directionFromRotation(getXRot(), getYRot()).scale(v) : p.zza < 0 ? new Vec3(0, 0.12, 0) : Vec3.directionFromRotation(0, getYRot()).scale(0.12).add(0, -0.03, 0);
        } else if (rumbo != null) {
            Vec3 d = rumbo.subtract(position());
            float y = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
            setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(y - getYRot()) * 0.06f, -2.4f, 2.4f));
            setXRot(Mth.lerp(0.08f, getXRot(), (float) Mth.clamp(-d.y * 3, -25, 25)));
            yBodyRot = yHeadRot = getYRot();
            quiere = Vec3.directionFromRotation(getXRot(), getYRot()).scale(0.24);
        } else
            quiere = Vec3.ZERO;
        setDeltaMovement(getDeltaMovement().lerp(quiere, p != null ? 0.07 : 0.05));
        move(MoverType.SELF, getDeltaMovement());
        calculateEntityAnimation(false);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            aleteoAntes = aleteo;
            ladeoAntes = ladeo;
            double v = position().subtract(xo, yo, zo).length();
            aleteo += 0.10f + (float) Math.min(0.16, v * 0.12) + (getY() > yo + 0.05 ? 0.07f : 0);
            float gira = Mth.wrapDegrees(getYRot() - yawAntes);
            yawAntes = getYRot();
            ladeo += (Mth.clamp(gira * 9, -38, 38) - ladeo) * 0.1f;
            if (v > 0.6 && random.nextInt(2) == 0)
                level().addParticle(ParticleTypes.CLOUD, getX() + random.nextGaussian() * 1.6, getY() + 0.2, getZ() + random.nextGaussian() * 1.6, 0, 0, 0);
            return;
        }
        if (isVehicle()) {
            if (tickCount % 20 == 0 && getControllingPassenger() instanceof ServerPlayer p && !onGround())
                Logro.dar(p, "manta");
            return;
        }
        if (isOrderedToSit() || isNoAi()) {
            rumbo = null;
            setDeltaMovement(getDeltaMovement().scale(0.8));
            return;
        }
        if (--cambia <= 0 || rumbo == null || rumbo.distanceToSqr(position()) < 16 || horizontalCollision)
            pensar();
    }

    /** Adónde va ahora: a dar una vuelta, o cerca de su dueño si está mansa. */
    private void pensar() {
        cambia = 120 + random.nextInt(200);
        LivingEntity amo = getOwner();
        double a = random.nextDouble() * Math.PI * 2, r = 18 + random.nextDouble() * 26;
        Vec3 c = amo != null && amo.level() == level() ? amo.position().add(0, 7, 0) : position();
        double y = c.y + random.nextGaussian() * 4;
        if (Venus.es(level()) && amo == null)
            y = Mth.clamp(y, Venus.CIMA + 4, Venus.CIUDAD - 8);
        else
            y = Math.max(y, level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(c.x), Mth.floor(c.z)) + 4);
        rumbo = new Vec3(c.x + Math.cos(a) * r * (amo != null ? 0.5 : 1), y, c.z + Math.sin(a) * r * (amo != null ? 0.5 : 1));
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean suelo, BlockState st, BlockPos pos) {
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    // ------------------------------------------------------------------ amansar, ensillar y montar

    @Override
    public boolean isFood(ItemStack s) {
        return s.is(EspacioItems.PLANCTON.get());
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        boolean cliente = level().isClientSide;
        if (isFood(s) && (!isTame() || getHealth() < getMaxHealth())) {
            if (!cliente) {
                s.consume(1, p);
                playSound(SoundEvents.GENERIC_EAT, 0.8f, 0.7f);
                heal(8);
                if (!isTame()) {
                    if (random.nextInt(3) == 0) {
                        tame(p);
                        level().broadcastEntityEvent(this, (byte) 7);
                    } else
                        level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!isTame() || !isOwnedBy(p))
            return super.mobInteract(p, mano);
        if (s.is(Items.SADDLE) && !silla()) {
            if (!cliente) {
                silla(true);
                s.consume(1, p);
                playSound(SoundEvents.HORSE_SADDLE, 1, 1);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive()) {
            if (!cliente) {
                setOrderedToSit(!isOrderedToSit());
                p.displayClientMessage(Component.literal(isOrderedToSit() ? "Se queda quieta aquí" : "Vuelve a volar por ahí").withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!silla()) {
            if (!cliente)
                p.displayClientMessage(Component.literal("Ponle una silla para montarla").withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.sidedSuccess(cliente);
        }
        if (getPassengers().size() < 2) {
            if (!cliente) {
                setOrderedToSit(false);
                p.startRiding(this);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return silla() && getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        return new Vec3(0, 0.74, getPassengers().indexOf(e) <= 0 ? 0.25 : -0.65).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otro) {
        return null;
    }

    @Override
    public boolean canMate(net.minecraft.world.entity.animal.Animal otro) {
        return false;
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (silla())
            spawnAtLocation(Items.SADDLE);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return !isTame() && d > 140 * 140;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Silla", silla());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        silla(tag.getBoolean("Silla"));
        setNoGravity(true);
    }

    public float ladeo(float pt) {
        return Mth.lerp(pt, ladeoAntes, ladeo);
    }

    public float aleteo(float pt) {
        return Mth.lerp(pt, aleteoAntes, aleteo);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EspacioRegistro.SON_MANTA.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 1.6f;
    }
}
