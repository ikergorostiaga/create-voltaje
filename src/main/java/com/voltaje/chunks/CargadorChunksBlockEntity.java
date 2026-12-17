package com.voltaje.chunks;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Mantiene cargados los chunks de alrededor (aunque no haya nadie cerca) mientras tenga energía.
 * Gasta FE por cada chunk. Con redstone se apaga.
 */
public class CargadorChunksBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 200_000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 20_000);
    /** Radio elegido por el jugador (0 = solo su chunk, 1 = 3x3, 2 = 5x5...). */
    private int radio = 1;
    /** Radio que está cargado ahora mismo (-1 = nada). */
    private int forzado = -1;
    /** Por qué está apagado (para las gafas). */
    private boolean porRedstone = false;

    public CargadorChunksBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int radio() {
        return Math.min(radio, VoltajeConfig.get(VoltajeConfig.CARGADOR_CHUNKS_RADIO_MAX));
    }

    public static int lado(int radio) {
        return 2 * radio + 1;
    }

    /** FE por tick que gasta con el radio elegido. */
    public int consumo() {
        int l = lado(radio());
        return l * l * VoltajeConfig.get(VoltajeConfig.CARGADOR_CHUNKS_FE_POR_CHUNK);
    }

    /** Pasa al siguiente tamaño (vuelve a 1 chunk al llegar al máximo). Devuelve el nuevo radio. */
    public int siguienteRadio() {
        int max = VoltajeConfig.get(VoltajeConfig.CARGADOR_CHUNKS_RADIO_MAX);
        radio = radio() >= max ? 0 : radio() + 1;
        setChanged();
        sendData();
        return radio;
    }

    public boolean cargando() {
        return forzado >= 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel sl))
            return;
        porRedstone = level.hasNeighborSignal(worldPosition);
        int coste = consumo();
        boolean deberia;
        if (porRedstone)
            deberia = false;
        else if (cargando())
            deberia = energy.getEnergyStored() >= coste;
        else
            // Para encenderse pide un segundo de energía, así no parpadea
            deberia = energy.getEnergyStored() >= Math.max(coste, coste * 20);

        if (deberia) {
            energy.consume(coste);
            if (forzado != radio())
                cambiar(sl, radio());
        } else if (cargando()) {
            cambiar(sl, -1);
        }

        BlockState st = getBlockState();
        if (st.hasProperty(CargadorChunksBlock.ACTIVA) && st.getValue(CargadorChunksBlock.ACTIVA) != cargando())
            level.setBlock(worldPosition, st.setValue(CargadorChunksBlock.ACTIVA, cargando()), 3);
        if (level.getGameTime() % 10 == 0)
            sendData();
        setChanged();
    }

    /** Suelta los chunks que tenía y carga los del nuevo radio (-1 = ninguno). */
    private void cambiar(ServerLevel sl, int nuevo) {
        int cx = worldPosition.getX() >> 4, cz = worldPosition.getZ() >> 4;
        if (forzado >= 0)
            for (int dx = -forzado; dx <= forzado; dx++)
                for (int dz = -forzado; dz <= forzado; dz++)
                    CargaChunks.CONTROLADOR.forceChunk(sl, worldPosition, cx + dx, cz + dz, false, true);
        if (nuevo >= 0)
            for (int dx = -nuevo; dx <= nuevo; dx++)
                for (int dz = -nuevo; dz <= nuevo; dz++)
                    CargaChunks.CONTROLADOR.forceChunk(sl, worldPosition, cx + dx, cz + dz, true, true);
        forzado = nuevo;
        setChanged();
    }

    /** Al romper el bloque: deja de cargar todo. */
    public void liberar() {
        if (level instanceof ServerLevel sl && forzado >= 0)
            cambiar(sl, -1);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Cargador de chunks").withStyle(ChatFormatting.WHITE));
        int l = lado(radio());
        if (cargando())
            tooltip.add(Component.literal("    Cargando " + l + "x" + l + " chunks").withStyle(ChatFormatting.GREEN));
        else if (porRedstone)
            tooltip.add(Component.literal("    Apagado por redstone").withStyle(ChatFormatting.DARK_GRAY));
        else
            tooltip.add(Component.literal("    Sin energía (" + l + "x" + l + " chunks)").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Consumo: " + consumo() + " FE/t").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Radio", radio);
        tag.putInt("Forzado", forzado);
        tag.putBoolean("Redstone", porRedstone);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        radio = tag.contains("Radio") ? tag.getInt("Radio") : 1;
        forzado = tag.contains("Forzado") ? tag.getInt("Forzado") : -1;
        porRedstone = tag.getBoolean("Redstone");
    }
}
