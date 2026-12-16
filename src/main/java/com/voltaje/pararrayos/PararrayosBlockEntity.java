package com.voltaje.pararrayos;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.display.Formato;
import com.voltaje.solar.PanelSolarBlockEntity.SolarEnergy;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class PararrayosBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private final SolarEnergy energy = new SolarEnergy(VoltajeConfig.get(VoltajeConfig.PARARRAYOS_CAPACITY));
    private boolean rodPowered = false;
    private int rayos = 0;
    private int syncTimer = 0;

    public PararrayosBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private boolean tienePararrayos() {
        return level != null && level.getBlockState(worldPosition.above()).is(Blocks.LIGHTNING_ROD);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;

        BlockPos rod = worldPosition.above();
        BlockState rodState = level.getBlockState(rod);
        boolean hasRod = rodState.is(Blocks.LIGHTNING_ROD);

        // ¿Ha caído un rayo? El pararrayos se enciende (POWERED) durante un momento.
        boolean powered = hasRod && rodState.getValue(LightningRodBlock.POWERED);
        if (powered && !rodPowered) {
            energy.generate(VoltajeConfig.get(VoltajeConfig.PARARRAYOS_FE_PER_RAYO));
            rayos++;
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.3);
            sendData();
        }
        rodPowered = powered;

        // En las tormentas atrae rayos de vez en cuando
        int cada = VoltajeConfig.get(VoltajeConfig.PARARRAYOS_TICKS_ENTRE_RAYOS);
        if (hasRod && cada > 0 && server.isThundering() && server.canSeeSky(rod.above())
                && server.random.nextInt(cada) == 0) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
            if (bolt != null) {
                bolt.moveTo(Vec3.atBottomCenterOf(rod.above()));
                server.addFreshEntity(bolt);
            }
        }

        // Suelta la energía por los lados y por abajo
        int max = VoltajeConfig.get(VoltajeConfig.PARARRAYOS_SALIDA);
        for (Direction side : Direction.values()) {
            if (side == Direction.UP || energy.getEnergyStored() <= 0)
                continue;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive())
                continue;
            int sent = target.receiveEnergy(Math.min(max, energy.getEnergyStored()), false);
            energy.extractEnergy(sent, false);
        }

        boolean cargado = energy.getEnergyStored() > 0;
        BlockState state = getBlockState();
        if (state.getValue(PararrayosBlock.CARGADO) != cargado)
            level.setBlockAndUpdate(worldPosition, state.setValue(PararrayosBlock.CARGADO, cargado));
        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Pararrayos eléctrico").withStyle(ChatFormatting.WHITE));
        if (!tienePararrayos())
            tooltip.add(Component.literal("    Pon un pararrayos de cobre encima").withStyle(ChatFormatting.RED));
        else if (level != null && level.isThundering())
            tooltip.add(Component.literal("    ¡Tormenta! Atrayendo rayos...").withStyle(ChatFormatting.YELLOW));
        else
            tooltip.add(Component.literal("    Esperando una tormenta").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Rayos recogidos: " + rayos).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Energía: " + Formato.miles(energy.getEnergyStored()) + " / "
                + Formato.miles(energy.getMaxEnergyStored()) + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Rayos", rayos);
        compound.putBoolean("RodPowered", rodPowered);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        rayos = compound.getInt("Rayos");
        rodPowered = compound.getBoolean("RodPowered");
    }
}
