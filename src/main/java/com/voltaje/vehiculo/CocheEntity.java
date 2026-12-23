package com.voltaje.vehiculo;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.accion.Acelerable;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Coche eléctrico: dos plazas (conductor y copiloto), maletero de 27 huecos y faros. W/S acelera y frena,
 * A/D gira. Agachado + clic derecho abre el maletero. Golpéalo para recogerlo (con su energía y lo del maletero).
 * Se carga en el Poste de carga.
 */
public class CocheEntity extends Entity implements Acelerable {

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(CocheEntity.class, EntityDataSerializers.INT);
    private final SimpleContainer maletero = new SimpleContainer(27);
    private float velocidad = 0, giro = 0;
    private double xAntes, zAntes;
    private int sonidoTimer = 0;

    public CocheEntity(EntityType<? extends CocheEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ENERGIA, 0);
    }

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Math.max(0, Math.min(capacidad(), fe)));
    }

    public static int capacidad() {
        return VoltajeConfig.get(VoltajeConfig.COCHE_CAPACIDAD);
    }

    /** Carga la batería del coche. Devuelve cuánto ha entrado. */
    public int cargar(int fe) {
        int entra = Math.min(fe, capacidad() - getEnergia());
        if (entra > 0)
            setEnergia(getEnergia() + entra);
        return Math.max(0, entra);
    }

    public float getVelocidad() {
        return velocidad;
    }

    public SimpleContainer getMaletero() {
        return maletero;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < 2;
    }

    @Override
    public float maxUpStep() {
        return 1.0f;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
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
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide)
                player.openMenu(new SimpleMenuProvider((id, inv, p) -> ChestMenu.threeRows(id, inv, maletero),
                        Component.literal("Maletero")));
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!canAddPassenger(player) || hasPassenger(player))
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            player.setYRot(getYRot());
            player.startRiding(this);
            if (getEnergia() <= 0)
                player.displayClientMessage(Component.literal("El coche no tiene batería: llévalo a un poste de carga").withStyle(ChatFormatting.RED), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source))
            return false;
        if (!level().isClientSide && source.getEntity() instanceof Player p && !isVehicle())
            recoger(p);
        return true;
    }

    /** Vuelve a ser un objeto, con la energía y lo que haya en el maletero. */
    private void recoger(Player player) {
        if (isRemoved())
            return;
        ItemStack s = new ItemStack(VoltajeItems.COCHE.get());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++)
            l.set(i, maletero.getItem(i));
        s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l));
        if (!player.getInventory().add(s))
            spawnAtLocation(s);
        discard();
    }

    /** Al ponerlo desde el objeto. */
    public void cargarMaletero(@Nullable ItemContainerContents c) {
        if (c == null)
            return;
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        c.copyInto(l);
        for (int i = 0; i < 27; i++)
            maletero.setItem(i, l.get(i));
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
        if (!level().isClientSide) {
            double dx = getX() - xAntes, dz = getZ() - zAntes;
            xAntes = getX();
            zAntes = getZ();
            double v2 = dx * dx + dz * dz;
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
        float max = (float) VoltajeConfig.get(VoltajeConfig.COCHE_VELOCIDAD);
        if (getEnergia() <= 0)
            adelante = Math.min(0, adelante);
        if (adelante > 0)
            // si una pista de aceleración lo ha lanzado, va perdiendo el impulso poco a poco
            velocidad = velocidad > max ? Math.max(max, velocidad * 0.985f) : Math.min(max, velocidad + 0.018f);
        else if (adelante < 0)
            velocidad = Math.max(-max * 0.35f, velocidad - (velocidad > 0 ? 0.05f : 0.015f));
        else
            velocidad *= 0.96f;
        if (Math.abs(velocidad) < 0.003f)
            velocidad = 0;
        // gira con A/D, más o menos según la velocidad (parado no gira)
        float fuerzaGiro = Math.min(1f, Math.abs(velocidad) / 0.12f) * Math.signum(velocidad);
        giro = -lado * 4.5f * fuerzaGiro;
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

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        HolderLookup.Provider reg = registryAccess();
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++)
            l.set(i, maletero.getItem(i));
        tag.put("Maletero", ContainerHelper.saveAllItems(new CompoundTag(), l, reg));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setEnergia(tag.getInt("Energia"));
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("Maletero"), l, registryAccess());
        for (int i = 0; i < 27; i++)
            maletero.setItem(i, l.get(i));
    }

    @Override
    public void remove(RemovalReason reason) {
        // si se rompe de otra forma (no recogido), lo del maletero cae al suelo
        if (!level().isClientSide && reason == RemovalReason.KILLED)
            for (ItemStack s : List.copyOf(maletero.getItems()))
                if (!s.isEmpty())
                    spawnAtLocation(s);
        super.remove(reason);
    }
}
