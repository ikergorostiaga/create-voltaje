package com.voltaje.dron;

import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * Dron de transporte: sale de una plataforma emisora con una carga, sube, vuela hasta la plataforma receptora,
 * baja, deja la carga y vuelve a casa, donde desaparece. Atraviesa los bloques (vuela por encima de todo).
 */
public class DronEntity extends Entity {

    private static final EntityDataAccessor<ItemStack> CARGA = SynchedEntityData.defineId(DronEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final int VIDA_MAXIMA = 20 * 60 * 5;

    private BlockPos casa = BlockPos.ZERO, destino = BlockPos.ZERO;
    /** 0 = ida, 1 = vuelta. */
    private int fase = 0;
    /** Tramo del viaje: 0 subir, 1 volar, 2 bajar. */
    private int etapa = 0;
    private int edad = 0;

    public DronEntity(EntityType<? extends DronEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static DronEntity crear(Level level, BlockPos casa, BlockPos destino, ItemStack carga) {
        DronEntity d = new DronEntity(DronRegistro.DRON.get(), level);
        d.casa = casa.immutable();
        d.destino = destino.immutable();
        d.setCarga(carga);
        d.setPos(casa.getX() + 0.5, casa.getY() + 0.45, casa.getZ() + 0.5);
        return d;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CARGA, ItemStack.EMPTY);
    }

    public ItemStack getCarga() {
        return entityData.get(CARGA);
    }

    private void setCarga(ItemStack s) {
        entityData.set(CARGA, s.copy());
    }

    private double crucero() {
        return Math.max(casa.getY(), destino.getY()) + 5.5;
    }

    /** Punto al que va ahora. */
    private Vec3 objetivo() {
        BlockPos desde = fase == 0 ? casa : destino, hasta = fase == 0 ? destino : casa;
        return switch (etapa) {
            case 0 -> new Vec3(desde.getX() + 0.5, crucero(), desde.getZ() + 0.5);
            case 1 -> new Vec3(hasta.getX() + 0.5, crucero(), hasta.getZ() + 0.5);
            default -> new Vec3(hasta.getX() + 0.5, hasta.getY() + 0.45, hasta.getZ() + 0.5);
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount % 3 == 0)
                level().addParticle(ParticleTypes.SMOKE, getX(), getY() - 0.05, getZ(), 0, -0.02, 0);
            return;
        }
        if (++edad > VIDA_MAXIMA) {
            soltarCarga();
            discard();
            return;
        }
        double v = VoltajeConfig.get(VoltajeConfig.DRON_VELOCIDAD);
        // Más despacio al despegar y al aterrizar
        if (etapa != 1)
            v = Math.min(v, 0.25);
        Vec3 aqui = position(), meta = objetivo();
        Vec3 d = meta.subtract(aqui);
        double dist = d.length();
        if (dist <= v) {
            setPos(meta.x, meta.y, meta.z);
            setDeltaMovement(Vec3.ZERO);
            llegarAEtapa();
            return;
        }
        Vec3 paso = d.scale(v / dist);
        setDeltaMovement(paso);
        setPos(aqui.x + paso.x, aqui.y + paso.y, aqui.z + paso.z);
        if (paso.horizontalDistanceSqr() > 1e-4)
            setYRot((float) (Math.atan2(-paso.x, paso.z) * 180.0 / Math.PI));
        if (tickCount % 40 == 0)
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEE_LOOP, SoundSource.NEUTRAL, 0.35f, 1.8f);
    }

    private void llegarAEtapa() {
        if (etapa < 2) {
            etapa++;
            return;
        }
        if (fase == 0) {
            // Ha llegado a la receptora: deja la carga
            ItemStack resto = getCarga();
            if (level().getBlockEntity(destino) instanceof PlataformaDronesBlockEntity p && !p.esEmisora())
                resto = p.recibir(resto);
            setCarga(resto);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.5f, 0.8f);
            fase = 1;
            etapa = 0;
        } else {
            // De vuelta en casa
            ItemStack resto = getCarga();
            if (level().getBlockEntity(casa) instanceof PlataformaDronesBlockEntity p) {
                resto = p.devolver(resto);
                p.dronVuelto();
            }
            setCarga(resto);
            soltarCarga();
            discard();
        }
    }

    private void soltarCarga() {
        ItemStack c = getCarga();
        if (!c.isEmpty() && level() instanceof ServerLevel)
            Block.popResource(level(), blockPosition(), c);
        setCarga(ItemStack.EMPTY);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        casa = NbtUtils.readBlockPos(tag, "Casa").orElse(BlockPos.ZERO);
        destino = NbtUtils.readBlockPos(tag, "Destino").orElse(BlockPos.ZERO);
        fase = tag.getInt("Fase");
        etapa = tag.getInt("Etapa");
        edad = tag.getInt("Edad");
        setCarga(ItemStack.parseOptional(registryAccess(), tag.getCompound("Carga")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("Casa", NbtUtils.writeBlockPos(casa));
        tag.put("Destino", NbtUtils.writeBlockPos(destino));
        tag.putInt("Fase", fase);
        tag.putInt("Etapa", etapa);
        tag.putInt("Edad", edad);
        tag.put("Carga", getCarga().saveOptional(registryAccess()));
    }
}
