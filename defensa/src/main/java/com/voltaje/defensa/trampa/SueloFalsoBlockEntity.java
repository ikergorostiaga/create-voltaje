package com.voltaje.defensa.trampa;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** De qué va disfrazado el suelo falso y cuánto le queda abierto. Al abrirse arrastra a los que tiene pegados. */
public class SueloFalsoBlockEntity extends SmartBlockEntity {

    /** Ticks que se queda abierto, y hasta dónde llega el tirón a los de al lado. */
    private static final int ABIERTO = 70, CADENA = 3;

    @Nullable
    private BlockState disfraz;
    private int resto = 0, espera = -1, cadena = 0;
    private float giro, giroAntes;

    public SueloFalsoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Nullable
    public BlockState disfraz() {
        return disfraz;
    }

    public void disfrazar(BlockState st) {
        disfraz = st;
        level.setBlock(worldPosition, getBlockState().setValue(SueloFalsoBlock.DISFRAZ, true), Block.UPDATE_ALL);
        setChanged();
        sendData();
    }

    /** De 0 (cerrado) a 1 (colgando). */
    public float giro(float pt) {
        return Mth.lerp(pt, giroAntes, giro);
    }

    private boolean abierto() {
        return getBlockState().getValue(SueloFalsoBlock.ABIERTO);
    }

    void pisar() {
        if (!abierto() && espera < 0)
            programar(1, CADENA);
    }

    private void programar(int ticks, int cuantos) {
        espera = ticks;
        cadena = cuantos;
    }

    void abrir(int cuantos) {
        if (level == null || level.isClientSide)
            return;
        espera = -1;
        resto = ABIERTO;
        if (!abierto()) {
            level.setBlock(worldPosition, getBlockState().setValue(SueloFalsoBlock.ABIERTO, true), Block.UPDATE_ALL);
            level.playSound(null, worldPosition, DefensaRegistro.SON_SUELO_FALSO.get(), SoundSource.BLOCKS, 0.9f, 0.9f + level.random.nextFloat() * 0.2f);
        }
        // los de al lado se abren en oleada, uno detrás de otro
        if (cuantos > 0)
            for (Direction d : Direction.Plane.HORIZONTAL)
                if (level.getBlockEntity(worldPosition.relative(d)) instanceof SueloFalsoBlockEntity b && !b.abierto() && b.espera < 0)
                    b.programar(2, cuantos - 1);
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        giroAntes = giro;
        boolean abierto = abierto();
        giro = Mth.clamp(giro + (abierto ? 0.28f : -0.12f), 0, 1);
        if (level.isClientSide)
            return;
        if (espera >= 0 && --espera < 0)
            abrir(cadena);
        if (!abierto || level.hasNeighborSignal(worldPosition) || --resto > 0)
            return;
        // no se cierra encima de nadie
        if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition)).isEmpty()) {
            resto = 10;
            return;
        }
        level.setBlock(worldPosition, getBlockState().setValue(SueloFalsoBlock.ABIERTO, false), Block.UPDATE_ALL);
        level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5f, 0.8f);
        setChanged();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (disfraz != null)
            tag.put("Disfraz", NbtUtils.writeBlockState(disfraz));
        tag.putInt("Resto", resto);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        disfraz = tag.contains("Disfraz") ? NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("Disfraz")) : null;
        resto = tag.getInt("Resto");
    }
}
