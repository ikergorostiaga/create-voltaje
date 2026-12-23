package com.voltaje.defensa.camara;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** El monitor: enseña en directo lo que ven las cámaras cercanas, y da señal de redstone si alguna ve a un enemigo. */
public class MonitorBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, TieneEnergia, BloqueDefensa.ConPantalla, BloqueDefensa.ConSenal, BloqueDefensa.ConComparador {

    public static final int RADIO = 64;
    private static final int FE_POR_TICK = 10;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 2_000);
    private int camaras = 0, alarmas = 0;

    public MonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean encendido() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    public int getAlarmas() {
        return alarmas;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        boolean on = energy.getEnergyStored() >= FE_POR_TICK;
        if (on)
            energy.consume(FE_POR_TICK);
        BloqueConBE.activa(level, worldPosition, on);
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 10) != 0)
            return;
        List<CamaraBlockEntity> l = on ? CamaraBlockEntity.cerca(level, worldPosition, RADIO) : List.of();
        camaras = l.size();
        int antes = alarmas;
        alarmas = (int) l.stream().filter(CamaraBlockEntity::enAlarma).count();
        if (alarmas != antes) {
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        setChanged();
        if (alarmas != antes || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 20) == 0)
            sendData();
    }

    @Override
    public void abrirPantalla() {
        com.voltaje.defensa.client.CamarasScreen.abrir(this);
    }

    @Override
    public int senal() {
        return alarmas > 0 ? 15 : 0;
    }

    /** Cuántas cámaras ven a un enemigo. */
    @Override
    public int comparador() {
        return Math.min(15, alarmas);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Monitor de cámaras").withStyle(ChatFormatting.WHITE));
        if (!encendido())
            tooltip.add(Component.literal("    Sin energía").withStyle(ChatFormatting.RED));
        else {
            tooltip.add(Component.literal(camaras == 0 ? "    No hay cámaras a menos de " + RADIO + " bloques" : "    Cámaras: " + camaras)
                    .withStyle(camaras == 0 ? ChatFormatting.GOLD : ChatFormatting.GREEN));
            if (alarmas > 0)
                tooltip.add(Component.literal("    ¡Hay enemigos a la vista!").withStyle(ChatFormatting.RED));
        }
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE (" + FE_POR_TICK + " FE/t)")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        if (clientPacket) {
            tag.putInt("Camaras", camaras);
            tag.putInt("Alarmas", alarmas);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        if (clientPacket) {
            camaras = tag.getInt("Camaras");
            alarmas = tag.getInt("Alarmas");
        }
    }
}
