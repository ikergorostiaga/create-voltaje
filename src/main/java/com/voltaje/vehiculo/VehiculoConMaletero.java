package com.voltaje.vehiculo;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * Un vehículo eléctrico de dos plazas con batería y maletero de 27 huecos: el coche y la avioneta. Agachado + clic derecho abre
 * el maletero. Golpéalo para recogerlo (con su energía y lo del maletero).
 */
public abstract class VehiculoConMaletero extends Entity {

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(VehiculoConMaletero.class, EntityDataSerializers.INT);
    private final SimpleContainer maletero = new SimpleContainer(27);

    protected VehiculoConMaletero(EntityType<? extends VehiculoConMaletero> type, Level level) {
        super(type, level);
    }

    /** El objeto en el que se convierte al recogerlo. */
    protected abstract Item objeto();

    public abstract int capacidad();

    /** Lo que se le dice al que se sube, o null si no hay nada que decir. */
    @Nullable
    protected abstract Component alSubir(Player player);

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

    /** Carga la batería. Devuelve cuánto ha entrado. */
    public int cargar(int fe) {
        int entra = Math.min(fe, capacidad() - getEnergia());
        if (entra > 0)
            setEnergia(getEnergia() + entra);
        return Math.max(0, entra);
    }

    public SimpleContainer getMaletero() {
        return maletero;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < 2;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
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
            Component aviso = alSubir(player);
            player.startRiding(this);
            if (aviso != null)
                player.displayClientMessage(aviso, true);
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
        ItemStack s = new ItemStack(objeto());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++)
            l.set(i, maletero.getItem(i));
        s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l));
        if (this instanceof Mejorable m)
            Mejorable.guardar(s, m.mejoras());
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
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++)
            l.set(i, maletero.getItem(i));
        tag.put("Maletero", ContainerHelper.saveAllItems(new CompoundTag(), l, registryAccess()));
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
