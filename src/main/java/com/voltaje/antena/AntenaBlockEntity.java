package com.voltaje.antena;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class AntenaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 20_000;

    /**
     * Las antenas receptoras se apuntan aquí cada tick: mundo → canal → posición → último tick visto.
     * Si una antena deja de apuntarse (se rompe o se descarga), las emisoras dejan de verla.
     */
    private static final Map<Level, Map<Integer, Map<BlockPos, Long>>> RECEPTORAS = new WeakHashMap<>();

    private final EnergyStorage energy = new EnergyStorage(CAPACITY, CAPACITY, CAPACITY);
    private int canal = 1;
    private int ultimoEnvio = 0;
    private int syncTimer = 0;

    /** Lo que ven los cables: la emisora solo recibe, la receptora solo da. */
    private final IEnergyStorage vistaExterior = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) { return esEmisora() ? energy.receiveEnergy(max, sim) : 0; }
        public int extractEnergy(int max, boolean sim) { return esEmisora() ? 0 : energy.extractEnergy(max, sim); }
        public int getEnergyStored() { return energy.getEnergyStored(); }
        public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
        public boolean canExtract() { return !esEmisora(); }
        public boolean canReceive() { return esEmisora(); }
    };

    public AntenaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return vistaExterior;
    }

    public boolean esEmisora() {
        return getBlockState().getValue(AntenaBlock.EMISORA);
    }

    public void siguienteCanal(Player player) {
        canal = canal % 16 + 1;
        player.displayClientMessage(Component.literal("Canal " + canal).withStyle(ChatFormatting.AQUA), true);
        setChanged();
        sendData();
    }

    public void avisar(Player player, boolean emisora) {
        player.displayClientMessage(Component.literal(emisora ? "Antena emisora (manda energía)" : "Antena receptora (recibe energía)")
                .withStyle(emisora ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }

        if (esEmisora()) {
            enviar();
            return;
        }

        // Receptora: se apunta en la lista y suelta la energía por todas las caras
        RECEPTORAS.computeIfAbsent(level, l -> new HashMap<>())
                .computeIfAbsent(canal, c -> new HashMap<>())
                .put(worldPosition.immutable(), level.getGameTime());
        for (Direction side : Direction.values()) {
            if (energy.getEnergyStored() <= 0)
                break;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive())
                continue;
            int sent = target.receiveEnergy(energy.getEnergyStored(), false);
            energy.extractEnergy(sent, false);
        }
        setChanged();
    }

    private void enviar() {
        ultimoEnvio = 0;
        if (energy.getEnergyStored() <= 0)
            return;
        Map<BlockPos, Long> lista = RECEPTORAS.getOrDefault(level, Map.of()).getOrDefault(canal, Map.of());
        int range = VoltajeConfig.get(VoltajeConfig.ANTENA_RANGE);
        long now = level.getGameTime();
        List<AntenaBlockEntity> destinos = new ArrayList<>();
        lista.entrySet().removeIf(e -> now - e.getValue() > 5);
        for (BlockPos p : lista.keySet()) {
            if (range > 0 && p.distSqr(worldPosition) > (double) range * range)
                continue;
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof AntenaBlockEntity a && !a.esEmisora()
                    && a.canal == canal)
                destinos.add(a);
        }
        if (destinos.isEmpty())
            return;
        int restante = Math.min(energy.getEnergyStored(), VoltajeConfig.get(VoltajeConfig.ANTENA_MAX_TRANSFER));
        for (int i = 0; i < destinos.size() && restante > 0; i++) {
            int parte = Math.max(1, restante / (destinos.size() - i));
            int aceptado = destinos.get(i).energy.receiveEnergy(parte, false);
            restante -= aceptado;
            ultimoEnvio += aceptado;
        }
        energy.extractEnergy(ultimoEnvio, false);
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean emisora = esEmisora();
        tooltip.add(Component.literal("    Antena " + (emisora ? "emisora" : "receptora"))
                .withStyle(emisora ? ChatFormatting.RED : ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Canal: " + canal).withStyle(ChatFormatting.AQUA));
        if (emisora)
            tooltip.add(Component.literal("    Enviando: " + ultimoEnvio + " FE/t").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Canal", canal);
        compound.putInt("Envio", ultimoEnvio);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        int e = compound.getInt("Energy");
        energy.extractEnergy(energy.getEnergyStored(), false);
        energy.receiveEnergy(e, false);
        canal = Math.max(1, compound.getInt("Canal"));
        ultimoEnvio = compound.getInt("Envio");
    }
}
