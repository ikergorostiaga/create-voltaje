package com.voltaje.terminal;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.bateria.BateriaBlockEntity;
import com.voltaje.cable.CableBlock;
import com.voltaje.cable.CableNetwork;
import com.voltaje.creativa.BateriaCreativaBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Cada segundo mira la red de cables que tiene pegada y cuenta baterías, energía y aparatos. */
public class TerminalBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int HISTORIA = 40;

    // Lo que se enseña (se manda al cliente)
    public int cables, baterias, aparatos;
    public boolean creativa;
    public long almacenado, capacidad;
    /** FE/t que entran y salen de las baterías (media del último segundo). */
    public int entra, sale;
    /** Neto de cada uno de los últimos 40 segundos (el más nuevo al final). */
    public final int[] historia = new int[HISTORIA];

    private final Map<BlockPos, Integer> antes = new HashMap<>();
    private int timer = 0;

    public TerminalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer < 20)
            return;
        timer = 0;
        medir();
        sendData();
    }

    private void medir() {
        Set<BlockPos> red = new HashSet<>();
        for (Direction d : Direction.values()) {
            BlockPos n = worldPosition.relative(d);
            if (level.getBlockState(n).getBlock() instanceof CableBlock && !red.contains(n))
                red.addAll(CableNetwork.get(level, n));
        }
        // Lo que hay pegado a los cables (y al propio terminal)
        Set<BlockPos> pegados = new HashSet<>();
        for (BlockPos c : red)
            for (Direction d : Direction.values()) {
                BlockPos n = c.relative(d);
                if (!red.contains(n) && !n.equals(worldPosition))
                    pegados.add(n.immutable());
            }
        for (Direction d : Direction.values()) {
            BlockPos n = worldPosition.relative(d);
            if (!red.contains(n))
                pegados.add(n.immutable());
        }
        int nb = 0, na = 0;
        long alm = 0, cap = 0;
        long in = 0, out = 0;
        boolean infinita = false;
        Map<BlockPos, Integer> ahora = new HashMap<>();
        for (BlockPos p : pegados) {
            BlockEntity be = level.getBlockEntity(p);
            if (be == null || be == this)
                continue;
            if (be instanceof BateriaCreativaBlockEntity) {
                nb++;
                infinita = true;
                continue;
            }
            if (be instanceof BateriaBlockEntity bat) {
                IEnergyStorage e = bat.getEnergyStorage(null);
                nb++;
                alm += e.getEnergyStored();
                cap += e.getMaxEnergyStored();
                ahora.put(p, e.getEnergyStored());
                Integer prev = antes.get(p);
                if (prev != null) {
                    int delta = e.getEnergyStored() - prev;
                    if (delta > 0)
                        in += delta;
                    else
                        out -= delta;
                }
                continue;
            }
            if (be instanceof TieneEnergia || level.getCapability(Capabilities.EnergyStorage.BLOCK, p, null) != null)
                na++;
        }
        antes.clear();
        antes.putAll(ahora);
        cables = red.size();
        baterias = nb;
        aparatos = na;
        creativa = infinita;
        almacenado = alm;
        capacidad = cap;
        entra = (int) (in / 20);
        sale = (int) (out / 20);
        System.arraycopy(historia, 1, historia, 0, HISTORIA - 1);
        historia[HISTORIA - 1] = entra - sale;
    }

    /** Texto con el tiempo que falta para llenarse o vaciarse. */
    public String tiempo() {
        int neto = entra - sale;
        if (creativa || neto == 0 || capacidad == 0)
            return "";
        long ticks = neto > 0 ? (capacidad - almacenado) / neto : almacenado / -neto;
        long s = ticks / 20;
        String t = s >= 3600 ? (s / 3600) + " h " + (s % 3600 / 60) + " min" : s >= 60 ? (s / 60) + " min " + (s % 60) + " s" : s + " s";
        return neto > 0 ? "Llena en " + t : "Vacía en " + t;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Terminal de energía").withStyle(ChatFormatting.WHITE));
        if (cables == 0 && baterias == 0) {
            tooltip.add(Component.literal("    Ponle un cable al lado").withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        tooltip.add(Component.literal("    Baterías: " + baterias + (creativa ? " (una creativa)" : "")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + almacenado + " / " + capacidad + " FE").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Entra: " + entra + " FE/t   Sale: " + sale + " FE/t").withStyle(ChatFormatting.GRAY));
        String t = tiempo();
        if (!t.isEmpty())
            tooltip.add(Component.literal("    " + t).withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        tag.putInt("Cables", cables);
        tag.putInt("Baterias", baterias);
        tag.putInt("Aparatos", aparatos);
        tag.putBoolean("Creativa", creativa);
        tag.putLong("Almacenado", almacenado);
        tag.putLong("Capacidad", capacidad);
        tag.putInt("Entra", entra);
        tag.putInt("Sale", sale);
        tag.putIntArray("Historia", historia);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        cables = tag.getInt("Cables");
        baterias = tag.getInt("Baterias");
        aparatos = tag.getInt("Aparatos");
        creativa = tag.getBoolean("Creativa");
        almacenado = tag.getLong("Almacenado");
        capacidad = tag.getLong("Capacidad");
        entra = tag.getInt("Entra");
        sale = tag.getInt("Sale");
        int[] h = tag.getIntArray("Historia");
        if (h.length == HISTORIA)
            System.arraycopy(h, 0, historia, 0, HISTORIA);
    }
}
