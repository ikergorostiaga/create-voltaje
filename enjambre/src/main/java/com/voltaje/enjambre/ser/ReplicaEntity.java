package com.voltaje.enjambre.ser;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Un cuerpo de nanites que no es de ningún jugador: sale en las escenas de ayuda. */
public class ReplicaEntity extends PathfinderMob {

    private static final EntityDataAccessor<CompoundTag> COMO = SynchedEntityData.defineId(ReplicaEntity.class, EntityDataSerializers.COMPOUND_TAG);

    /** El cuerpo que se dibuja. En las escenas se cambia a mano. */
    public final Cuerpo cuerpo = new Cuerpo();

    public ReplicaEntity(EntityType<? extends ReplicaEntity> t, Level l) {
        super(t, l);
        setPersistenceRequired();
        cuerpo.ser = Cuerpo.ALIEN;
        cuerpo.masa = 100;
    }

    public static AttributeSupplier.Builder atributos() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(COMO, new CompoundTag());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> k) {
        super.onSyncedDataUpdated(k);
        if (COMO.equals(k) && level().isClientSide && entityData.get(COMO).contains("Ser"))
            cuerpo.leer(entityData.get(COMO));
    }

    /** Lo que se ve de él, a los que le ven. */
    public void avisar() {
        entityData.set(COMO, cuerpo.guardar(true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            com.voltaje.enjambre.client.EnjambreCliente.mover(this, cuerpo);
            com.voltaje.enjambre.client.EfectosCliente.tickEscena(this);
            com.voltaje.enjambre.client.Disfraz.tick(this, cuerpo);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.put("Cuerpo", cuerpo.guardar(true));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Cuerpo")) {
            CompoundTag c = cuerpo.guardar(true);
            c.merge(t.getCompound("Cuerpo"));
            cuerpo.leer(c);
            avisar();
        }
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        return s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(s, n);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
