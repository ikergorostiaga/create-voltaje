package com.voltaje.calentador;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class CalentadorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** FE por tick en modo "calentado" (como un quemador de blaze con carbón). */
    public static final int COST_HEATED = 30;
    /** FE por tick en modo "supercalentado" (como un quemador de blaze con pastel de blaze). */
    public static final int COST_SUPERHEATED = 120;
    public static final int CAPACITY = 20_000;
    public static final int MAX_INPUT = 1_000;
    /** Para encenderse necesita energía para este número de ticks (así no parpadea). */
    public static final int START_TICKS = 20;

    private final HeaterEnergyStorage energy = new HeaterEnergyStorage(CAPACITY, MAX_INPUT);
    private boolean superheat = false;
    private int syncTimer = 0;

    public CalentadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int getCost() {
        return superheat ? COST_SUPERHEATED : COST_HEATED;
    }

    public void toggleMode(Player player) {
        superheat = !superheat;
        player.displayClientMessage(Component.literal(superheat
                ? "Modo: supercalentado (" + COST_SUPERHEATED + " FE/t)"
                : "Modo: calentado (" + COST_HEATED + " FE/t)")
                .withStyle(superheat ? ChatFormatting.AQUA : ChatFormatting.GOLD), true);
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        BlockState state = getBlockState();
        HeatLevel current = state.getValue(CalentadorBlock.HEAT_LEVEL);
        boolean on = current != HeatLevel.NONE;
        int cost = getCost();
        int needed = on ? cost : cost * START_TICKS;

        HeatLevel target = HeatLevel.NONE;
        if (energy.getEnergyStored() >= needed) {
            energy.consume(cost);
            target = superheat ? HeatLevel.SEETHING : HeatLevel.KINDLED;
        }
        if (target != current)
            level.setBlockAndUpdate(worldPosition, state.setValue(CalentadorBlock.HEAT_LEVEL, target));

        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData(); // actualiza lo que se ve con las gafas
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        HeatLevel heat = getBlockState().getValue(CalentadorBlock.HEAT_LEVEL);
        tooltip.add(Component.literal("    Calentador eléctrico").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Modo: " + (superheat ? "supercalentado" : "calentado")
                + " (" + getCost() + " FE/t)").withStyle(superheat ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        if (heat == HeatLevel.NONE)
            tooltip.add(Component.literal("    Apagado: le falta energía").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Encendido").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putBoolean("Superheat", superheat);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        superheat = compound.getBoolean("Superheat");
    }

    public static class HeaterEnergyStorage extends EnergyStorage {
        public HeaterEnergyStorage(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
