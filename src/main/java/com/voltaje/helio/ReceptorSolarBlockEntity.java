package com.voltaje.helio;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.voltaje.VoltajeConfig;
import com.voltaje.generador.GeneradorSimple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Receptor de la torre solar: los espejos de alrededor le mandan la luz del sol y la convierte en energía. */
public class ReceptorSolarBlockEntity extends GeneradorSimple {

    /** Receptores de cada mundo, para que los espejos los encuentren. */
    private static final Map<Level, Set<BlockPos>> RECEPTORES = new WeakHashMap<>();

    /** Espejo -> último tick en el que apuntó aquí. */
    private final Map<BlockPos, Long> espejos = new HashMap<>();
    private int numEspejos = 0;

    public ReceptorSolarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000);
    }

    public static Set<BlockPos> receptores(Level level) {
        return RECEPTORES.computeIfAbsent(level, l -> new HashSet<>());
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide)
            receptores(level).add(worldPosition);
        super.tick();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null)
            receptores(level).remove(worldPosition);
    }

    public void reportar(BlockPos espejo) {
        if (level != null)
            espejos.put(espejo.immutable(), level.getGameTime());
    }

    @Override
    protected int calcular() {
        long ahora = level.getGameTime();
        espejos.values().removeIf(t -> ahora - t > 140);
        numEspejos = Math.min(espejos.size(), VoltajeConfig.get(VoltajeConfig.HELIO_MAX_ESPEJOS));
        return numEspejos * VoltajeConfig.get(VoltajeConfig.HELIO_FE_POR_ESPEJO);
    }

    @Override
    protected String nombre() {
        return "Receptor solar (" + numEspejos + " espejos)";
    }

    @Override
    protected String motivoParado() {
        return "Ningún espejo le da luz (hace falta sol y que lo vean)";
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Espejos", numEspejos);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        numEspejos = tag.getInt("Espejos");
    }
}
