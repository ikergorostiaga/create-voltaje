package com.voltaje.feria.noria;

import org.jetbrains.annotations.Nullable;

import com.voltaje.feria.LogrosFeria;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Una cabina de la noria, con cuatro asientos. Cuelga siempre derecha, y su sitio sale de lo que ha girado la rueda. */
public class CabinaEntity extends Entity {

    private static final EntityDataAccessor<BlockPos> NORIA = SynchedEntityData.defineId(CabinaEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> NUMERO = SynchedEntityData.defineId(CabinaEntity.class, EntityDataSerializers.INT);
    private int huerfana = 0;
    /** El balanceo, para dibujarla. */
    public float balanceo, balanceoAntes;
    private float empuje;

    public CabinaEntity(EntityType<? extends CabinaEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    void poner(BlockPos noria, int numero) {
        entityData.set(NORIA, noria);
        entityData.set(NUMERO, numero);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(NORIA, BlockPos.ZERO);
        b.define(NUMERO, 0);
    }

    public int numero() {
        return entityData.get(NUMERO);
    }

    @Nullable
    public NoriaBlockEntity noria() {
        BlockPos p = entityData.get(NORIA);
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof NoriaBlockEntity e ? e : null;
    }

    @Override
    public void tick() {
        NoriaBlockEntity n = noria();
        if (n == null || n.isRemoved() || numero() >= n.cuantas()) {
            if (!level().isClientSide && ++huerfana > 40)
                discard();
            return;
        }
        huerfana = 0;
        setPos(n.cabina(numero(), n.angulo));
        setYRot(n.frente().toYRot());
        if (level().isClientSide) {
            balanceoAntes = balanceo;
            empuje += -balanceo * 0.02f - empuje * 0.05f + (float) n.giro * 1.2f * (float) Math.sin(tickCount * 0.07 + numero());
            balanceo += empuje;
        } else if (tickCount % 20 == 0 && getY() > n.centro().y + n.radio() - 2.6)
            for (Entity e : getPassengers())
                if (e instanceof ServerPlayer p)
                    LogrosFeria.dar(p, "noria");
    }

    public boolean abajo() {
        NoriaBlockEntity n = noria();
        return n == null || n.abajo(numero());
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mueve) {
        int i = getPassengers().indexOf(e);
        if (i < 0)
            return;
        // dos miran hacia fuera por un lado y dos por el otro
        Direction f = Direction.fromYRot(getYRot()), d = f.getClockWise();
        double lado = i % 2 == 0 ? 0.4 : -0.4, largo = i < 2 ? -0.42 : 0.42;
        mueve.accept(e, getX() + d.getStepX() * lado + f.getStepX() * largo, getY() - 0.02, getZ() + d.getStepZ() * lado + f.getStepZ() * largo);
        if (e instanceof LivingEntity l && !(e instanceof Player)) {
            l.setYRot(getYRot() + (i < 2 ? 0 : 180));
            l.yBodyRot = l.getYRot();
        }
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 4;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (p.isSecondaryUseActive() || p.isPassenger())
            return InteractionResult.PASS;
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        if (!abajo()) {
            p.displayClientMessage(Component.literal("Espera a que pase por abajo").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }
        return p.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity l) {
        NoriaBlockEntity n = noria();
        if (n == null)
            return super.getDismountLocationForPassenger(l);
        Direction d = n.frente();
        return new Vec3(getX() + d.getStepX() * 1.8, n.getBlockPos().getY(), getZ() + d.getStepZ() * 1.8);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        if (noria() == null)
            super.lerpTo(x, y, z, yaw, pitch, pasos);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource d, float n) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1.5);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }
}
