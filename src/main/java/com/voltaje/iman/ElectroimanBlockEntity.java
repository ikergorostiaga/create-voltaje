package com.voltaje.iman;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ElectroimanBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, com.voltaje.TieneEnergia {

    public static final int CAPACITY = 10_000;
    public static final String[] MODOS = { "animales y monstruos", "solo animales", "solo monstruos" };
    private int modo = 0;

    private final MagnetEnergy energy = new MagnetEnergy(CAPACITY);
    private boolean active = false;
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

        // Atrae a los animales y monstruos de alrededor (no a los jugadores ni a las mascotas)
        int range = VoltajeConfig.get(VoltajeConfig.IMAN_RANGE);
        Vec3 center = Vec3.atBottomCenterOf(worldPosition);
        for (Mob mob : server.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(range), this::atrae)) {
            Vec3 hacia = new Vec3(center.x - mob.getX(), 0, center.z - mob.getZ());
            double dist = hacia.length();
            if (dist < 1.3) {
                // Ya ha llegado: que se quede quieto aquí
                mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.3, 1, 0.3));
                continue;
            }
            mob.setDeltaMovement(mob.getDeltaMovement().add(hacia.normalize().scale(0.07)));
            mob.hasImpulse = true;
            if (server.random.nextInt(12) == 0)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, mob.getX(), mob.getY() + mob.getBbHeight() * 0.6,
                        mob.getZ(), 2, 0.2, 0.2, 0.2, 0);
        }
    }

    private boolean atrae(Mob mob) {
        if (!mob.isAlive() || mob.isLeashed() || mob.isPassenger() || mob.isNoAi())
            return false;
        if (mob instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame())
            return false;
        if (mob instanceof net.minecraft.world.entity.boss.wither.WitherBoss
                || mob instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)
            return false;
        boolean monstruo = mob instanceof Enemy;
        return switch (modo) {
            case 1 -> !monstruo;
            case 2 -> monstruo;
            default -> true;
        };
    }

    /** Clic derecho con la mano vacía: cambia a quién atrae. */
    public void cambiarModo(net.minecraft.world.entity.player.Player player) {
        modo = (modo + 1) % MODOS.length;
        player.displayClientMessage(Component.literal("Electroimán: atrae " + MODOS[modo]).withStyle(ChatFormatting.AQUA), true);
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Electroimán").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Atrae " + MODOS[modo]).withStyle(ChatFormatting.AQUA));
        tooltip.add(active ? Component.literal("    Encendido").withStyle(ChatFormatting.GREEN)
                : Component.literal("    Apagado (sin energía o con redstone)").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Clic derecho: cambiar a quién atrae").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putBoolean("Active", active);
        compound.putInt("Modo", modo);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        active = compound.getBoolean("Active");
        modo = Math.floorMod(compound.getInt("Modo"), MODOS.length);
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
