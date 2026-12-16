package com.voltaje.creativa;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class BateriaCreativaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    /** FE por tick que empuja por cada cara. */
    public static final int OUTPUT = 1_000_000;

    private static final IEnergyStorage INFINITA = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) { return max; }
        public int extractEnergy(int max, boolean sim) { return max; }
        public int getEnergyStored() { return Integer.MAX_VALUE; }
        public int getMaxEnergyStored() { return Integer.MAX_VALUE; }
        public boolean canExtract() { return true; }
        public boolean canReceive() { return true; }
    };

    public BateriaCreativaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return INFINITA;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        for (Direction side : Direction.values()) {
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            // No se empuja a otra batería creativa (sería un bucle sin sentido)
            if (target == null || target == INFINITA || !target.canReceive())
                continue;
            target.receiveEnergy(OUTPUT, false);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Batería creativa").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("    Energía infinita").withStyle(ChatFormatting.GRAY));
        return true;
    }
}
