package com.voltaje.cocina.sala;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El sitio de una silla (invisible). Desaparece cuando se levantan o si se rompe la silla. */
public class AsientoEntity extends Entity {

    public AsientoEntity(EntityType<? extends AsientoEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (getPassengers().isEmpty() || !(level().getBlockState(blockPosition()).getBlock() instanceof SillaBlock)))
            discard();
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        if (e instanceof LivingEntity v)
            v.setYBodyRot(getYRot());
        cuello(e);
    }

    @Override
    public void onPassengerTurned(Entity e) {
        cuello(e);
    }

    private void cuello(Entity e) {
        float gira = Mth.wrapDegrees(e.getYRot() - getYRot()), vale = Mth.clamp(gira, -100, 100);
        if (vale == gira)
            return;
        e.yRotO += vale - gira;
        e.setYRot(e.getYRot() + vale - gira);
        e.setYHeadRot(e.getYRot());
    }

    /** Se levanta hacia un lado, que delante está la mesa. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        Direction d = Direction.fromYRot(getYRot());
        BlockPos p = blockPosition();
        for (Direction lado : new Direction[] { d.getOpposite(), d.getClockWise(), d.getCounterClockWise(), d }) {
            Vec3 v = Vec3.atBottomCenterOf(p.relative(lado));
            if (level().noCollision(e, e.getDimensions(e.getPose()).makeBoundingBox(v)))
                return v;
        }
        return Vec3.atBottomCenterOf(p.above());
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
    protected void readAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }
}
