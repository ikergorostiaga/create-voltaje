package com.voltaje.clima;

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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Controlador del clima: clic derecho elige qué hacer (despejar, lluvia, tormenta, día o noche) y agachado + clic
 * derecho (o una señal de redstone) lo hace, si tiene energía guardada para pagarlo.
 */
public class ClimaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    public static final int CAPACIDAD = 2_000_000;
    private static final String[] MODOS = { "Despejar", "Lluvia", "Tormenta", "Hacer de día", "Hacer de noche" };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 50_000);
    private int modo = 0;
    private boolean senalAntes = false;
    private int syncTimer = 0;

    public ClimaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private int coste() {
        return VoltajeConfig.get(modo >= 3 ? VoltajeConfig.CLIMA_FE_HORA : VoltajeConfig.CLIMA_FE_TIEMPO);
    }

    @Override
    public void usar(Player player, boolean agachado) {
        if (agachado) {
            ejecutar(player);
            return;
        }
        modo = (modo + 1) % MODOS.length;
        setChanged();
        sendData();
        player.displayClientMessage(Component.literal("Modo: " + MODOS[modo] + " (" + coste() + " FE). Agachado + clic derecho para hacerlo")
                .withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel))
            return;
        boolean senal = level.hasNeighborSignal(worldPosition);
        if (senal && !senalAntes)
            ejecutar(null);
        senalAntes = senal;
        BloqueConBE.activa(level, worldPosition, energy.getEnergyStored() >= coste());
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    private void ejecutar(Player player) {
        if (!(level instanceof ServerLevel sl))
            return;
        int fe = coste();
        if (energy.getEnergyStored() < fe) {
            if (player != null)
                player.displayClientMessage(Component.literal("Le falta energía: necesita " + fe + " FE").withStyle(ChatFormatting.RED), true);
            return;
        }
        ServerLevel mundo = sl.getServer().overworld();
        switch (modo) {
            case 0 -> mundo.setWeatherParameters(24_000, 0, false, false);
            case 1 -> mundo.setWeatherParameters(0, 12_000, true, false);
            case 2 -> mundo.setWeatherParameters(0, 6_000, true, true);
            default -> {
                long t = mundo.getDayTime();
                long objetivo = t - t % 24_000 + (modo == 3 ? 1_000 : 13_000);
                if (objetivo <= t)
                    objetivo += 24_000;
                for (ServerLevel l : sl.getServer().getAllLevels())
                    l.setDayTime(objetivo);
            }
        }
        energy.consume(fe);
        setChanged();
        sendData();
        sl.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 1.4f);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2,
                worldPosition.getZ() + 0.5, 30, 0.3, 0.5, 0.3, 0.2);
        if (player != null)
            player.displayClientMessage(Component.literal(MODOS[modo] + ": hecho").withStyle(ChatFormatting.GREEN), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Controlador del clima").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Modo: " + MODOS[modo] + " (" + coste() + " FE)").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(energy.getEnergyStored() >= coste() ? "    Listo: agachado + clic derecho o redstone"
                : "    Cargando...").withStyle(energy.getEnergyStored() >= coste() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.putInt("Modo", modo);
        tag.putBoolean("Senal", senalAntes);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        modo = Math.floorMod(tag.getInt("Modo"), MODOS.length);
        senalAntes = tag.getBoolean("Senal");
    }
}
