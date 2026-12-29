package com.voltaje.defensa.mar;

import org.jetbrains.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.entity.PartEntity;

/** Un trozo del casco de un barco: los barcos son largos y su caja solo coge el centro, así que la proa y la popa van aparte. */
public class Trozo<T extends Entity> extends PartEntity<T> {

    private final EntityDimensions medida;
    private final double y, z;

    public Trozo(T barco, double ancho, double alto, double y, double z) {
        super(barco);
        medida = EntityDimensions.scalable((float) ancho, (float) alto);
        this.y = y;
        this.z = z;
        refreshDimensions();
    }

    /** Lo pone en su sitio según hacia dónde mira el barco. */
    public void colocar() {
        Entity b = getParent();
        Vec3 p = b.position().add(new Vec3(0, y, z).yRot(-b.getYRot() * Mth.DEG_TO_RAD));
        xo = xOld = getX();
        yo = yOld = getY();
        zo = zOld = getZ();
        setPos(p);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean isPickable() {
        return getParent().isAlive();
    }

    @Override
    @Nullable
    public net.minecraft.world.item.ItemStack getPickResult() {
        return getParent().getPickResult();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !isInvulnerableTo(source) && getParent().hurt(source, amount);
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        return getParent().interact(p, mano);
    }

    @Override
    public boolean is(Entity e) {
        return this == e || getParent() == e;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return medida;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
