package com.voltaje.espacio.bandera;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** El color de una bandera. */
public class BanderaBlockEntity extends SmartBlockEntity {

    private DyeColor color = DyeColor.BLUE;
    public int ticks = 0;

    public BanderaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
    }

    public DyeColor color() {
        return color;
    }

    /** Dice si ha cambiado. */
    boolean pintar(DyeColor c) {
        if (c == color)
            return false;
        color = c;
        setChanged();
        sendData();
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Color", color.getId());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Color"))
            color = DyeColor.byId(tag.getInt("Color"));
    }
}
