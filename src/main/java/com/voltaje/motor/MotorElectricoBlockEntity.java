package com.voltaje.motor;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.voltaje.VoltajeConfig;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El motor eléctrico: lo contrario del dínamo. Gasta FE y genera rotación para Create.
 * La velocidad se elige con la rueda del ratón, igual que en el motor creativo de Create.
 */
public class MotorElectricoBlockEntity extends GeneratingKineticBlockEntity {

    /** FE que puede recibir por tick (de todas las caras juntas). */
    public static final int MAX_INPUT = 10_000;
    public static final int DEFAULT_SPEED = 32;
    public static final int MAX_SPEED = 256;

    private final MotorEnergyStorage energy;
    public ScrollValueBehaviour generatedSpeed;
    /** true si tiene energía suficiente para girar. */
    private boolean running = false;
    private int syncTimer = 0;

    public MotorElectricoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        energy = new MotorEnergyStorage(capacidad(), maxEntrada());
    }

    /** FE que puede guardar (el motor potente guarda más). */
    protected int capacidad() {
        return VoltajeConfig.get(VoltajeConfig.MOTOR_CAPACITY);
    }

    protected int maxEntrada() {
        return MAX_INPUT;
    }

    /** FE por tick por cada RPM. */
    protected int fePorRpm() {
        return VoltajeConfig.get(VoltajeConfig.MOTOR_FE_PER_RPM);
    }

    protected String nombre() {
        return "Motor eléctrico";
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        generatedSpeed = new KineticScrollValueBehaviour(Component.translatable("voltaje.motor_electrico.velocidad"),
                this, new MotorValueBox());
        generatedSpeed.between(-MAX_SPEED, MAX_SPEED);
        generatedSpeed.value = DEFAULT_SPEED;
        generatedSpeed.withCallback(i -> this.updateGeneratedRotation());
        behaviours.add(generatedSpeed);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    /** FE por tick que gasta a la velocidad elegida. */
    public int getConsumption() {
        return Math.abs(generatedSpeed.getValue()) * fePorRpm();
    }

    @Override
    public float getGeneratedSpeed() {
        if (!running)
            return 0;
        return convertToDirection(generatedSpeed.getValue(), getBlockState().getValue(MotorElectricoBlock.FACING));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        int cost = getConsumption();
        boolean canRun = cost > 0 && energy.getEnergyStored() >= cost;
        if (canRun)
            energy.consume(cost);

        if (canRun != running) {
            running = canRun;
            updateGeneratedRotation(); // avisa a la red de Create de que arranca o se para
        }
        if (running)
            com.voltaje.sonido.VoltajeSonidos.cada(level, worldPosition, com.voltaje.sonido.VoltajeSonidos.MOTOR, 40, 0.35f,
                    0.7f + Math.min(1f, Math.abs(getGeneratedSpeed()) / 256f) * 0.6f);
        setChanged();
        if (++syncTimer >= 10) { // manda la energía al jugador dos veces por segundo (para las gafas)
            syncTimer = 0;
            sendData();
        }
    }

    /** Lo que se ve al mirar el motor con las gafas del ingeniero de Create. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    " + nombre()).withStyle(ChatFormatting.WHITE));
        if (running)
            tooltip.add(Component.literal("    Consumiendo: " + getConsumption() + " FE/t").withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.literal("    Sin energía (necesita " + getConsumption() + " FE/t)")
                    .withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        running = compound.getBoolean("Running");
    }

    /** Batería que acepta energía de fuera, pero que nadie puede sacar. */
    public static class MotorEnergyStorage extends EnergyStorage {
        public MotorEnergyStorage(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }

    /** Dónde aparece el recuadro para elegir la velocidad (en los laterales del motor). */
    static class MotorValueBox extends ValueBoxTransform.Sided {
        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 15.5);
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            super.rotate(level, pos, state, ms);
            Direction facing = state.getValue(MotorElectricoBlock.FACING);
            if (facing.getAxis() == Axis.Y)
                return;
            if (getSide() != Direction.UP)
                return;
            TransformStack.of(ms).rotateZDegrees(-AngleHelper.horizontalAngle(facing) + 180);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            Direction facing = state.getValue(MotorElectricoBlock.FACING);
            return direction.getAxis() != facing.getAxis();
        }
    }
}
