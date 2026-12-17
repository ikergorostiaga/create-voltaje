package com.voltaje.petroleo;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.hidrogeno.VoltajeFluidos;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Saca petróleo sin fin, pero cada chunk tiene su riqueza (de 0 a 100%): en unos no hay nada y en otros mucho.
 * El petróleo sale solo a lo que tenga pegado (tuberías de Create o la torre de destilación).
 */
public class BombaPetroleoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANQUE = 8000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(100_000, 10_000);
    private final FluidTank tanque = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.PETROLEO.quieto().get()));
    /** Por fuera solo se saca. */
    private final IFluidHandler vista = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int tank) { return tanque.getFluid(); }
        public int getTankCapacity(int tank) { return TANQUE; }
        public boolean isFluidValid(int tank, FluidStack stack) { return false; }
        public int fill(FluidStack resource, FluidAction action) { return 0; }
        public FluidStack drain(FluidStack resource, FluidAction action) { return tanque.drain(resource, action); }
        public FluidStack drain(int maxDrain, FluidAction action) { return tanque.drain(maxDrain, action); }
    };

    private int riqueza = -1, timer = 0;
    private boolean trabajando = false;
    public float fase, faseAntes;

    public BombaPetroleoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IFluidHandler getFluidHandler() {
        return vista;
    }

    public boolean trabajando() {
        return trabajando;
    }

    /** Lo rico que es el chunk en petróleo (siempre igual para el mismo chunk del mismo mundo). */
    public static int riqueza(ServerLevel level, BlockPos pos) {
        long cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
        RandomSource r = RandomSource.create(level.getSeed() ^ (cx * 341873128712L) ^ (cz * 132897987541L) ^ 0x7E57AL);
        r.nextInt();
        int v = r.nextInt(100);
        return v < 40 ? 0 : 20 + r.nextInt(81);
    }

    public String textoRiqueza() {
        if (riqueza < 0 && level instanceof ServerLevel s)
            riqueza = riqueza(s, worldPosition);
        return riqueza <= 0 ? "No hay petróleo debajo de este chunk" : "Petróleo en este chunk: " + riqueza + "%";
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            faseAntes = fase;
            if (trabajando)
                fase += 0.08f;
            return;
        }
        if (riqueza < 0)
            riqueza = riqueza((ServerLevel) level, worldPosition);
        timer++;
        boolean antes = trabajando;
        int fe = VoltajeConfig.get(VoltajeConfig.PETROLEO_FE_PER_TICK);
        int mb = Math.max(1, VoltajeConfig.get(VoltajeConfig.PETROLEO_MB_MAX) * riqueza / 100);
        trabajando = riqueza > 0 && energy.getEnergyStored() >= fe && tanque.getFluidAmount() + mb <= TANQUE
                && !level.hasNeighborSignal(worldPosition);
        if (trabajando) {
            energy.consume(fe);
            tanque.fill(new FluidStack(VoltajeFluidos.PETROLEO.quieto().get(), mb), IFluidHandler.FluidAction.EXECUTE);
        }
        if (timer % 10 == 0 && tanque.getFluidAmount() > 0)
            for (Direction d : Direction.values()) {
                IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(d), d.getOpposite());
                if (h == null)
                    continue;
                int n = h.fill(tanque.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
                tanque.drain(n, IFluidHandler.FluidAction.EXECUTE);
            }
        if (antes != trabajando) {
            BloqueConBE.activa(level, worldPosition, trabajando);
            sendData();
        }
        if (timer % 20 == 0)
            sendData();
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Bomba de petróleo").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(riqueza <= 0 ? "    No hay petróleo en este chunk" : "    Riqueza del chunk: " + riqueza + "%")
                .withStyle(riqueza <= 0 ? ChatFormatting.RED : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Petróleo: " + tanque.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.put("Tanque", tanque.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            tag.putInt("Riqueza", riqueza);
            tag.putBoolean("Trabajando", trabajando);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        tanque.readFromNBT(registries, tag.getCompound("Tanque"));
        if (clientPacket) {
            riqueza = tag.getInt("Riqueza");
            trabajando = tag.getBoolean("Trabajando");
        }
    }
}
