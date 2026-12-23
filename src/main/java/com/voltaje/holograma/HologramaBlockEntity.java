package com.voltaje.holograma;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Mesa holográfica: con energía, enseña encima una maqueta de alrededor hecha con los bloques de verdad. Clic derecho
 * cambia entre el terreno y el subsuelo (cuevas y minerales debajo de la mesa), y agachado + clic derecho acerca o aleja.
 * El dibujo lo hace {@link com.voltaje.client.HologramaRenderer} con lo que el jugador tiene cargado.
 */
public class HologramaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    public static final String[] MODOS = { "Terreno", "Subsuelo: cuevas y minerales" };

    /** Cuántos bloques enseña a cada lado de la mesa, según el zoom. */
    public static final int[] RADIOS = { 8, 14, 24, 40 };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(50_000, 5_000);
    private int modo = 0;
    private int zoom = 1;
    private boolean encendida = false;
    private int syncTimer = 0;

    /** Lo que se dibuja (solo en el juego del jugador): lo guarda el renderizador y se suelta al quitar la mesa. */
    public AutoCloseable cache;

    public HologramaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int modo() {
        return modo;
    }

    public int zoom() {
        return zoom;
    }

    public int radio() {
        return RADIOS[zoom];
    }

    public boolean encendida() {
        return encendida;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.HOLOGRAMA_FE);
        boolean antes = encendida;
        encendida = !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= fe;
        if (encendida && fe > 0) {
            energy.consume(fe);
            setChanged();
        }
        if (antes != encendida) {
            BloqueConBE.activa(level, worldPosition, encendida);
            sendData();
        }
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    private String lado() {
        int l = 2 * radio() + 1;
        return "se ven " + l + "x" + l + " bloques";
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (cache != null) {
            try {
                cache.close();
            } catch (Exception e) {
                // no pasa nada: ya estaba suelto
            }
            cache = null;
        }
    }

    @Override
    public void usar(Player player, boolean agachado) {
        if (agachado)
            zoom = (zoom + 1) % RADIOS.length;
        else
            modo = (modo + 1) % MODOS.length;
        player.displayClientMessage(Component.literal("Mesa holográfica: " + (agachado ? lado() : MODOS[modo])).withStyle(ChatFormatting.AQUA), true);
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.4f, 1.8f);
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Mesa holográfica").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    " + MODOS[modo] + ", " + lado()).withStyle(ChatFormatting.AQUA));
        if (!encendida)
            tooltip.add(Component.literal(level != null && level.hasNeighborSignal(worldPosition) ? "    Apagada por redstone" : "    Sin energía")
                    .withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Clic derecho: cambiar de modo").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Agachado + clic derecho: acercar o alejar").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Modo", modo);
        tag.putInt("Zoom", zoom);
        tag.putBoolean("Encendida", encendida);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        modo = Math.floorMod(tag.getInt("Modo"), MODOS.length);
        zoom = tag.contains("Zoom") ? Math.floorMod(tag.getInt("Zoom"), RADIOS.length) : 1;
        encendida = tag.getBoolean("Encendida");
    }
}
