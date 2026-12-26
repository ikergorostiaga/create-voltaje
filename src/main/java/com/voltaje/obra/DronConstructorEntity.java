package com.voltaje.obra;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Optional;

import com.voltaje.dron.DronRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Dron constructor: sale de una esquina de la Base constructora con un montón de bloques, los va poniendo uno a uno con un rayo y
 * vuelve a por más. Vuela por encima de todo y atraviesa los bloques. No se guarda: si se cierra el mundo, la base saca otro.
 */
public class DronConstructorEntity extends Entity {

    private static final EntityDataAccessor<ItemStack> CARGA = SynchedEntityData.defineId(DronConstructorEntity.class, EntityDataSerializers.ITEM_STACK);
    /** El bloque que está poniendo (hacia él va el rayo). */
    private static final EntityDataAccessor<Optional<BlockPos>> RAYO = SynchedEntityData.defineId(DronConstructorEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    /** Si está quitando bloques en vez de poniéndolos: el rayo es naranja. */
    private static final EntityDataAccessor<Boolean> QUITA = SynchedEntityData.defineId(DronConstructorEntity.class, EntityDataSerializers.BOOLEAN);

    private BlockPos base = BlockPos.ZERO;
    private int numero = 0, espera = 0, pausa = 4;
    private double velocidad = 0.6;
    private final ArrayDeque<Integer> lote = new ArrayDeque<>();

    public DronConstructorEntity(EntityType<? extends DronConstructorEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** La esquina del techo de la base donde duerme cada dron. */
    public static Vec3 nido(BlockPos base, int numero) {
        return new Vec3(base.getX() + (numero % 2 == 0 ? 0.25 : 0.75), base.getY() + 1.0, base.getZ() + (numero / 2 == 0 ? 0.25 : 0.75));
    }

    static DronConstructorEntity crear(Level level, BlockPos base, int numero, Collection<Integer> lote, ItemStack carga, boolean quita, int mejoras) {
        DronConstructorEntity d = new DronConstructorEntity(DronRegistro.DRON_CONSTRUCTOR.get(), level);
        d.base = base.immutable();
        d.numero = numero;
        d.lote.addAll(lote);
        d.velocidad = 0.6 + 0.12 * mejoras;
        d.pausa = Math.max(1, 4 - mejoras);
        d.entityData.set(CARGA, carga.copyWithCount(1));
        d.entityData.set(QUITA, quita);
        Vec3 n = nido(base, numero);
        d.setPos(n.x, n.y, n.z);
        return d;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(CARGA, ItemStack.EMPTY);
        b.define(RAYO, Optional.empty());
        b.define(QUITA, false);
    }

    Collection<Integer> pendientes() {
        return lote;
    }

    /** Para las escenas de Ponder: lo que lleva y a dónde apunta el rayo. */
    public void ensenar(ItemStack carga, @org.jetbrains.annotations.Nullable BlockPos rayo) {
        entityData.set(CARGA, carga);
        entityData.set(RAYO, Optional.ofNullable(rayo));
    }

    public ItemStack carga() {
        return entityData.get(CARGA);
    }

    public Optional<BlockPos> rayo() {
        return entityData.get(RAYO);
    }

    public boolean quita() {
        return entityData.get(QUITA);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            rayo().ifPresent(p -> {
                if (random.nextInt(2) == 0)
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + random.nextDouble(), p.getY() + random.nextDouble(), p.getZ() + random.nextDouble(), 0, 0.05, 0);
            });
            return;
        }
        if (!level().isLoaded(base) || !(level().getBlockEntity(base) instanceof ConstructoraBlockEntity c) || tickCount > 20 * 120) {
            if (level().isLoaded(base) && level().getBlockEntity(base) instanceof ConstructoraBlockEntity c)
                c.vuelto(numero, lote);
            discard();
            return;
        }
        if (!c.enMarcha() && !lote.isEmpty()) {
            c.soltar(lote);
            lote.clear();
        }
        if (tickCount % 50 == 1)
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEE_LOOP, SoundSource.BLOCKS, 0.18f, 1.9f);
        Vec3 meta;
        boolean trabaja = !lote.isEmpty();
        if (trabaja) {
            // se pone encima, y cada uno un poco a su lado para no estorbarse
            BlockPos p = c.donde(lote.peek());
            double a = numero * Math.PI / 2 + Math.PI / 4;
            meta = new Vec3(p.getX() + 0.5 + Math.cos(a) * 0.9, p.getY() + 2.3, p.getZ() + 0.5 + Math.sin(a) * 0.9);
        } else {
            meta = nido(base, numero);
            // primero por encima de la base y luego baja derecho
            if (meta.subtract(position()).horizontalDistanceSqr() > 0.4)
                meta = meta.add(0, 2.5, 0);
        }
        Vec3 d = meta.subtract(position());
        double dist = d.length();
        double v = Math.min(velocidad, 0.08 + dist * 0.28);
        Vec3 paso = getDeltaMovement().scale(0.55).add(dist < 1e-3 ? Vec3.ZERO : d.scale(v / dist * 0.45));
        if (dist < 0.25 && !trabaja)
            paso = d;
        setDeltaMovement(paso);
        setPos(getX() + paso.x, getY() + paso.y, getZ() + paso.z);
        if (paso.horizontalDistanceSqr() > 1e-3)
            setYRot((float) (Math.atan2(-paso.x, paso.z) * 180 / Math.PI));
        if (trabaja) {
            if (dist < 0.9 && ++espera >= pausa) {
                espera = 0;
                int i = lote.poll();
                ItemStack puesto = c.trabajar(i);
                entityData.set(RAYO, Optional.of(c.donde(i)));
                if (!puesto.isEmpty())
                    entityData.set(CARGA, puesto.copyWithCount(1));
            }
        } else {
            entityData.set(RAYO, Optional.empty());
            if (!quita())
                entityData.set(CARGA, ItemStack.EMPTY);
            if (position().distanceToSqr(nido(base, numero)) < 0.02) {
                c.vuelto(numero, lote);
                discard();
            }
        }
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
        return d < 96 * 96;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
