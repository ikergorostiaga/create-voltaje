package com.voltaje.inhibidor;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Inhibidor de explosiones: mientras tiene energía, las explosiones (creepers, TNT, ghasts...) no rompen bloques a
 * menos de 16 bloques de él. Cada explosión que para gasta un buen golpe de energía. Con redstone se apaga.
 */
public class InhibidorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    /** Los inhibidores encendidos de cada mundo (para mirarlos rápido cuando hay una explosión). */
    private static final Map<Level, Set<BlockPos>> ACTIVOS = new WeakHashMap<>();

    private final MotorEnergyStorage energy = new MotorEnergyStorage(500_000, 20_000);
    private boolean activo = false;
    private int syncTimer = 0;

    public InhibidorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static Set<BlockPos> activos(Level level) {
        Set<BlockPos> s = ACTIVOS.get(level);
        return s == null ? Collections.emptySet() : s;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public static int radio() {
        return VoltajeConfig.get(VoltajeConfig.INHIBIDOR_RADIO);
    }

    public boolean activo() {
        return activo;
    }

    /** Paga una explosión parada. */
    public void pagarExplosion() {
        int fe = VoltajeConfig.get(VoltajeConfig.INHIBIDOR_FE_EXPLOSION);
        energy.consume(Math.min(fe, energy.getEnergyStored()));
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel))
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.INHIBIDOR_FE_TICK);
        boolean ahora = !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= Math.max(fe, 1);
        if (ahora && fe > 0) {
            energy.consume(fe);
            setChanged();
        }
        Set<BlockPos> set = ACTIVOS.computeIfAbsent(level, l -> new HashSet<>());
        if (ahora)
            set.add(worldPosition.immutable());
        else
            set.remove(worldPosition);
        if (ahora != activo) {
            activo = ahora;
            BloqueConBE.activa(level, worldPosition, activo);
            sendData();
        }
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null) {
            Set<BlockPos> set = ACTIVOS.get(level);
            if (set != null)
                set.remove(worldPosition);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Inhibidor de explosiones").withStyle(ChatFormatting.WHITE));
        if (activo)
            tooltip.add(Component.literal("    Protegiendo " + radio() + " bloques a la redonda").withStyle(ChatFormatting.GREEN));
        else if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    Apagado por redstone").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Sin energía: no protege").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putBoolean("Activo", activo);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        activo = tag.getBoolean("Activo");
    }
}
