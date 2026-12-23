package com.voltaje.defensa.senuelo;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Señuelo: proyecta un holograma y los enemigos que pasan cerca van a por él. Cada golpe le quita energía. */
public class SenueloBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    public static final int RADIO = 24;
    private static final int FE_POR_TICK = 20, FE_POR_GOLPE = 400;

    /** Los que están encendidos en cada mundo. */
    private static final Map<Level, Set<BlockPos>> ACTIVOS = new WeakHashMap<>();

    private final MotorEnergyStorage energy = new MotorEnergyStorage(50_000, 5_000);
    private boolean encendido = true;
    /** Solo en el cliente: cuándo le dieron el último golpe (el holograma parpadea). */
    private int golpe = -100;
    /** Ticks de este bloque en el juego del jugador (la hora del mundo está parada en Ponder). */
    private int reloj = 0;

    public SenueloBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** El señuelo encendido más cercano a ese sitio, o null. */
    @Nullable
    static BlockPos cercano(Level level, BlockPos pos) {
        Set<BlockPos> s = ACTIVOS.get(level);
        if (s == null || s.isEmpty())
            return null;
        BlockPos mejor = null;
        double d = RADIO * RADIO;
        for (BlockPos p : s)
            if (p.distSqr(pos) < d) {
                mejor = p;
                d = p.distSqr(pos);
            }
        return mejor;
    }

    static boolean encendido(Level level, BlockPos pos) {
        Set<BlockPos> s = ACTIVOS.get(level);
        return s != null && s.contains(pos);
    }

    private void apuntar(boolean on) {
        Set<BlockPos> s = ACTIVOS.computeIfAbsent(level, l -> new HashSet<>());
        if (on)
            s.add(worldPosition);
        else
            s.remove(worldPosition);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            reloj++;
            return;
        }
        boolean on = encendido && !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= FE_POR_TICK;
        if (on)
            energy.consume(FE_POR_TICK);
        BloqueConBE.activa(level, worldPosition, on);
        apuntar(on);
        if (level.getGameTime() % 10 == 0) {
            setChanged();
            sendData();
        }
    }

    /** Un enemigo golpea el holograma. */
    void golpear() {
        if (!(level instanceof ServerLevel server))
            return;
        energy.consume(FE_POR_GOLPE);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.5, worldPosition.getZ() + 0.5,
                10, 0.3, 0.5, 0.3, 0.1);
        level.playSound(null, worldPosition, DefensaRegistro.SON_CALAMBRE.get(), SoundSource.BLOCKS, 0.4f, 1.6f);
        server.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1)
            return super.triggerEvent(id, param);
        if (level != null)
            golpe = reloj;
        return true;
    }

    public float tiempo(float pt) {
        return reloj + pt;
    }

    /** Cuántos ticks hace del último golpe. */
    public float edadGolpe(float pt) {
        return reloj - golpe + pt;
    }

    @Override
    public void usar(Player player, boolean agachado) {
        encendido = !encendido;
        player.displayClientMessage(Component.literal(encendido ? "Señuelo encendido" : "Señuelo apagado")
                .withStyle(encendido ? ChatFormatting.GREEN : ChatFormatting.GOLD), true);
        setChanged();
        sendData();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null && !level.isClientSide)
            apuntar(false);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        boolean on = getBlockState().getValue(BloqueConBE.ACTIVA);
        tooltip.add(Component.literal("    Señuelo").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(on ? "    Atrayendo enemigos (" + RADIO + " bloques)" : !encendido ? "    Apagado"
                : level != null && level.hasNeighborSignal(worldPosition) ? "    Apagado por redstone" : "    Sin energía")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putBoolean("Encendido", encendido);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        encendido = !tag.contains("Encendido") || tag.getBoolean("Encendido");
    }
}
