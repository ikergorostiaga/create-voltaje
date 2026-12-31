package com.voltaje.vehiculo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.accion.Acelerable;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Coche eléctrico: dos plazas (conductor y copiloto), maletero de 27 huecos y faros. W/S acelera y frena,
 * A/D gira. Agachado + clic derecho abre el maletero. Golpéalo para recogerlo (con su energía y lo del maletero).
 * Se carga en el Poste de carga.
 */
public class CocheEntity extends VehiculoConMaletero implements Acelerable, Mejorable {

    private static final EntityDataAccessor<Integer> MEJORAS = SynchedEntityData.defineId(CocheEntity.class, EntityDataSerializers.INT);

    private final Turbo turbo = new Turbo();
    private float velocidad = 0, giro = 0;
    private double xAntes, zAntes;
    private int sonidoTimer = 0;

    public CocheEntity(EntityType<? extends CocheEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item objeto() {
        return VoltajeItems.COCHE.get();
    }

    @Override
    public int capacidad() {
        return Mejorable.conBateria(VoltajeConfig.get(VoltajeConfig.COCHE_CAPACIDAD), mejoras());
    }

    // ------------------------------------------------------------------ las mejoras del taller

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MEJORAS, 0);
    }

    @Override
    public int mejoras() {
        return entityData.get(MEJORAS);
    }

    @Override
    public void mejoras(int todas) {
        entityData.set(MEJORAS, todas);
    }

    @Override
    public float velocidadMaxima() {
        return (float) VoltajeConfig.get(VoltajeConfig.COCHE_VELOCIDAD) * motor();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        // antes que la energía: la batería mejorada guarda más
        mejoras(tag.getInt("Mejoras"));
        super.readAdditionalSaveData(tag);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Mejoras", mejoras());
    }

    @Override
    @Nullable
    protected Component alSubir(Player player) {
        return getEnergia() > 0 ? null : Component.literal("El coche no tiene batería: llévalo a un poste de carga").withStyle(ChatFormatting.RED);
    }

    public float getVelocidad() {
        return velocidad;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    public float maxUpStep() {
        return 1.0f;
    }

    /** Dónde se sienta cada uno: el conductor a la izquierda y el copiloto a la derecha. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        int i = getPassengers().indexOf(entity);
        float lado = i <= 0 ? 0.32f : -0.32f;
        return new Vec3(lado, 0.35, 0.05).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        super.positionRider(passenger, callback);
        // los de dentro giran con el coche
        passenger.setYRot(passenger.getYRot() + giro);
        passenger.setYHeadRot(passenger.getYHeadRot() + giro);
    }

    @Override
    public void tick() {
        super.tick();
        giro = 0;
        if (isControlledByLocalInstance()) {
            conducir();
        } else if (!level().isClientSide && !isVehicle()) {
            velocidad *= 0.85f;
            mover(0, 0);
        }
        double dx = getX() - xAntes, dz = getZ() - zAntes;
        xAntes = getX();
        zAntes = getZ();
        double v2 = dx * dx + dz * dz;
        if (level().isClientSide) {
            // el que conduce sabe si lleva el turbo; los demás lo notan en lo que corre
            if (isVehicle() && nivel(Mejora.TURBO) > 0 && (isControlledByLocalInstance() ? turbo.dando : v2 < 9 && Math.sqrt(v2) > velocidadMaxima() * 1.12))
                com.voltaje.client.TurboCliente.llamas(this, 1.75, 0.45, 0.35);
        } else {
            if (isVehicle() && v2 > 0.0004) {
                setEnergia(getEnergia() - VoltajeConfig.get(VoltajeConfig.COCHE_FE_POR_TICK));
                if (++sonidoTimer >= 18) {
                    sonidoTimer = 0;
                    level().playSound(null, getX(), getY(), getZ(), VoltajeSonidos.COCHE.get(), SoundSource.NEUTRAL, 0.5f,
                            0.6f + (float) Math.min(1.0, Math.sqrt(v2) * 2.2));
                }
            }
        }
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        float adelante = piloto.zza, lado = piloto.xxa;
        float max = velocidadMaxima();
        boolean corre = turbo.tick(piloto, nivel(Mejora.TURBO), getEnergia() > 0 && adelante >= 0);
        if (level().isClientSide)
            com.voltaje.client.TurboCliente.conducir(turbo, nivel(Mejora.TURBO));
        if (corre) {
            max *= 1.4f;
            adelante = 1;
        }
        if (getEnergia() <= 0)
            adelante = Math.min(0, adelante);
        if (adelante > 0)
            // si una pista de aceleración lo ha lanzado, va perdiendo el impulso poco a poco
            velocidad = velocidad > max ? Math.max(max, velocidad * 0.985f) : Math.min(max, velocidad + 0.018f * motor() * (corre ? 2.2f : 1));
        else if (adelante < 0)
            velocidad = Math.max(-max * 0.35f, velocidad - (velocidad > 0 ? 0.05f : 0.015f));
        else
            velocidad *= 0.96f;
        if (Math.abs(velocidad) < 0.003f)
            velocidad = 0;
        // gira con A/D, más o menos según la velocidad (parado no gira)
        float fuerzaGiro = Math.min(1f, Math.abs(velocidad) / 0.12f) * Math.signum(velocidad);
        giro = -lado * 4.5f * fuerzaGiro * ruedas();
        setYRot(getYRot() + giro);
        mover(-Mth.sin(getYRot() * Mth.DEG_TO_RAD) * velocidad, Mth.cos(getYRot() * Mth.DEG_TO_RAD) * velocidad);
    }

    @Override
    public void acelerar(double x, double z) {
        velocidad = Acelerable.empujada(velocidad, getYRot() * Mth.DEG_TO_RAD, x, z);
    }

    private void mover(double vx, double vz) {
        double vy = onGround() ? -0.04 : Math.max(-2.0, getDeltaMovement().y - 0.08);
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision)
            velocidad *= 0.4f;
    }

    /** Si los faros están encendidos (cuando está oscuro y hay alguien dentro). */
    public boolean faros() {
        return isVehicle() && getEnergia() > 0 && level().getMaxLocalRawBrightness(blockPosition().above()) < 9;
    }
}
