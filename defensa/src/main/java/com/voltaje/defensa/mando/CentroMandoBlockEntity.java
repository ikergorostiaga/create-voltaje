package com.voltaje.defensa.mando;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Centro de mando: junta en una pantalla todas las torretas que hay a menos de 48 bloques, para verlas y manejarlas. */
public class CentroMandoBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, TieneEnergia, BloqueDefensa.ConPantalla, BloqueDefensa.ConSenal {

    public static final int RADIO = 48;
    private static final int FE_POR_TICK = 5, MAXIMO = 64;

    /** Una torreta tal y como se ve en la lista. */
    public record Ficha(BlockPos pos, int estado, int modo, boolean encendida, int energia, int municion) {
    }

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 2_000);
    private List<Ficha> fichas = new ArrayList<>();
    private boolean problema = false;

    public CentroMandoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    private List<TorretaBase> torretas() {
        List<TorretaBase> l = new ArrayList<>();
        if (level == null)
            return l;
        ChunkPos c0 = new ChunkPos(worldPosition.offset(-RADIO, 0, -RADIO)), c1 = new ChunkPos(worldPosition.offset(RADIO, 0, RADIO));
        for (int x = c0.x; x <= c1.x; x++)
            for (int z = c0.z; z <= c1.z; z++) {
                if (!level.hasChunk(x, z))
                    continue;
                for (BlockEntity be : level.getChunk(x, z).getBlockEntities().values())
                    if (be instanceof TorretaBase t && t.getBlockPos().distSqr(worldPosition) <= RADIO * RADIO && l.size() < MAXIMO)
                        l.add(t);
            }
        l.sort(java.util.Comparator.comparingDouble(t -> t.getBlockPos().distSqr(worldPosition)));
        return l;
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
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 20) == 0)
            repasar(on);
    }

    private void repasar(boolean on) {
        List<Ficha> l = new ArrayList<>();
        boolean mal = false;
        if (on)
            for (TorretaBase t : torretas()) {
                int e = t.getEstado();
                l.add(new Ficha(t.getBlockPos(), e, t.getModo(), t.estaEncendida(),
                        (int) (100L * t.getEnergiaGui() / Math.max(1, t.getCapacidadGui())), Math.min(9999, t.disparos())));
                mal |= e == TorretaBase.SIN_ENERGIA || e == TorretaBase.SIN_MUNICION;
            }
        fichas = l;
        if (mal != problema) {
            problema = mal;
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
        setChanged();
        sendData();
    }

    /** Lo que se pide desde la pantalla (en el servidor). Sin torreta, vale para todas. */
    public void orden(BlockPos torreta, int accion) {
        if (!encendido())
            return;
        for (TorretaBase t : torretas()) {
            if (torreta != null && !t.getBlockPos().equals(torreta))
                continue;
            switch (accion) {
                case MandoPayload.ENCENDER -> t.encender(true);
                case MandoPayload.APAGAR -> t.encender(false);
                case MandoPayload.MODO -> t.siguienteModo();
                default -> {
                }
            }
        }
        repasar(true);
    }

    /** Señal de redstone cuando a alguna torreta le falta energía o munición. */
    @Override
    public int senal() {
        return problema ? 15 : 0;
    }

    @Override
    public void abrirPantalla() {
        com.voltaje.defensa.client.CentroMandoScreen.abrir(this);
    }

    public List<Ficha> getFichas() {
        return fichas;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Centro de mando").withStyle(ChatFormatting.WHITE));
        if (!encendido())
            tooltip.add(Component.literal("    Sin energía").withStyle(ChatFormatting.RED));
        else {
            tooltip.add(Component.literal("    " + fichas.size() + " torretas a menos de " + RADIO + " bloques").withStyle(ChatFormatting.GREEN));
            if (problema)
                tooltip.add(Component.literal("    A alguna le falta energía o munición").withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE ("
                + FE_POR_TICK + " FE/t)").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putBoolean("Problema", problema);
        if (!clientPacket)
            return;
        tag.putLongArray("Donde", fichas.stream().mapToLong(f -> f.pos().asLong()).toArray());
        int[] d = new int[fichas.size() * 3];
        for (int i = 0; i < fichas.size(); i++) {
            Ficha f = fichas.get(i);
            d[i * 3] = f.estado() | f.modo() << 4 | (f.encendida() ? 1 << 8 : 0);
            d[i * 3 + 1] = f.energia();
            d[i * 3 + 2] = f.municion();
        }
        tag.putIntArray("Datos", d);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        problema = tag.getBoolean("Problema");
        if (!clientPacket)
            return;
        long[] p = tag.getLongArray("Donde");
        int[] d = tag.getIntArray("Datos");
        List<Ficha> l = new ArrayList<>();
        for (int i = 0; i < p.length && i * 3 + 2 < d.length; i++)
            l.add(new Ficha(BlockPos.of(p[i]), Math.floorMod(d[i * 3] & 15, TorretaBase.ESTADOS.length), d[i * 3] >> 4 & 15,
                    (d[i * 3] >> 8 & 1) == 1, d[i * 3 + 1], d[i * 3 + 2]));
        fichas = l;
    }
}
