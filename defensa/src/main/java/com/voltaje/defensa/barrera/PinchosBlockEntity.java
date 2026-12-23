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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** La energía de los pinchos (la reparten con los que tienen al lado) y el tiempo que tardan en volver a estar listos. */
public class PinchosBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private static final int COSTE = 150;
    private static final float DANO = 7;
    /** Ticks hasta que vuelven a estar listos. */
    private static final int REARME = 25;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(6_000, 2_000);
    /** Cuándo salieron por última vez. */
    private long ultimo = -1000;

    public PinchosBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
            if (!(level.getBlockEntity(worldPosition.relative(d)) instanceof PinchosBlockEntity otro))
                continue;
            int pasa = (energy.getEnergyStored() - otro.energy.getEnergyStored()) / 2;
            if (pasa <= 0)
                continue;
            energy.consume(pasa);
            otro.energy.setEnergy(otro.energy.getEnergyStored() + pasa);
            otro.setChanged();
            setChanged();
        }
        BloqueConBE.activa(level, worldPosition, energy.getEnergyStored() >= COSTE && !level.hasNeighborSignal(worldPosition));
        if (level.getGameTime() % 20 < 5)
            sendData();
    }

    void pisar(LivingEntity quien) {
        if (!(level instanceof ServerLevel server) || !quien.isAlive() || !getBlockState().getValue(BloqueConBE.ACTIVA)
                || energy.getEnergyStored() < COSTE || level.getGameTime() - ultimo < REARME)
            return;
        ultimo = level.getGameTime();
        energy.consume(COSTE);
        setChanged();
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.above()).inflate(0.1, 0, 0.1),
                x -> x instanceof Enemy && x.isAlive())) {
            Danos.golpear(server, e, DANO, null);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
        }
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.3, worldPosition.getZ() + 0.5,
                12, 0.3, 0.3, 0.3, 0.2);
        level.playSound(null, worldPosition, DefensaRegistro.SON_PINCHOS.get(), SoundSource.BLOCKS, 0.8f, 0.9f + level.random.nextFloat() * 0.2f);
        server.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1)
            return super.triggerEvent(id, param);
        if (level != null)
            ultimo = level.getGameTime();
        return true;
    }

    /** Cuánto asoman, de 0 a 1: salen de golpe, se quedan un momento y bajan despacio. */
    public float fuera(float pt) {
        float t = level == null ? 1000 : level.getGameTime() - ultimo + pt;
        if (t < 0 || t > 20)
            return 0;
        return t < 2 ? t / 2 : t < 10 ? 1 : 1 - (t - 10) / 10;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        boolean on = getBlockState().getValue(BloqueConBE.ACTIVA);
        tooltip.add(Component.literal("    Pinchos eléctricos").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(on ? "    Listos" : level != null && level.hasNeighborSignal(worldPosition)
                ? "    Apagados por redstone" : "    Sin energía").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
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
