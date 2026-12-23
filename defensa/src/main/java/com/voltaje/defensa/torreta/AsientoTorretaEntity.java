package com.voltaje.defensa.torreta;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El asiento (invisible) de la torreta tripulada. Desaparece cuando el jugador se baja o se rompe la torreta. */
public class AsientoTorretaEntity extends Entity {

    public AsientoTorretaEntity(EntityType<? extends AsientoTorretaEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (getPassengers().isEmpty() || !(level().getBlockEntity(blockPosition()) instanceof TripuladaBlockEntity)))
            discard();
    }

    /** El cuerpo gira con la torreta, no solo la cabeza. */
    @Override
    protected void positionRider(Entity pasajero, MoveFunction mover) {
        super.positionRider(pasajero, mover);
        if (pasajero instanceof LivingEntity e)
            e.setYBodyRot(e.getYHeadRot());
    }

    /** Se baja encima de la torreta. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity pasajero) {
        return new Vec3(getX(), Math.floor(getY()) + 0.7, getZ());
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
