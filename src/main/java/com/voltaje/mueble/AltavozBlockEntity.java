package com.voltaje.mueble;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Apunta de qué equipo es, y en el cliente mueve el cono con la música. */
public class AltavozBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    @Nullable
    private BlockPos equipo;
    private int reloj = 0;

    public AltavozBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public boolean suena() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    /** Un equipo pide usarlo. Se queda con el que suena; si suenan los dos o ninguno, con el más cercano. */
    boolean conectar(EquipoSonidoBlockEntity e) {
        if (equipo != null && !equipo.equals(e.getBlockPos()) && level.isLoaded(equipo) && level.getBlockEntity(equipo) instanceof EquipoSonidoBlockEntity otro && !otro.isRemoved()) {
            boolean gana = e.sonando() == otro.sonando() ? e.getBlockPos().distSqr(worldPosition) < equipo.distSqr(worldPosition) : e.sonando();
            if (!gana)
                return false;
        }
        if (!e.getBlockPos().equals(equipo)) {
            equipo = e.getBlockPos();
            setChanged();
            sendData();
        }
        BloqueConBE.activa(level, worldPosition, e.sonando());
        return true;
    }

    void callar(BlockPos quien) {
        if (!quien.equals(equipo))
            return;
        equipo = null;
        BloqueConBE.activa(level, worldPosition, false);
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        reloj++;
        if (level == null)
            return;
        if (!level.isClientSide) {
            // el equipo ya no está
            if (equipo != null && reloj % 60 == 0 && level.isLoaded(equipo) && !(level.getBlockEntity(equipo) instanceof EquipoSonidoBlockEntity))
                callar(equipo);
            return;
        }
        if (suena() && level.random.nextInt(18) == 0) {
            var f = getBlockState().getValue(AltavozBlock.FACING);
            level.addParticle(ParticleTypes.NOTE, worldPosition.getX() + 0.5 + f.getStepX() * 0.6 + (level.random.nextDouble() - 0.5) * 0.5, worldPosition.getY() + 0.9 + level.random.nextDouble() * 0.3,
                    worldPosition.getZ() + 0.5 + f.getStepZ() * 0.6 + (level.random.nextDouble() - 0.5) * 0.5, level.random.nextInt(25) / 24.0, 0, 0);
        }
    }

    /** Cuánto sale el cono, de 0 a 1: un golpe fuerte y otro flojo por compás. */
    public float golpe(float pt) {
        if (!suena())
            return 0;
        float x = (reloj + pt) % 20;
        float fuerte = x < 7 ? Mth.sin(x / 7 * Mth.PI) : 0, flojo = x >= 10 && x < 15 ? Mth.sin((x - 10) / 5 * Mth.PI) * 0.55f : 0;
        return Math.max(fuerte, flojo) + 0.1f * Mth.sin((reloj + pt) * 2.4f);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Altavoz").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(equipo == null ? "    Sin equipo de sonido a " + EquipoSonidoBlockEntity.ALCANCE + " bloques" : suena() ? "    Sonando" : "    Unido a un equipo de sonido")
                .withStyle(equipo == null ? ChatFormatting.RED : suena() ? ChatFormatting.AQUA : ChatFormatting.GREEN));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (equipo != null)
            tag.putLong("Equipo", equipo.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        equipo = tag.contains("Equipo") ? BlockPos.of(tag.getLong("Equipo")) : null;
    }
}
