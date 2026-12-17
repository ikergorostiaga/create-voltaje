package com.voltaje.ascensor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ContraptionCollider;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** El motor parado: guarda energía (se carga por cable) y arranca el ascensor cuando lo llaman. */
public class MotorAscensorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 100_000;
    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 10_000);
    private int syncTimer = 0;

    public MotorAscensorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        if (level != null && !level.isClientSide && ++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    private Direction haciaRail() {
        return getBlockState().getValue(MotorAscensorBlock.FACING);
    }

    public BlockPos rail() {
        return worldPosition.relative(haciaRail());
    }

    public static int coste(int bloques) {
        return VoltajeConfig.get(VoltajeConfig.ASCENSOR_FE_BASE) + VoltajeConfig.get(VoltajeConfig.ASCENSOR_FE_POR_BLOQUE) * bloques;
    }

    private static void decir(@Nullable Player p, String texto, ChatFormatting color) {
        if (p != null)
            p.displayClientMessage(Component.literal(texto).withStyle(color), true);
    }

    /** Arranca el ascensor hacia la altura destY (la del motor al llegar). */
    public boolean viajar(int destY, @Nullable Player player) {
        if (level == null || level.isClientSide)
            return false;
        BlockPos rail = rail();
        if (!Pisos.esRail(level, rail)) {
            decir(player, "El motor tiene que estar pegado a un raíl de ascensor", ChatFormatting.RED);
            return false;
        }
        int y0 = worldPosition.getY();
        if (destY == y0) {
            Pisos.sensores(level, rail, true);
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.8f, 1.5f);
            return true;
        }
        if (!Pisos.railContinuo(level, rail.getX(), rail.getZ(), y0, destY)) {
            decir(player, "Falta raíl hasta ese piso", ChatFormatting.RED);
            return false;
        }
        int coste = coste(Math.abs(destY - y0));
        boolean gratis = player != null && player.isCreative();
        if (!gratis && energy.getEnergyStored() < coste) {
            decir(player, "Al ascensor le falta energía: necesita " + coste + " FE y tiene " + energy.getEnergyStored(), ChatFormatting.RED);
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.8f, 0.5f);
            return false;
        }
        if (!gratis)
            energy.consume(coste);
        setChanged();
        AscensorContraption contraption = new AscensorContraption(haciaRail());
        Direction dir = destY > y0 ? Direction.UP : Direction.DOWN;
        try {
            if (!contraption.assemble(level, worldPosition)) {
                devolver(gratis, coste);
                return false;
            }
        } catch (AssemblyException e) {
            devolver(gratis, coste);
            if (player != null)
                player.displayClientMessage(e.component.copy().withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (ContraptionCollider.isCollidingWithWorld(level, contraption, worldPosition.relative(dir), dir)) {
            devolver(gratis, coste);
            decir(player, "Hay algo que bloquea el camino del ascensor", ChatFormatting.RED);
            return false;
        }
        Pisos.sensores(level, rail, false);
        contraption.removeBlocksFromWorld(level, BlockPos.ZERO);
        AscensorContraptionEntity e = AscensorContraptionEntity.crear(level, contraption, destY);
        e.setPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        level.addFreshEntity(e);
        level.playSound(null, worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5f, 0.8f);
        return true;
    }

    private void devolver(boolean gratis, int coste) {
        if (!gratis)
            energy.setEnergy(energy.getEnergyStored() + coste);
    }

    /** Al llegar a un piso: enciende sus sensores y suena la campanita. */
    public void alLlegar() {
        if (level == null)
            return;
        Pisos.sensores(level, rail(), true);
        level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1f, 1.5f);
    }

    public String resumen() {
        if (level == null)
            return "";
        if (!Pisos.esRail(level, rail()))
            return "Motor de ascensor: ponlo pegado a un raíl de ascensor";
        List<Integer> pisos = Pisos.pisos(level, rail());
        return "Motor de ascensor: " + pisos.size() + " pisos, " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE";
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Motor de ascensor").withStyle(ChatFormatting.WHITE));
        if (level != null && !Pisos.esRail(level, rail()))
            tooltip.add(Component.literal("    Sin raíl detrás").withStyle(ChatFormatting.RED));
        else if (level != null) {
            List<Integer> pisos = Pisos.pisos(level, rail());
            tooltip.add(Component.literal("    Pisos: " + pisos.size()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("    Viaje: " + VoltajeConfig.get(VoltajeConfig.ASCENSOR_FE_BASE) + " FE + "
                + VoltajeConfig.get(VoltajeConfig.ASCENSOR_FE_POR_BLOQUE) + " FE por bloque").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    public int energia() {
        return energy.getEnergyStored();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
    }
}
