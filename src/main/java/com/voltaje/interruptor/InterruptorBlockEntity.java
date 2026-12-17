package com.voltaje.interruptor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class InterruptorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Límites que se pueden elegir en el disyuntor (FE/t). */
    public static final int[] LIMITES = { 100, 500, 1_000, 5_000, 10_000, 50_000, 100_000, 1_000_000 };
    /** Ticks seguidos pidiendo de más antes de saltar. */
    private static final int AGUANTE = 40;

    private int limite = 1_000;
    private int pasadoEsteTick = 0;
    private long tickActual = -1;
    private boolean sobrecargaEsteTick = false;
    private int ticksSobrecarga = 0;
    private int flujo = 0, contado = 0, ventana = 0;
    private boolean ocupado = false;

    private final IEnergyStorage entrada = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean simulate) { return pasar(max, simulate); }
        public int extractEnergy(int max, boolean simulate) { return 0; }
        public int getEnergyStored() { return 0; }
        public int getMaxEnergyStored() { return Integer.MAX_VALUE; }
        public boolean canExtract() { return false; }
        public boolean canReceive() { return cerrado(); }
    };

    private static final IEnergyStorage SALIDA = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean simulate) { return 0; }
        public int extractEnergy(int max, boolean simulate) { return 0; }
        public int getEnergyStored() { return 0; }
        public int getMaxEnergyStored() { return 0; }
        public boolean canExtract() { return false; }
        public boolean canReceive() { return false; }
    };

    public InterruptorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    private boolean disyuntor() {
        return getBlockState().getBlock() instanceof InterruptorBlock b && b.disyuntor;
    }

    private boolean cerrado() {
        BlockState st = getBlockState();
        return st.hasProperty(InterruptorBlock.CERRADO) && st.getValue(InterruptorBlock.CERRADO);
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        Direction out = getBlockState().getValue(InterruptorBlock.FACING);
        if (side == out)
            return SALIDA;
        if (side == null || side == out.getOpposite())
            return entrada;
        return null;
    }

    private int pasar(int max, boolean simulate) {
        if (level == null || level.isClientSide || ocupado || max <= 0 || !cerrado())
            return 0;
        long t = level.getGameTime();
        if (t != tickActual) {
            tickActual = t;
            pasadoEsteTick = 0;
        }
        ocupado = true;
        try {
            Direction out = getBlockState().getValue(InterruptorBlock.FACING);
            IEnergyStorage destino = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(out), out.getOpposite());
            if (destino == null || !destino.canReceive())
                return 0;
            int cupo = max;
            if (disyuntor()) {
                int queda = Math.max(0, limite - pasadoEsteTick);
                if (!simulate && destino.receiveEnergy(max, true) > queda)
                    sobrecargaEsteTick = true;
                cupo = Math.min(max, queda);
                if (cupo <= 0)
                    return 0;
            }
            int n = destino.receiveEnergy(cupo, simulate);
            if (!simulate) {
                pasadoEsteTick += n;
                contado += n;
            }
            return n;
        } finally {
            ocupado = false;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (++ventana >= 20) {
            flujo = contado / 20;
            contado = 0;
            ventana = 0;
            sendData();
        }
        if (!disyuntor())
            return;
        if (sobrecargaEsteTick)
            ticksSobrecarga++;
        else
            ticksSobrecarga = Math.max(0, ticksSobrecarga - 1);
        sobrecargaEsteTick = false;
        if (cerrado() && ticksSobrecarga >= AGUANTE) {
            ticksSobrecarga = 0;
            level.setBlock(worldPosition, getBlockState().setValue(InterruptorBlock.CERRADO, false), Block.UPDATE_ALL);
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.6f);
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 1.4f);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                    worldPosition.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.01);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, 12, 0.4, 0.4, 0.4, 0.2);
            sendData();
        }
    }

    /** Clic derecho en el disyuntor: si ha saltado lo rearma; si no, pasa al siguiente límite. */
    public void clicDisyuntor(Player player) {
        if (!cerrado()) {
            level.setBlock(worldPosition, getBlockState().setValue(InterruptorBlock.CERRADO, true), Block.UPDATE_ALL);
            ticksSobrecarga = 0;
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1f, 1.2f);
            player.displayClientMessage(Component.literal("Disyuntor rearmado (límite " + limite + " FE/t)")
                    .withStyle(ChatFormatting.GREEN), true);
        } else {
            int i = 0;
            while (i < LIMITES.length && LIMITES[i] <= limite)
                i++;
            limite = LIMITES[i % LIMITES.length];
            player.displayClientMessage(Component.literal("Límite del disyuntor: " + limite + " FE/t")
                    .withStyle(ChatFormatting.AQUA), true);
        }
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean d = disyuntor();
        tooltip.add(Component.literal("    " + (d ? "Disyuntor" : "Relé de cable")).withStyle(ChatFormatting.WHITE));
        if (cerrado())
            tooltip.add(Component.literal("    Deja pasar la energía").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal(d ? "    ¡Ha saltado! Clic derecho para rearmarlo" : "    Cortado (dale redstone para que pase)")
                    .withStyle(ChatFormatting.RED));
        if (d)
            tooltip.add(Component.literal("    Límite: " + limite + " FE/t").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Pasando: " + flujo + " FE/t").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Limite", limite);
        tag.putInt("Flujo", flujo);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Limite"))
            limite = tag.getInt("Limite");
        flujo = tag.getInt("Flujo");
    }
}
