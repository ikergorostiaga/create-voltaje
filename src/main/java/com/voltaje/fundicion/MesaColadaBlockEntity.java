package com.voltaje.fundicion;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Enfría 90 mB de metal fundido en un lingote. Los lingotes se sacan con la mano, un embudo o caen a un cofre de debajo. */
public class MesaColadaBlockEntity extends SmartBlockEntity {

    private final FluidTank tanque = new FluidTank(1000, f -> Metales.esMetal(f.getFluid())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler salida = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    /** Por fuera: se saca, no se mete. */
    private final IItemHandler vista = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return salida.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return salida.extractItem(slot, amount, simulate); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };
    private int enfriando = 0;

    public MesaColadaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IFluidHandler getFluidHandler() {
        return tanque;
    }

    public IItemHandler getItemHandler() {
        return vista;
    }

    public FluidStack getFluido() {
        return tanque.getFluid();
    }

    public ItemStack getLingote() {
        return salida.getStackInSlot(0);
    }

    /** Última vez (tiempo del mundo) que le cayó metal de la fundición, y desde qué lado. */
    private long chorro = -100;
    @org.jetbrains.annotations.Nullable
    private net.minecraft.core.Direction desde;

    public void chorro(net.minecraft.core.Direction lado) {
        if (level == null)
            return;
        boolean avisar = level.getGameTime() - chorro > 10 || lado != desde;
        chorro = level.getGameTime();
        desde = lado;
        if (avisar)
            sendData();
    }

    public boolean echando(float pt) {
        return level != null && level.getGameTime() + pt - chorro < 14;
    }

    @org.jetbrains.annotations.Nullable
    public net.minecraft.core.Direction desde() {
        return desde;
    }

    public float progreso() {
        return enfriando / (float) Math.max(1, VoltajeConfig.get(VoltajeConfig.COLADA_TICKS));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        FluidStack f = tanque.getFluid();
        ItemStack hecho = salida.getStackInSlot(0);
        if (f.getAmount() >= Metales.LINGOTE) {
            ItemStack nuevo = Metales.lingote(f.getFluid());
            if (!nuevo.isEmpty() && (hecho.isEmpty() || (ItemStack.isSameItemSameComponents(hecho, nuevo) && hecho.getCount() < hecho.getMaxStackSize()))) {
                if (++enfriando >= VoltajeConfig.get(VoltajeConfig.COLADA_TICKS)) {
                    enfriando = 0;
                    tanque.drain(Metales.LINGOTE, IFluidHandler.FluidAction.EXECUTE);
                    salida.insertItem(0, nuevo, false);
                    level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.4f);
                }
            }
        } else
            enfriando = 0;
        // lo que está hecho cae al inventario de debajo
        if (!salida.getStackInSlot(0).isEmpty() && level.getGameTime() % 10 == 0) {
            IItemHandler abajo = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP);
            if (abajo != null) {
                ItemStack resto = ItemHandlerHelper.insertItemStacked(abajo, salida.extractItem(0, 64, true), false);
                salida.extractItem(0, salida.getStackInSlot(0).getCount() - resto.getCount(), false);
            }
        }
        if (level.getGameTime() % 10 == 0)
            sendData();
    }

    public void recoger(Player player) {
        ItemStack s = salida.extractItem(0, 64, false);
        if (!s.isEmpty() && !player.getInventory().add(s))
            player.drop(s, false);
    }

    public void soltar() {
        if (level != null)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.7, worldPosition.getZ() + 0.5,
                    salida.getStackInSlot(0));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tanque", tanque.writeToNBT(registries, new CompoundTag()));
        tag.put("Salida", salida.serializeNBT(registries));
        tag.putInt("Enfriando", enfriando);
        if (clientPacket) {
            tag.putLong("Chorro", chorro);
            if (desde != null)
                tag.putInt("Desde", desde.get3DDataValue());
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tanque.readFromNBT(registries, tag.getCompound("Tanque"));
        salida.deserializeNBT(registries, tag.getCompound("Salida"));
        enfriando = tag.getInt("Enfriando");
        if (clientPacket) {
            chorro = tag.getLong("Chorro");
            desde = tag.contains("Desde") ? net.minecraft.core.Direction.from3DDataValue(tag.getInt("Desde")) : null;
        }
    }
}
