package com.voltaje.ascensor;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.TranslatingContraption;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Lo que se mueve: el motor y todo lo que tiene pegado (la cabina). Los raíles y los sensores
 * se quedan en su sitio.
 */
public class AscensorContraption extends TranslatingContraption {

    protected Direction haciaRail = Direction.NORTH;
    private transient Level mundo;

    public AscensorContraption() {
    }

    public AscensorContraption(Direction haciaRail) {
        this.haciaRail = haciaRail;
    }

    public Direction haciaRail() {
        return haciaRail;
    }

    @Override
    public boolean assemble(Level world, BlockPos pos) throws AssemblyException {
        mundo = world;
        if (!searchMovedStructure(world, pos, null))
            return false;
        startMoving(world);
        return true;
    }

    @Override
    protected boolean isAnchoringBlockAt(BlockPos pos) {
        if (mundo == null)
            return false;
        Block b = mundo.getBlockState(pos).getBlock();
        return b instanceof RailAscensorBlock || b instanceof SensorPisoBlock;
    }

    @Override
    public CompoundTag writeNBT(HolderLookup.Provider registries, boolean spawnPacket) {
        CompoundTag tag = super.writeNBT(registries, spawnPacket);
        tag.putInt("HaciaRail", haciaRail.get3DDataValue());
        return tag;
    }

    @Override
    public void readNBT(Level world, CompoundTag tag, boolean spawnData) {
        haciaRail = Direction.from3DDataValue(tag.getInt("HaciaRail"));
        super.readNBT(world, tag, spawnData);
    }

    @Override
    public ContraptionType getType() {
        return AscensorRegistro.TIPO.get();
    }
}
