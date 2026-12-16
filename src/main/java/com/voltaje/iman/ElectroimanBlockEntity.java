package com.voltaje.iman;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class ElectroimanBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, com.voltaje.TieneEnergia {

    public static final int CAPACITY = 10_000;
    /** Primero prueba a meter en el inventario de abajo, luego en los lados y arriba. */
    private static final Direction[] ORDER = { Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST,
            Direction.WEST, Direction.UP };

    private final MagnetEnergy energy = new MagnetEnergy(CAPACITY);
    private boolean active = false;
    private int collected = 0;
    private int syncTimer = 0;

    public ElectroimanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }

        int cost = VoltajeConfig.get(VoltajeConfig.IMAN_FE_PER_TICK);
        active = !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= cost;
        if (!active)
            return;
        energy.consume(cost);
        setChanged();

        int range = VoltajeConfig.get(VoltajeConfig.IMAN_RANGE);
        Vec3 center = Vec3.atCenterOf(worldPosition);
        for (ItemEntity item : server.getEntitiesOfClass(ItemEntity.class, new AABB(worldPosition).inflate(range),
                e -> e.isAlive() && !e.getItem().isEmpty())) {
            Vec3 toMagnet = center.subtract(item.position());
            double dist = toMagnet.length();
            if (dist < 1.6) {
                tryStore(item);
            } else {
                // Lo empuja hacia el imán
                item.setDeltaMovement(item.getDeltaMovement().scale(0.5).add(toMagnet.normalize().scale(0.25)));
                item.hasImpulse = true;
                if (server.random.nextInt(8) == 0)
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, item.getX(), item.getY() + 0.2, item.getZ(),
                            1, 0, 0, 0, 0);
            }
        }
    }

    private void tryStore(ItemEntity item) {
        ItemStack stack = item.getItem();
        for (Direction d : ORDER) {
            IItemHandler inv = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(d),
                    d.getOpposite());
            if (inv == null)
                continue;
            int before = stack.getCount();
            stack = ItemHandlerHelper.insertItemStacked(inv, stack, false);
            collected += before - stack.getCount();
            if (stack.isEmpty())
                break;
        }
        if (stack.isEmpty())
            item.discard();
        else
            item.setItem(stack);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Electroimán").withStyle(ChatFormatting.WHITE));
        tooltip.add(active ? Component.literal("    Encendido").withStyle(ChatFormatting.GREEN)
                : Component.literal("    Apagado (sin energía o con redstone)").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Objetos guardados: " + collected).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Collected", collected);
        compound.putBoolean("Active", active);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        collected = compound.getInt("Collected");
        active = compound.getBoolean("Active");
    }

    public static class MagnetEnergy extends EnergyStorage {
        public MagnetEnergy(int capacity) {
            super(capacity, capacity, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
