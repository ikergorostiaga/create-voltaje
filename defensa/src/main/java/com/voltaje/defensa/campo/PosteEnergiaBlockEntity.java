package com.voltaje.defensa.campo;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaBlocks;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El poste del muro de energía. Cada poste se ocupa del campo que sale de él hacia el este y hacia el sur; el del otro lado le
 * pasa energía, así que basta con alimentar uno cualquiera del muro.
 */
public class PosteEnergiaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    /** Bloques de campo que caben entre dos postes. */
    public static final int LARGO = 10;
    /** FE por tick de cada bloque de campo. */
    private static final int COSTE = 2;
    private static final int CADA = 10;
    private static final int COSTE_CALAMBRE = 100, COSTE_GOLPE = 4_000;
    private static final Direction[] MIAS = { Direction.EAST, Direction.SOUTH };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(40_000, 4_000);
    /** Cuántos bloques de campo mantiene él. */
    private int campo = 0;
    private boolean unido = false;
    private long ultimo = 0;

    public PosteEnergiaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        if (level == null || level.isClientSide || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), CADA) != 0)
            return;
        for (Direction d : new Direction[] { Direction.UP, Direction.DOWN })
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof PosteEnergiaBlockEntity p)
                repartir(p);
        int antes = campo;
        campo = 0;
        for (Direction d : MIAS)
            campo += enlazar(d);
        if (campo > 0)
            energy.consume(Math.min(energy.getEnergyStored(), campo * COSTE * CADA));
        boolean on = campo > 0;
        for (Direction d : new Direction[] { Direction.WEST, Direction.NORTH })
            on |= level.getBlockState(worldPosition.relative(d)).is(DefensaBlocks.CAMPO_ENERGIA.get());
        unido = on;
        BloqueConBE.activa(level, worldPosition, on);
        setChanged();
        if (antes != campo || level.getGameTime() % 20 < CADA)
            sendData();
    }

    /** Iguala la energía con otro poste. */
    private void repartir(PosteEnergiaBlockEntity otro) {
        int pasa = (energy.getEnergyStored() - otro.energy.getEnergyStored()) / 2;
        if (pasa <= 0)
            return;
        energy.consume(pasa);
        otro.energy.setEnergy(otro.energy.getEnergyStored() + pasa);
        otro.setChanged();
    }

    /** Pone (o quita) el campo hacia ese lado. Devuelve cuántos bloques tiene encendidos. */
    private int enlazar(Direction d) {
        PosteEnergiaBlockEntity otro = null;
        int n = 0;
        for (int i = 1; i <= LARGO + 1; i++) {
            BlockPos p = worldPosition.relative(d, i);
            if (!level.isLoaded(p))
                return 0;
            BlockState st = level.getBlockState(p);
            if (st.is(DefensaBlocks.POSTE_ENERGIA.get())) {
                otro = level.getBlockEntity(p) instanceof PosteEnergiaBlockEntity b ? b : null;
                n = i - 1;
                break;
            }
            // lo que se pueda pisar (hierba, nieve...) no estorba; un bloque de verdad, sí
            if (!st.isAir() && !st.is(DefensaBlocks.CAMPO_ENERGIA.get()) && !(st.canBeReplaced() && st.getFluidState().isEmpty()))
                break;
        }
        if (otro == null || n == 0)
            return 0;
        repartir(otro);
        otro.repartir(this);
        boolean on = energy.getEnergyStored() + otro.energy.getEnergyStored() > n * COSTE * CADA * 2
                && !level.hasNeighborSignal(worldPosition) && !level.hasNeighborSignal(otro.worldPosition);
        BlockState trozo = DefensaBlocks.CAMPO_ENERGIA.get().defaultBlockState().setValue(CampoEnergiaBlock.EJE, d.getAxis());
        boolean habia = level.getBlockState(worldPosition.relative(d)).is(DefensaBlocks.CAMPO_ENERGIA.get());
        for (int i = 1; i <= n; i++) {
            BlockPos p = worldPosition.relative(d, i);
            BlockState st = level.getBlockState(p);
            BlockState campoSt = trozo.setValue(CampoEnergiaBlock.TOPE, (i == 1 ? 1 : 0) | (i == n ? 2 : 0));
            if (on && !st.isAir() && !st.is(DefensaBlocks.CAMPO_ENERGIA.get()))
                level.destroyBlock(p, true);
            if (on && st != campoSt)
                level.setBlock(p, campoSt, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            else if (!on && st.is(DefensaBlocks.CAMPO_ENERGIA.get()))
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        if (on != habia)
            level.playSound(null, worldPosition.relative(d, (n + 1) / 2), DefensaRegistro.SON_CAMPO.get(), SoundSource.BLOCKS, 0.8f, on ? 1.1f : 0.7f);
        return on ? n : 0;
    }

    /** Un enemigo toca el campo. */
    void calambrazo(LivingEntity e) {
        if (!(level instanceof ServerLevel server) || energy.getEnergyStored() < COSTE_CALAMBRE)
            return;
        energy.consume(COSTE_CALAMBRE);
        Danos.golpearSinReiniciar(server, e, 2, null);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 8, 0.3, 0.4, 0.3, 0.15);
        if (level.getGameTime() - ultimo > 10) {
            ultimo = level.getGameTime();
            level.playSound(null, e.blockPosition(), DefensaRegistro.SON_CALAMBRE.get(), SoundSource.BLOCKS, 0.5f, 1.2f + level.random.nextFloat() * 0.2f);
        }
    }

    /** El Coloso (o un taladrador) golpea el campo: no lo rompe, pero le quita mucha energía. */
    public static void golpeado(ServerLevel level, BlockPos pos, BlockState state) {
        PosteEnergiaBlockEntity p = CampoEnergiaBlock.poste(level, pos, state);
        if (p == null)
            return;
        p.energy.consume(Math.min(p.energy.getEnergyStored(), COSTE_GOLPE));
        p.setChanged();
        Vec3 c = pos.getCenter();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 25, 0.4, 0.5, 0.4, 0.4);
        level.playSound(null, pos, DefensaRegistro.SON_CAMPO.get(), SoundSource.BLOCKS, 1f, 0.8f);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        String estado = unido ? "Campo encendido" : level != null && level.hasNeighborSignal(worldPosition) ? "Apagado por redstone"
                : energy.getEnergyStored() < 100 ? "Sin energía" : "Le falta otro poste enfrente (a " + LARGO + " bloques o menos)";
        tooltip.add(Component.literal("    Muro de energía").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    " + estado).withStyle(unido ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (campo > 0)
            tooltip.add(Component.literal("    Gasta: " + campo * COSTE + " FE/t").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Campo", campo);
        tag.putBoolean("Unido", unido);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        campo = tag.getInt("Campo");
        unido = tag.getBoolean("Unido");
    }
}
