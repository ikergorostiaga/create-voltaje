package com.voltaje.alarma;

import java.util.List;
import java.util.function.Predicate;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class SensorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private static final String[] MODOS = { "todo", "jugadores", "monstruos", "animales" };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(5_000, 500);
    private int modo = 0;
    private int timer = 0;

    public SensorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public void siguienteModo(Player player) {
        modo = (modo + 1) % MODOS.length;
        setChanged();
        sendData();
        player.displayClientMessage(Component.literal("El sensor detecta: " + MODOS[modo]).withStyle(ChatFormatting.AQUA), true);
    }

    /** La zona que vigila: delante del sensor. */
    private AABB zona() {
        int r = VoltajeConfig.get(VoltajeConfig.SENSOR_RADIO);
        Direction f = getBlockState().getValue(SensorBlock.FACING);
        AABB caja = new AABB(worldPosition.relative(f));
        caja = caja.expandTowards(f.getStepX() * (r - 1), f.getStepY() * (r - 1), f.getStepZ() * (r - 1));
        double ax = f.getAxis() == Direction.Axis.X ? 0 : r / 2.0;
        double ay = f.getAxis() == Direction.Axis.Y ? 0 : r / 2.0;
        double az = f.getAxis() == Direction.Axis.Z ? 0 : r / 2.0;
        return caja.inflate(ax, ay, az);
    }

    private Predicate<LivingEntity> filtro() {
        return e -> e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand) && switch (modo) {
            case 1 -> e instanceof Player;
            case 2 -> e instanceof Enemy;
            case 3 -> e instanceof Animal;
            default -> true;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer < 4)
            return;
        timer = 0;
        int fe = VoltajeConfig.get(VoltajeConfig.SENSOR_FE_PER_TICK) * 4;
        boolean ve = false;
        if (energy.getEnergyStored() >= fe) {
            energy.consume(fe);
            setChanged();
            ve = !level.getEntitiesOfClass(LivingEntity.class, zona(), filtro()).isEmpty();
        }
        BlockState st = getBlockState();
        if (st.getValue(SensorBlock.POWERED) != ve)
            level.setBlock(worldPosition, st.setValue(SensorBlock.POWERED, ve), Block.UPDATE_ALL);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Sensor de movimiento").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Detecta: " + MODOS[modo]).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(getBlockState().getValue(SensorBlock.POWERED) ? "    ¡Ve algo!" : "    Nada a la vista")
                .withStyle(getBlockState().getValue(SensorBlock.POWERED) ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.putInt("Modo", modo);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        modo = Math.floorMod(tag.getInt("Modo"), MODOS.length);
    }
}
