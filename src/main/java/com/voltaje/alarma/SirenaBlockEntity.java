package com.voltaje.alarma;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Sirena: suena (y se enciende su luz roja) mientras le llega una señal de redstone y tiene energía. */
public class SirenaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private final MotorEnergyStorage energy = new MotorEnergyStorage(10_000, 1_000);
    private boolean sonando = false;
    private int t = 0;
    /** Ticks que le quedan de alarma general (botón del pánico de Voltaje: Defensa). */
    private int alarma = 0;

    public SirenaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** Hace que suene durante un rato, aunque no tenga redstone ni energía. Con 0 se calla. */
    public void alarma(int ticks) {
        alarma = ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.SIRENA_FE_PER_TICK);
        boolean general = alarma > 0;
        if (general)
            alarma--;
        sonando = general || level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= fe;
        BloqueConBE.activa(level, worldPosition, sonando);
        if (!sonando) {
            t = 0;
            return;
        }
        energy.consume(fe);
        setChanged();
        // Dos notas que se alternan: "ni-no, ni-no"
        if (t % 10 == 0)
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 3f,
                    (t / 10) % 2 == 0 ? 1.6f : 1.1f);
        t++;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Sirena").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(sonando ? "    ¡Sonando!" : "    En silencio (suena con redstone)")
                .withStyle(sonando ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.putBoolean("Sonando", sonando);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        sonando = tag.getBoolean("Sonando");
    }
}
