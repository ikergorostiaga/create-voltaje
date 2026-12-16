package com.voltaje.cable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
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
 * Lo que ven las máquinas al mirar un cable: algo que acepta energía.
 * Toda la energía que entra se reparte en el momento entre las máquinas de la red que la acepten.
 */
public class CableEnergyHandler implements IEnergyStorage {


    /**
     * Redes que están repartiendo energía ahora mismo. Evita bucles infinitos si la energía
     * vuelve a la misma red, pero deja pasar a otra red distinta (por ejemplo, a través de un medidor).
     */
    private static final ThreadLocal<Set<Set<BlockPos>>> ACTIVE =
            ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

    private final Level level;
    private final BlockPos pos;
    @Nullable
    private final Direction side;

    public CableEnergyHandler(Level level, BlockPos pos, @Nullable Direction side) {
        this.level = level;
        this.pos = pos;
        this.side = side;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (level.isClientSide || maxReceive <= 0)
            return 0;
        Set<BlockPos> network = CableNetwork.get(level, pos);
        if (!ACTIVE.get().add(network))
            return 0;
        try {
            BlockPos source = side == null ? null : pos.relative(side);
            List<IEnergyStorage> targets = new ArrayList<>();
            for (BlockPos cable : network) {
                for (Direction d : Direction.values()) {
                    BlockPos other = cable.relative(d);
                    if (other.equals(source) || level.getBlockState(other).getBlock() instanceof CableBlock)
                        continue;
                    IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, other, d.getOpposite());
                    if (target != null && target.canReceive())
                        targets.add(target);
                }
            }
            if (targets.isEmpty())
                return 0;

            // Primera vuelta: a partes iguales. Segunda vuelta: lo que sobre, al que aún quepa.
            int remaining = Math.min(maxReceive, limit());
            int total = 0;
            for (int i = 0; i < targets.size() && remaining > 0; i++) {
                int share = Math.max(1, remaining / (targets.size() - i));
                int accepted = targets.get(i).receiveEnergy(share, simulate);
                remaining -= accepted;
                total += accepted;
            }
            for (IEnergyStorage target : targets) {
                if (remaining <= 0)
                    break;
                int accepted = target.receiveEnergy(remaining, simulate);
                remaining -= accepted;
                total += accepted;
            }
            return total;
        } finally {
            ACTIVE.get().remove(network);
        }
    }

    /** Cuánto deja pasar el cable por el que entra la energía. */
    private int limit() {
        return level.getBlockState(pos).getBlock() instanceof CableBlock c ? c.getMaxTransfer()
                : VoltajeConfig.get(VoltajeConfig.CABLE_MAX_TRANSFER);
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
        return limit();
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
