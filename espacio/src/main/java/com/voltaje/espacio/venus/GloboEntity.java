package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El globo: una cesta con un quemador eléctrico. En Venus el aire es tan espeso que sube solo hasta dejar atrás las nubes, así que es la
 * forma de volver a la ciudad; en la Tierra también vuela, pero gastando siempre. Donde no hay aire no hay nada que lo levante. Lo mueve el
 * juego del que lo lleva, y la batería la lleva el servidor.
 */
public class GloboEntity extends Entity implements IEnergyStorage {

    public static final int CAPACIDAD = 500_000, GASTO = 60;
    /** En Venus flota solo hasta aquí. */
    public static final double FLOTA = Venus.CIUDAD - 14;
    private static final double RAPIDEZ = 0.38, SUBE = 0.42, BAJA = 0.34;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(GloboEntity.class, EntityDataSerializers.INT);

    private double vx, vy, vz, xAntes, yAntes, zAntes;
    private int lerp = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw;
    /** Lo que se ve: lo que se inclina la cesta, y lo hinchado que está (de 0 a 1). */
    public float ladeoX, ladeoZ, ladeoXAntes, ladeoZAntes, hinchado, hinchadoAntes, fuego, fuegoAntes;

    public GloboEntity(EntityType<? extends GloboEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ENERGIA, 0);
    }

    // ------------------------------------------------------------------ la batería

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, CAPACIDAD));
    }

    @Override
    public int receiveEnergy(int fe, boolean simular) {
        int entra = Math.max(0, Math.min(fe, CAPACIDAD - getEnergia()));
        if (!simular && entra > 0)
            setEnergia(getEnergia() + entra);
        return entra;
    }

    @Override
    public int extractEnergy(int fe, boolean simular) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return getEnergia();
    }

    @Override
    public int getMaxEnergyStored() {
        return CAPACIDAD;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }

    // ------------------------------------------------------------------ el de dentro

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        boolean dos = getPassengers().size() > 1;
        return new Vec3(0, 0.42, !dos ? 0 : getPassengers().indexOf(e) == 0 ? 0.32 : -0.38).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (Vec3 d : new Vec3[] { new Vec3(1.4, 0.1, 0), new Vec3(-1.4, 0.1, 0), new Vec3(0, 0.1, 1.4), new Vec3(0, 0.1, -1.4) }) {
            Vec3 p = position().add(d.yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(v, v.getDimensions(v.getPose()).makeBoundingBox(p)))
                return p;
        }
        return position().add(0, 0.5, 0);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (p.isSecondaryUseActive() || !canAddPassenger(p) || hasPassenger(p))
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (!isVehicle())
                p.setYRot(getYRot());
            p.startRiding(this);
            if (!hayAire())
                p.displayClientMessage(Component.literal("Aquí no hay aire que levante el globo").withStyle(ChatFormatting.GOLD), true);
            else if (getEnergia() <= 0 && !Venus.es(level()))
                p.displayClientMessage(Component.literal("Sin batería: acércalo a un Poste de carga").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float n) {
        if (level().isClientSide || isRemoved() || !(source.getEntity() instanceof Player p) || isVehicle())
            return false;
        ItemStack s = EspacioItems.GLOBO.asStack();
        ObjetoConEnergia.setEnergia(s, getEnergia());
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        if (!p.getInventory().add(s))
            spawnAtLocation(s);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.WOOL_BREAK, SoundSource.NEUTRAL, 1, 0.8f);
        discard();
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return EspacioItems.GLOBO.asStack();
    }

    // ------------------------------------------------------------------ volar

    /** Si hay aire bastante para que flote: en la Tierra y en cualquier mundo normal, y sobre todo en Venus. */
    public boolean hayAire() {
        return Astro.de(level()) == null || Astro.de(level()) == Astro.TIERRA || Venus.es(level());
    }

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance() && getControllingPassenger() != null) {
            lerp = 0;
            conducir(getControllingPassenger());
        } else if (!level().isClientSide) {
            if (!isVehicle())
                // solo, se queda donde esté; en el aire baja muy despacio
                mover(0, onGround() ? 0 : -0.08, 0);
        } else if (lerp > 0)
            lerpPositionAndRotationStep(lerp--, lerpX, lerpY, lerpZ, lerpYaw, 0);
        if (level() instanceof ServerLevel server)
            servidor(server);
        else
            ver();
    }

    private void conducir(LivingEntity piloto) {
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.1f, -4, 4));
        if (!hayAire()) {
            mover(0, -0.5, 0);
            return;
        }
        boolean venus = Venus.es(level()), quema = getEnergia() > 0;
        int palanca = level().isClientSide ? com.voltaje.espacio.client.NaveMineraCliente.vertical(piloto) : 0;
        double sube;
        if (palanca > 0 && (quema || venus))
            sube = quema ? SUBE : SUBE * 0.6;
        else if (palanca < 0)
            sube = -BAJA;
        else
            // sin tocar nada: en Venus tira hacia su altura; en la Tierra se queda quieto si tiene energía
            sube = venus ? Mth.clamp((FLOTA - getY()) * 0.02, -0.05, 0.14) : quema ? 0 : -0.12;
        Vec3 d = new Vec3(piloto.xxa * 0.8, 0, piloto.zza).scale(quema ? RAPIDEZ : RAPIDEZ * 0.35).yRot(-getYRot() * Mth.DEG_TO_RAD);
        mover(d.x, sube, d.z);
    }

    private void mover(double qx, double qy, double qz) {
        vx += (qx - vx) * 0.05;
        vy += (qy - vy) * 0.06;
        vz += (qz - vz) * 0.05;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= 0.2;
            vz *= 0.2;
        }
        if (verticalCollision)
            vy = 0;
    }

    @Override
    public void push(double x, double y, double z) {
        vx += x;
        vy += y;
        vz += z;
    }

    @Override
    public boolean causeFallDamage(float altura, float cuanto, DamageSource por) {
        return false;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yRot;
        lerp = 4;
    }

    private void servidor(ServerLevel server) {
        double dx = getX() - xAntes, dy = getY() - yAntes, dz = getZ() - zAntes;
        xAntes = getX();
        yAntes = getY();
        zAntes = getZ();
        for (Entity e : getPassengers())
            e.fallDistance = 0;
        if (!isVehicle() || onGround())
            return;
        boolean venus = Venus.es(server);
        // en Venus solo gasta el quemador cuando sube deprisa y las hélices cuando avanza
        if (!venus || dy > 0.16 || dx * dx + dz * dz > 0.004)
            setEnergia(getEnergia() - GASTO);
        if (venus && tickCount % 20 == 0 && getY() > Venus.CIMA && getFirstPassenger() instanceof ServerPlayer p)
            Logro.dar(p, "globo");
    }

    private void ver() {
        ladeoXAntes = ladeoX;
        ladeoZAntes = ladeoZ;
        hinchadoAntes = hinchado;
        fuegoAntes = fuego;
        double dx = getX() - xo, dy = getY() - yo, dz = getZ() - zo;
        if (dx * dx + dy * dy + dz * dz > 9)
            return;
        Vec3 v = new Vec3(dx, 0, dz).yRot(getYRot() * Mth.DEG_TO_RAD);
        float t = tickCount * 0.05f;
        ladeoX += (Mth.clamp((float) v.z * 24, -9, 9) + Mth.sin(t) * 1.2f - ladeoX) * 0.06f;
        ladeoZ += (Mth.clamp((float) v.x * -24, -9, 9) + Mth.cos(t * 0.83f) * 1.2f - ladeoZ) * 0.06f;
        boolean anda = hayAire() && (isVehicle() || !onGround());
        hinchado = Mth.clamp(hinchado + (anda ? 0.03f : -0.012f), 0.55f, 1);
        boolean quema = isVehicle() && getEnergia() > 0 && dy > (Venus.es(level()) ? 0.16 : 0.03);
        fuego += ((quema ? 1 : 0) - fuego) * 0.25f;
        if (quema && tickCount % 34 == 0)
            level().playLocalSound(getX(), getY() + 2, getZ(), EspacioRegistro.SON_QUEMADOR.get(), SoundSource.NEUTRAL, 0.6f, 0.95f + random.nextFloat() * 0.1f, false);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3, 0, 3).expandTowards(0, 8, 0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 200 * 200;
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
