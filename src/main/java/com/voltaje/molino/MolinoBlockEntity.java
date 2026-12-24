package com.voltaje.molino;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.clima.Ambiente;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.solar.PanelSolarBlockEntity.SolarEnergy;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class MolinoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACITY = 50_000;

    private final SolarEnergy energy = new SolarEnergy(CAPACITY);
    private int generando = 0;
    private int libre = 0; // % de aire libre alrededor
    private int timer = 0;

    // Solo en el juego: ángulo de las aspas para dibujarlas girando
    public float angulo = 0, anguloAntes = 0;

    public MolinoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** Grados por tick que giran las aspas. */
    public float velocidad() {
        return generando <= 0 ? 0 : 3 + generando * 12f / Math.max(1, VoltajeConfig.get(VoltajeConfig.MOLINO_FE_MAX));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            anguloAntes = angulo;
            angulo = (angulo + velocidad()) % 360f;
            if (anguloAntes > angulo)
                anguloAntes -= 360f;
            return;
        }
        if (++timer >= 20) {
            timer = 0;
            calcular();
            sendData();
        }
        energy.generate(generando);
        Direction frente = getBlockState().getValue(MolinoBlock.FACING);
        for (Direction d : Direction.values()) {
            if (d == frente || energy.getEnergyStored() <= 0)
                continue;
            IEnergyStorage t = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (t != null && t.canReceive())
                energy.extractEnergy(t.receiveEnergy(energy.getEnergyStored(), false), false);
        }
        setChanged();
    }

    private void calcular() {
        int min = VoltajeConfig.get(VoltajeConfig.MOLINO_ALTURA_MIN), max = VoltajeConfig.get(VoltajeConfig.MOLINO_ALTURA_MAX);
        float altura = Mth.clamp((worldPosition.getY() - min) / (float) Math.max(1, max - min), 0f, 1f);
        // Aire libre en un cubo de 5x5x5 alrededor
        int aire = 0, total = 0;
        for (int dx = -2; dx <= 2; dx++)
            for (int dy = -2; dy <= 2; dy++)
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0)
                        continue;
                    total++;
                    if (level.getBlockState(worldPosition.offset(dx, dy, dz)).isAir())
                        aire++;
                }
        libre = aire * 100 / total;
        generando = Math.round(VoltajeConfig.get(VoltajeConfig.MOLINO_FE_MAX) * altura * (libre / 100f) * Ambiente.viento(level));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Molino de viento").withStyle(ChatFormatting.WHITE));
        if (generando > 0)
            tooltip.add(Component.literal("    Generando: " + generando + " FE/t").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal(Ambiente.viento(level) <= 0 ? "    Aquí no hay viento" : "    Sin viento (ponlo más alto)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Altura: " + worldPosition.getY() + " (el máximo a partir de "
                + VoltajeConfig.get(VoltajeConfig.MOLINO_ALTURA_MAX) + ")").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Aire libre alrededor: " + libre + "%").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Generando", generando);
        tag.putInt("Libre", libre);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        generando = tag.getInt("Generando");
        libre = tag.getInt("Libre");
    }
}
