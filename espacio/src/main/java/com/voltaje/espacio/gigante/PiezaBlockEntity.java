package com.voltaje.espacio.gigante;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Un trozo de una máquina gigante: solo sabe dónde está el bloque que manda. */
public class PiezaBlockEntity extends BlockEntity {

    /** Lo que aceptan las máquinas gigantes por cualquiera de sus lados, además de la energía. */
    public interface Entradas {
        @Nullable
        default IItemHandler objetos() {
            return null;
        }

        @Nullable
        default IFluidHandler fluidos() {
            return null;
        }
    }

    /** De la base a esta pieza: así vale aunque se copie el edificio a otro sitio. */
    @Nullable
    private BlockPos desde;

    public PiezaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    void ponerBase(BlockPos d) {
        desde = d.immutable();
        setChanged();
        if (level != null) {
            level.invalidateCapabilities(worldPosition);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    public BlockPos base() {
        return desde == null ? null : worldPosition.subtract(desde);
    }

    /** La máquina entera, o null si ya no está. */
    @Nullable
    public BlockEntity maquina() {
        BlockPos b = base();
        return level == null || b == null || !level.isLoaded(b) ? null : level.getBlockEntity(b);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (desde != null)
            tag.putIntArray("Desde", new int[] { desde.getX(), desde.getY(), desde.getZ() });
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int[] d = tag.getIntArray("Desde");
        desde = d.length == 3 ? new BlockPos(d[0], d[1], d[2]) : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
