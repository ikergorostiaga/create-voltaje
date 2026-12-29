package com.voltaje.neon;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class NeonBlockEntity extends SmartBlockEntity implements TieneEnergia {

    private final MotorEnergyStorage energy = new MotorEnergyStorage(400, 400);
    private int timer = 0;
    /** Ticks seguidos sin energía (se apaga a los 10, para que no parpadee). */
    private int sinEnergia = 100;
    /** Los de las ruinas están pinchados en alguna red: alumbran siempre y no gastan. Al romperlos, se acabó. */
    private boolean pinchado = false;

    public NeonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.NEON_FE_PER_TICK);
        boolean luz = pinchado || energy.getEnergyStored() >= fe;
        if (luz) {
            if (!pinchado)
                energy.consume(fe);
            sinEnergia = 0;
        } else if (sinEnergia < 100)
            sinEnergia++;
        boolean encendido = sinEnergia < 10;
        // Reparte con los tubos de neón vecinos, para que un letrero entero se encienda con un solo cable
        if (++timer >= 2 && !pinchado) {
            timer = 0;
            for (Direction d : Direction.values()) {
                if (level.getBlockEntity(worldPosition.relative(d)) instanceof NeonBlockEntity otro) {
                    int dif = energy.getEnergyStored() - otro.energy.getEnergyStored();
                    if (dif > 2) {
                        int n = otro.energy.receiveEnergy(dif / 2, false);
                        energy.consume(n);
                    }
                }
            }
        }
        BlockState st = getBlockState();
        if (st.hasProperty(NeonBlock.ENCENDIDO) && st.getValue(NeonBlock.ENCENDIDO) != encendido)
            level.setBlock(worldPosition, st.setValue(NeonBlock.ENCENDIDO, encendido), Block.UPDATE_CLIENTS);
        setChanged();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        if (pinchado)
            tag.putBoolean("Pinchado", true);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        pinchado = tag.getBoolean("Pinchado");
    }
}
