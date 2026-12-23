package com.voltaje.defensa.barrera;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** La energía de la alambrada: la reparte con las que tiene al lado, así que basta un cable para toda la fila. */
public class AlambradaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private static final int COSTE = 50;
    private static final float DANO = 3;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(4_000, 2_000);
    private long ultimo = 0;

    public AlambradaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        if (level == null || level.isClientSide || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 5) != 0)
            return;
        for (Direction d : Direction.values()) {
            if (!(level.getBlockEntity(worldPosition.relative(d)) instanceof AlambradaBlockEntity otra))
                continue;
            int pasa = (energy.getEnergyStored() - otra.energy.getEnergyStored()) / 2;
            if (pasa <= 0)
                continue;
            energy.consume(pasa);
            otra.energy.setEnergy(otra.energy.getEnergyStored() + pasa);
            otra.setChanged();
            setChanged();
        }
        BloqueConBE.activa(level, worldPosition, energy.getEnergyStored() >= COSTE && !level.hasNeighborSignal(worldPosition));
        if (level.getGameTime() % 20 < 5)
            sendData();
    }

    void calambrazo(LivingEntity e) {
        if (!(level instanceof ServerLevel server) || !getBlockState().getValue(BloqueConBE.ACTIVA) || energy.getEnergyStored() < COSTE
                || e.invulnerableTime > 10)
            return;
        energy.consume(COSTE);
        setChanged();
        Danos.golpearSinReiniciar(server, e, DANO, null);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + 0.5, e.getZ(), 6, 0.3, 0.3, 0.3, 0.1);
        if (level.getGameTime() - ultimo > 8) {
            ultimo = level.getGameTime();
            level.playSound(null, worldPosition, DefensaRegistro.SON_CALAMBRE.get(), SoundSource.BLOCKS, 0.5f, 0.9f + level.random.nextFloat() * 0.3f);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        boolean on = getBlockState().getValue(BloqueConBE.ACTIVA);
        tooltip.add(Component.literal("    Alambrada eléctrica").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(on ? "    Electrificada" : level != null && level.hasNeighborSignal(worldPosition)
                ? "    Apagada por redstone" : "    Sin energía").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
    }
}
