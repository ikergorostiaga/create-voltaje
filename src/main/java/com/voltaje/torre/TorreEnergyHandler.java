package com.voltaje.torre;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Lo que ven los cables al mirar una torre: algo que acepta energía y la reparte al momento entre todo lo que
 * esté pegado a cualquier torre de la línea (menos por donde ha entrado). No guarda nada.
 */
public class TorreEnergyHandler implements IEnergyStorage {

    /** Torres que están repartiendo ahora mismo, para que la energía no dé vueltas en círculo. */
    private static final ThreadLocal<Set<BlockPos>> ACTIVAS = ThreadLocal.withInitial(HashSet::new);

    private final Level level;
    private final BlockPos pos;
    @Nullable
    private final Direction side;

    public TorreEnergyHandler(Level level, BlockPos pos, @Nullable Direction side) {
        this.level = level;
        this.pos = pos;
        this.side = side;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (level == null || level.isClientSide || maxReceive <= 0 || ACTIVAS.get().contains(pos))
            return 0;
        Set<BlockPos> red = TorreRed.get(level, pos);
        ACTIVAS.get().addAll(red);
        try {
            List<IEnergyStorage> destinos = new ArrayList<>();
            for (BlockPos t : red)
                for (Direction d : Direction.values()) {
                    if (t.equals(pos) && d == side)
                        continue;
                    BlockPos otro = t.relative(d);
                    if (red.contains(otro) || level.getBlockState(otro).getBlock() instanceof TorreBlock)
                        continue;
                    IEnergyStorage e = level.getCapability(Capabilities.EnergyStorage.BLOCK, otro, d.getOpposite());
                    if (e != null && e.canReceive())
                        destinos.add(e);
                }
            if (destinos.isEmpty())
                return 0;
            int queda = Math.min(maxReceive, VoltajeConfig.get(VoltajeConfig.TORRE_MAX_TRANSFER));
            int total = 0;
            for (int i = 0; i < destinos.size() && queda > 0; i++) {
                int parte = Math.max(1, queda / (destinos.size() - i));
                int ok = destinos.get(i).receiveEnergy(parte, simulate);
                queda -= ok;
                total += ok;
            }
            for (IEnergyStorage e : destinos) {
                if (queda <= 0)
                    break;
                int ok = e.receiveEnergy(queda, simulate);
                queda -= ok;
                total += ok;
            }
            return total;
        } finally {
            ACTIVAS.get().removeAll(red);
        }
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return 0;
    }

    @Override
    public int getMaxEnergyStored() {
        return VoltajeConfig.get(VoltajeConfig.TORRE_MAX_TRANSFER);
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
