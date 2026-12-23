package com.voltaje.accion;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** La batería del trampolín y de la pista de aceleración. Funcionan mientras les queda energía y no tienen redstone. */
public class AccionBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 2_000);
    private int timer = 0;
    /** El último instante en que gastó (un empujón cuenta una vez por tick) y lo último que se mandó a las gafas. */
    private long ultimoGasto = -1;
    private int enviada = -1;
    private boolean toca = false;

    public AccionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private boolean esTrampolin() {
        return getBlockState().getBlock() instanceof TrampolinBlock;
    }

    private int coste() {
        return VoltajeConfig.get(esTrampolin() ? VoltajeConfig.TRAMPOLIN_FE : VoltajeConfig.PISTA_FE);
    }

    /** Gasta la energía de un salto o de un empujón. */
    public void gastar() {
        if (level == null || level.getGameTime() == ultimoGasto)
            return;
        ultimoGasto = level.getGameTime();
        energy.consume(coste());
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel) || ++timer < 5)
            return;
        timer = 0;
        repartir();
        boolean ahora = !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= Math.max(coste(), 1);
        BloqueConBE.activa(level, worldPosition, ahora);
        // a las gafas, dos veces por segundo y solo si ha cambiado
        if (energy.getEnergyStored() != enviada && (toca = !toca)) {
            enviada = energy.getEnergyStored();
            sendData();
        }
    }

    /**
     * Comparte la energía con las pistas y trampolines pegados (de lado o encima/debajo), para que con un solo cable
     * se cargue una pista entera.
     */
    private void repartir() {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (!(level.getBlockEntity(worldPosition.relative(d)) instanceof AccionBlockEntity otro))
                continue;
            int mia = energy.getEnergyStored(), suya = otro.energy.getEnergyStored();
            int pasa = (mia - suya) / 2;
            if (pasa <= 0)
                continue;
            energy.consume(pasa);
            otro.energy.setEnergy(suya + pasa);
            otro.setChanged();
            setChanged();
        }
    }

    @Override
    public void usar(Player player, boolean agachado) {
        BlockState st = getBlockState();
        if (!st.hasProperty(TrampolinBlock.ALTURA))
            return;
        int a = st.getValue(TrampolinBlock.ALTURA) % 3 + 1;
        level.setBlock(worldPosition, st.setValue(TrampolinBlock.ALTURA, a), Block.UPDATE_ALL);
        level.playSound(null, worldPosition, SoundEvents.SLIME_BLOCK_STEP, SoundSource.BLOCKS, 0.8f, 0.8f + a * 0.2f);
        player.displayClientMessage(Component.literal("Trampolín: altura " + a + " (unos " + TrampolinBlock.BLOQUES[a] + " bloques)")
                .withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        BlockState st = getBlockState();
        boolean tramp = esTrampolin();
        tooltip.add(Component.literal("    " + (tramp ? "Trampolín eléctrico" : "Pista de aceleración")).withStyle(ChatFormatting.WHITE));
        if (tramp && st.hasProperty(TrampolinBlock.ALTURA)) {
            int a = st.getValue(TrampolinBlock.ALTURA);
            tooltip.add(Component.literal("    Altura " + a + ": unos " + TrampolinBlock.BLOQUES[a] + " bloques").withStyle(ChatFormatting.AQUA));
        }
        if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    Apagado por redstone").withStyle(ChatFormatting.RED));
        else if (!st.getValue(BloqueConBE.ACTIVA))
            tooltip.add(Component.literal("    Sin energía: " + (tramp ? "no rebota" : "no empuja")).withStyle(ChatFormatting.RED));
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
