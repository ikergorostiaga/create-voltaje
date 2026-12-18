package com.voltaje.petroleo;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.hidrogeno.VoltajeFluidos;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Torre de destilación: le entra petróleo por la base y lo separa en gasolina (que sale por tubería) y plástico.
 * Cada sección apilada encima la hace más rápida.
 */
public class DestilacionBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable {

    public static final int TANQUE = 8000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(200_000, 20_000);
    private final FluidTank petroleo = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.PETROLEO.quieto().get()));
    private final FluidTank gasolina = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.GASOLINA.quieto().get()));
    private final ItemStackHandler plastico = new ItemStackHandler(1);
    private final IItemHandler vistaObjetos = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return plastico.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return plastico.extractItem(slot, amount, simulate); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };
    /** Entra petróleo, sale gasolina. */
    private final IFluidHandler vistaFluidos = new IFluidHandler() {
        public int getTanks() { return 2; }
        public FluidStack getFluidInTank(int tank) { return tank == 0 ? petroleo.getFluid() : gasolina.getFluid(); }
        public int getTankCapacity(int tank) { return TANQUE; }
        public boolean isFluidValid(int tank, FluidStack stack) { return tank == 0 && petroleo.isFluidValid(stack); }
        public int fill(FluidStack resource, FluidAction action) { return petroleo.fill(resource, action); }
        public FluidStack drain(FluidStack resource, FluidAction action) { return gasolina.drain(resource, action); }
        public FluidStack drain(int maxDrain, FluidAction action) { return gasolina.drain(maxDrain, action); }
    };

    private int secciones = 0, timer = 0;
    private boolean trabajando = false;
    private float restoGasolina = 0;
    private int progresoPlastico = 0;
    private String fallo = "";

    public DestilacionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IFluidHandler getFluidHandler() {
        return vistaFluidos;
    }

    public IItemHandler getItemHandler() {
        return vistaObjetos;
    }

    private void comprobar() {
        int n = 0;
        BlockPos p = worldPosition.above();
        while (n < 8 && level.getBlockState(p).is(VoltajeBlocks.SECCION_DESTILACION.get())) {
            n++;
            p = p.above();
        }
        int min = VoltajeConfig.get(VoltajeConfig.DESTILACION_MIN_SECCIONES);
        boolean ok = n >= min;
        fallo = ok ? "" : "Necesita al menos " + min + " secciones encima (tiene " + n + ")";
        int usadas = Math.min(n, 6);
        for (int i = 1; i <= n; i++) {
            int tramo = !ok || i > usadas ? 0 : i == 1 ? 1 : i == usadas ? 3 : 2;
            BlockPos q = worldPosition.above(i);
            BlockState st = level.getBlockState(q);
            if (st.hasProperty(SeccionBlock.TRAMO) && st.getValue(SeccionBlock.TRAMO) != tramo)
                level.setBlock(q, st.setValue(SeccionBlock.TRAMO, tramo), Block.UPDATE_CLIENTS);
        }
        // si se quitó una sección de en medio, la de encima vuelve a estar suelta
        BlockState arriba = level.getBlockState(p.above());
        if (arriba.hasProperty(SeccionBlock.TRAMO) && arriba.getValue(SeccionBlock.TRAMO) != 0)
            soltarDesde(p.above());
        secciones = ok ? usadas : 0;
    }

    private void soltarDesde(BlockPos p) {
        for (int i = 0; i < 8; i++) {
            BlockState st = level.getBlockState(p);
            if (!st.hasProperty(SeccionBlock.TRAMO))
                return;
            if (st.getValue(SeccionBlock.TRAMO) != 0)
                level.setBlock(p, st.setValue(SeccionBlock.TRAMO, 0), Block.UPDATE_CLIENTS);
            p = p.above();
        }
    }

    public void deshacer() {
        if (level != null && !level.isClientSide)
            soltarDesde(worldPosition.above());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        timer++;
        if (timer % 20 == 1)
            comprobar();
        boolean antes = trabajando;
        int fe = secciones * VoltajeConfig.get(VoltajeConfig.DESTILACION_FE_POR_SECCION);
        int mb = Math.min(petroleo.getFluidAmount(), secciones * VoltajeConfig.get(VoltajeConfig.DESTILACION_MB_POR_SECCION));
        trabajando = secciones > 0 && mb > 0 && energy.getEnergyStored() >= fe && gasolina.getFluidAmount() + mb <= TANQUE
                && plastico.getStackInSlot(0).getCount() < 64 && !level.hasNeighborSignal(worldPosition);
        if (trabajando) {
            energy.consume(fe);
            petroleo.drain(mb, IFluidHandler.FluidAction.EXECUTE);
            restoGasolina += mb * 0.6f;
            int g = (int) restoGasolina;
            if (g > 0) {
                gasolina.fill(new FluidStack(VoltajeFluidos.GASOLINA.quieto().get(), g), IFluidHandler.FluidAction.EXECUTE);
                restoGasolina -= g;
            }
            progresoPlastico += mb;
            if (progresoPlastico >= VoltajeConfig.get(VoltajeConfig.DESTILACION_MB_PLASTICO)) {
                progresoPlastico = 0;
                plastico.insertItem(0, new ItemStack(VoltajeItems.PLASTICO.get()), false);
            }
        }
        if (antes != trabajando)
            BloqueConBE.activa(level, worldPosition, trabajando);
        if (trabajando)
            com.voltaje.sonido.VoltajeSonidos.cada(level, worldPosition, com.voltaje.sonido.VoltajeSonidos.REFINERIA, 60, 0.8f, 1f);
        if (timer % 10 == 0)
            soltarProductos();
        if (timer % 20 == 0)
            sendData();
        setChanged();
    }

    /** Saca la gasolina y el plástico a lo que tenga pegado (menos hacia arriba, donde están las secciones). */
    private void soltarProductos() {
        for (Direction d : Direction.values()) {
            if (d == Direction.UP)
                continue;
            BlockPos q = worldPosition.relative(d);
            if (gasolina.getFluidAmount() > 0) {
                IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, q, d.getOpposite());
                if (h != null) {
                    int n = h.fill(gasolina.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
                    gasolina.drain(n, IFluidHandler.FluidAction.EXECUTE);
                }
            }
            if (!plastico.getStackInSlot(0).isEmpty()) {
                IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, q, d.getOpposite());
                if (h != null) {
                    ItemStack s = plastico.extractItem(0, 64, true);
                    ItemStack resto = ItemHandlerHelper.insertItemStacked(h, s, false);
                    plastico.extractItem(0, s.getCount() - resto.getCount(), false);
                }
            }
        }
    }

    @Override
    public void usar(Player player, boolean agachado) {
        comprobar();
        ItemStack s = plastico.extractItem(0, 64, false);
        if (!s.isEmpty()) {
            if (!player.getInventory().add(s))
                player.drop(s, false);
            return;
        }
        player.displayClientMessage(Component.literal(secciones > 0 ? "Torre de destilación: " + secciones + " secciones"
                : "Torre de destilación sin montar: " + fallo), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Torre de destilación").withStyle(ChatFormatting.WHITE));
        if (secciones == 0)
            tooltip.add(Component.literal("    " + (fallo.isEmpty() ? "Sin montar" : fallo)).withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    " + secciones + " secciones" + (trabajando ? ": destilando" : "")).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Petróleo: " + petroleo.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Gasolina: " + gasolina.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Plástico: " + plastico.getStackInSlot(0).getCount()).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.put("Petroleo", petroleo.writeToNBT(registries, new CompoundTag()));
        tag.put("Gasolina", gasolina.writeToNBT(registries, new CompoundTag()));
        tag.put("Plastico", plastico.serializeNBT(registries));
        tag.putInt("Progreso", progresoPlastico);
        if (clientPacket) {
            tag.putInt("Secciones", secciones);
            tag.putBoolean("Trabajando", trabajando);
            tag.putString("Fallo", fallo);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        petroleo.readFromNBT(registries, tag.getCompound("Petroleo"));
        gasolina.readFromNBT(registries, tag.getCompound("Gasolina"));
        plastico.deserializeNBT(registries, tag.getCompound("Plastico"));
        progresoPlastico = tag.getInt("Progreso");
        if (clientPacket) {
            secciones = tag.getInt("Secciones");
            trabajando = tag.getBoolean("Trabajando");
            fallo = tag.getString("Fallo");
        }
    }
}
