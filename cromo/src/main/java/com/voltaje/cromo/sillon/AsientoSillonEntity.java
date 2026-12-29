package com.voltaje.cromo.sillon;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Donde se tumba el paciente (invisible). Desaparece cuando se levanta o si se rompe el sillón. */
public class AsientoSillonEntity extends Entity {

    private static final EntityDataAccessor<BlockPos> SILLON = SynchedEntityData.defineId(AsientoSillonEntity.class, EntityDataSerializers.BLOCK_POS);

    public AsientoSillonEntity(EntityType<? extends AsientoSillonEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SILLON, BlockPos.ZERO);
    }

    public void en(BlockPos sillon) {
        entityData.set(SILLON, sillon);
    }

    @Nullable
    public SillonBlockEntity sillon() {
        BlockPos p = entityData.get(SILLON);
        return (level().isClientSide || level().isLoaded(p)) && level().getBlockEntity(p) instanceof SillonBlockEntity s ? s : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (getPassengers().isEmpty() || sillon() == null))
            discard();
    }

    /** No va sentado, sino tumbado: la postura la pone PacienteCliente. */
    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    /** El cuerpo va con el sillón; la cabeza, hasta donde da el cuello. */
    @Override
    protected void positionRider(Entity pasajero, MoveFunction mover) {
        super.positionRider(pasajero, mover);
        if (pasajero instanceof LivingEntity e)
            e.setYBodyRot(getYRot());
        cuello(pasajero);
    }

    @Override
    public void onPassengerTurned(Entity pasajero) {
        cuello(pasajero);
    }

    private void cuello(Entity e) {
        float gira = Mth.wrapDegrees(e.getYRot() - getYRot()), vale = Mth.clamp(gira, -70, 70);
        e.yRotO += vale - gira;
        e.setYRot(e.getYRot() + vale - gira);
        e.setYHeadRot(e.getYRot());
    }

    /** Se baja por un lado. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity pasajero) {
        Direction d = Direction.fromYRot(getYRot());
        for (Direction lado : new Direction[] { d.getClockWise(), d.getCounterClockWise(), d }) {
            Vec3 v = position().add(lado.getStepX() * 1.1, 0, lado.getStepZ() * 1.1);
            Vec3 aqui = new Vec3(v.x, Math.floor(getY()), v.z);
            if (level().noCollision(pasajero, pasajero.getDimensions(pasajero.getPose()).makeBoundingBox(aqui)))
                return aqui;
        }
        return new Vec3(getX(), Math.floor(getY()) + 1.01, getZ());
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
