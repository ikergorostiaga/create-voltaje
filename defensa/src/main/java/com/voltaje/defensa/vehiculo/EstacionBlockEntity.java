package com.voltaje.defensa.vehiculo;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** La estación: carga y repara al vehículo que esté encima o pegado a ella (al submarino, también debajo del agua). */
public class EstacionBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private static final int CARGA = 2_000, FE_POR_VIDA = 400;
    private static final String[] NOMBRES = { "", "Mecha", "Tanque", "Helicóptero", "Submarino", "Platillo", "Barco de guerra" };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(200_000, 10_000);
    /** Para las gafas y el dibujo: qué hay (0 nada; si no, {@link VehiculoBlindado#tipo}) y cómo está. */
    private int hay = 0, bateria = 0, blindaje = 0;
    private int reloj = 0;

    public EstacionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public int getHay() {
        return hay;
    }

    public int getBateria() {
        return bateria;
    }

    public int getBlindaje() {
        return blindaje;
    }

    public float tiempo(float pt) {
        return reloj + pt;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            reloj++;
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 10) != 0)
            return;
        ServerLevel server = (ServerLevel) level;
        int antes = hay * 10_000 + bateria * 100 + blindaje;
        VehiculoBlindado v = level.getEntitiesOfClass(VehiculoBlindado.class, new AABB(worldPosition).inflate(1.5, 1.5, 1.5)).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(worldPosition.getCenter()))).orElse(null);
        boolean trabaja = false;
        if (v == null)
            hay = bateria = blindaje = 0;
        else {
            int pasa = v.cargar(Math.min(CARGA * 10, energy.getEnergyStored()));
            energy.consume(pasa);
            int cura = Math.min(Math.min(4, v.vidaMaxima() - v.getVida()), energy.getEnergyStored() / FE_POR_VIDA);
            if (cura > 0) {
                v.setVida(v.getVida() + cura);
                energy.consume(cura * FE_POR_VIDA);
            }
            trabaja = pasa > 0 || cura > 0;
            hay = v.tipo();
            bateria = (int) (100L * v.getEnergia() / v.capacidad());
            blindaje = 100 * v.getVida() / v.vidaMaxima();
            if (trabaja && level.getGameTime() % 20 < 10)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.getX(), v.getY() + 0.6, v.getZ(), 5, 0.6, 0.4, 0.6, 0.05);
        }
        BloqueConBE.activa(level, worldPosition, trabaja);
        setChanged();
        if (antes != hay * 10_000 + bateria * 100 + blindaje || level.getGameTime() % 20 < 10)
            sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Estación de carga blindada").withStyle(ChatFormatting.WHITE));
        if (hay == 0)
            tooltip.add(Component.literal("    Pon encima (o pegado) un mecha, tanque, helicóptero, submarino o barco").withStyle(ChatFormatting.GOLD));
        else {
            tooltip.add(Component.literal("    " + NOMBRES[hay] + ": batería " + bateria + "%").withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("    Blindaje: " + blindaje + "%").withStyle(ChatFormatting.GREEN));
        }
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        if (clientPacket) {
            tag.putInt("Hay", hay);
            tag.putInt("Bateria", bateria);
            tag.putInt("Blindaje", blindaje);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        if (clientPacket) {
            hay = tag.getInt("Hay");
            bateria = tag.getInt("Bateria");
            blindaje = tag.getInt("Blindaje");
        }
    }
}
