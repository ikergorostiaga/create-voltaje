package com.voltaje.vehiculo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.accion.Acelerable;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Patinete eléctrico: clic derecho para subirse, W/S para acelerar y frenar, A/D o el ratón para girar.
 * Gasta energía mientras anda. Golpéalo (o agachado + clic derecho) para recogerlo con su energía.
 */
public class PatineteEntity extends Entity implements Acelerable {

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(PatineteEntity.class, EntityDataSerializers.INT);
    private float velocidad = 0;
    private double xAntes, zAntes;
    private int sonidoTimer = 0;
    /** Para dibujarlo: cuánto han girado las ruedas (en radianes) y hacia dónde está torcido el manillar (en grados). */
    private float ruedas = 0, ruedasAntes = 0, direccion = 0, direccionAntes = 0, yawAntes = 0;

    public PatineteEntity(EntityType<? extends PatineteEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ENERGIA, 0);
    }

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Math.max(0, Math.min(VoltajeConfig.get(VoltajeConfig.PATINETE_CAPACIDAD), fe)));
    }

    public float getVelocidad() {
        return velocidad;
    }

    public float getGiroRuedas(float pt) {
        return Mth.lerp(pt, ruedasAntes, ruedas);
    }

    public float getDireccion(float pt) {
        return Mth.lerp(pt, direccionAntes, direccion);
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public float maxUpStep() {
        return 1.0f;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        // de pie encima de la tabla y un poco atrás. El juego baja a los que van montados hasta la cadera, como si fueran
        // sentados: aquí se vuelve a subir lo mismo para que no metan las piernas en el suelo
        return new Vec3(0, 0.29, -0.14).yRot(-getYRot() * Mth.DEG_TO_RAD).add(entity.getVehicleAttachmentPoint(this));
    }

    @Override
    protected void positionRider(Entity pasajero, MoveFunction mover) {
        super.positionRider(pasajero, mover);
        if (pasajero instanceof LivingEntity e) {
            // el cuerpo mira hacia el manillar y no mueve las piernas como si andara
            e.setYBodyRot(getYRot());
            e.walkAnimation.setSpeed(0);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide)
                recoger(player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isVehicle())
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            player.setYRot(getYRot());
            player.startRiding(this);
            if (getEnergia() <= 0)
                player.displayClientMessage(Component.literal("El patinete no tiene batería: cárgalo en un cargador").withStyle(ChatFormatting.RED), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source))
            return false;
        if (!level().isClientSide && source.getEntity() instanceof Player p)
            recoger(p);
        return true;
    }

    /** Se convierte otra vez en objeto (con la energía que le quede). */
    private void recoger(Player player) {
        if (isRemoved())
            return;
        ejectPassengers();
        ItemStack s = new ItemStack(VoltajeItems.PATINETE.get());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        if (!player.getInventory().add(s))
            spawnAtLocation(s);
        discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance()) {
            conducir();
        } else if (!level().isClientSide && !isVehicle()) {
            // Sin nadie encima: frena y cae
            velocidad *= 0.8f;
            mover(0, 0);
        }
        double dx = getX() - xAntes, dz = getZ() - zAntes;
        xAntes = getX();
        zAntes = getZ();
        if (level().isClientSide) {
            float yaw = getYRot() * Mth.DEG_TO_RAD, giro = Mth.wrapDegrees(getYRot() - yawAntes);
            yawAntes = getYRot();
            ruedasAntes = ruedas;
            direccionAntes = direccion;
            if (tickCount > 2 && dx * dx + dz * dz < 16)
                ruedas += (float) (-Mth.sin(yaw) * dx + Mth.cos(yaw) * dz) / (3 / 16f);
            direccion += (Mth.clamp(giro * 5, -35, 35) - direccion) * 0.35f;
        } else {
            // La energía se gasta en el servidor según lo que se ha movido de verdad
            if (isVehicle() && dx * dx + dz * dz > 0.0004) {
                setEnergia(getEnergia() - VoltajeConfig.get(VoltajeConfig.PATINETE_FE_POR_TICK));
                if (++sonidoTimer >= 20) {
                    sonidoTimer = 0;
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.MINECART_INSIDE, SoundSource.NEUTRAL, 0.08f, 2f);
                }
            }
        }
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        float adelante = piloto.zza, lado = piloto.xxa;
        float max = (float) VoltajeConfig.get(VoltajeConfig.PATINETE_VELOCIDAD);
        if (getEnergia() <= 0)
            adelante = 0;
        if (adelante > 0)
            // si una pista de aceleración lo ha lanzado, va perdiendo el impulso poco a poco
            velocidad = velocidad > max ? Math.max(max, velocidad * 0.985f) : Math.min(max, velocidad + 0.025f);
        else if (adelante < 0)
            velocidad = Math.max(-max * 0.3f, velocidad - 0.04f);
        else
            velocidad *= 0.92f;
        if (Math.abs(velocidad) < 0.003f)
            velocidad = 0;
        // Gira hacia donde mira el jugador, y con A/D un poco más
        float giro = Mth.wrapDegrees(piloto.getYRot() - getYRot());
        setYRot(getYRot() + Mth.clamp(giro, -8f, 8f) - lado * 3f);
        mover(-Mth.sin(getYRot() * Mth.DEG_TO_RAD) * velocidad, Mth.cos(getYRot() * Mth.DEG_TO_RAD) * velocidad);
    }

    @Override
    public void acelerar(double x, double z) {
        velocidad = Acelerable.empujada(velocidad, getYRot() * Mth.DEG_TO_RAD, x, z);
    }

    private void mover(double vx, double vz) {
        double vy = onGround() ? -0.04 : Math.max(-2.0, getDeltaMovement().y - 0.08);
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision)
            velocidad *= 0.5f;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setEnergia(tag.getInt("Energia"));
    }
}
