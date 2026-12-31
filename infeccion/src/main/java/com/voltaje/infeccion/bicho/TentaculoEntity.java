package com.voltaje.infeccion.bicho;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un tentáculo que sale del suelo debajo de alguien: primero tiembla la tierra, luego sale de golpe, da un latigazo y se vuelve a meter. */
public class TentaculoEntity extends Entity {

    /** Los ticks de aviso, lo que dura fuera y lo que tarda en meterse. */
    public static final int AVISO = 18, FUERA = 60, METE = 12;
    private static final EntityDataAccessor<Float> TALLA = SynchedEntityData.defineId(TentaculoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> RETRASO = SynchedEntityData.defineId(TentaculoEntity.class, EntityDataSerializers.INT);
    @Nullable
    private UUID dueno;

    public TentaculoEntity(EntityType<? extends TentaculoEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void sacar(ServerLevel l, @Nullable LivingEntity de, Vec3 p, float talla, int retraso) {
        TentaculoEntity t = new TentaculoEntity(InfeccionRegistro.TENTACULO.get(), l);
        t.dueno = de == null ? null : de.getUUID();
        t.entityData.set(TALLA, talla);
        t.entityData.set(RETRASO, retraso);
        t.moveTo(p.x, p.y, p.z, l.random.nextFloat() * 360, 0);
        l.addFreshEntity(t);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(TALLA, 1f);
        b.define(RETRASO, 0);
    }

    public float talla() {
        return entityData.get(TALLA);
    }

    /** Lo que asoma: de 0 (dentro) a 1. */
    public float fuera(float pt) {
        float t = tickCount - entityData.get(RETRASO) + pt - AVISO;
        return t < 0 ? 0 : t < 5 ? t / 5 : t < FUERA ? 1 : Math.max(0, 1 - (t - FUERA) / METE);
    }

    @Override
    public void tick() {
        super.tick();
        int t = tickCount - entityData.get(RETRASO);
        if (level().isClientSide) {
            if (t > 0 && t < AVISO + 4) {
                var st = level().getBlockState(blockPosition().below());
                if (st.isAir())
                    st = InfeccionBlocks.BIOMASA.getDefaultState();
                for (int i = 0; i < 4; i++)
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), getX() + random.nextGaussian() * 0.6 * talla(), getY() + 0.1, getZ() + random.nextGaussian() * 0.6 * talla(), 0, 0.25, 0);
            }
            return;
        }
        ServerLevel l = (ServerLevel) level();
        if (t == AVISO) {
            playSound(InfeccionRegistro.SON_TENTACULO.get(), 1.4f, 0.8f + random.nextFloat() * 0.4f);
            dar(l, 1.1 * talla(), 9, 0.9);
        }
        if (t == AVISO + 26)
            dar(l, 2.2 * talla(), 6, 0.35);
        if (t > AVISO + FUERA + METE)
            discard();
    }

    private void dar(ServerLevel l, double radio, float dano, double sube) {
        Entity de = dueno == null ? null : l.getEntity(dueno);
        LivingEntity quien = de instanceof LivingEntity v ? v : null;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radio, 1.5 * talla(), radio), v -> v.isAlive() && !(v instanceof Mutado)))
            if (v.hurt(quien != null ? damageSources().mobAttack(quien) : damageSources().generic(), dano)) {
                Vec3 k = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                v.push(k.x * 0.5, sube, k.z * 0.5);
                v.hurtMarked = true;
                Contagio.sumar(v, 4);
            }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource d, float n) {
        return false;
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2, 4, 2);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        entityData.set(TALLA, t.contains("Talla") ? t.getFloat("Talla") : 1);
        entityData.set(RETRASO, t.getInt("Retraso"));
        tickCount = t.getInt("Ticks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        t.putFloat("Talla", talla());
        t.putInt("Retraso", entityData.get(RETRASO));
        t.putInt("Ticks", tickCount);
    }
}
